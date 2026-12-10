let sessionToken = localStorage.getItem('spr_token') || '';
let currentUser = null;
let currentPage = 1;
let cart = [];

const $ = (id) => document.getElementById(id);

function hoyISO() {
  const d = new Date();
  return d.toISOString().slice(0, 10);
}

function haceDiasISO(dias) {
  const d = new Date(Date.now() - dias * 86400000);
  return d.toISOString().slice(0, 10);
}

function toast(msg, isError = false) {
  const el = document.createElement('div');
  el.className = `toast ${isError ? 'err' : 'ok'}`;
  el.textContent = msg;
  $('toast-container').appendChild(el);
  setTimeout(() => el.remove(), 4200);
}

async function api(url, opts = {}) {
  const headers = { ...(opts.headers || {}) };
  if (sessionToken) headers['Authorization'] = `Bearer ${sessionToken}`;
  if (opts.body && typeof opts.body !== 'string') {
    headers['Content-Type'] = 'application/json';
    opts.body = JSON.stringify(opts.body);
  }
  const resp = await fetch(url, { ...opts, headers });
  const data = await resp.json().catch(() => ({}));
  if (!resp.ok) throw new Error(data.error || `Error HTTP ${resp.status}`);
  return data;
}

// ---------- AUTH (RF-002) ----------
document.querySelectorAll('.auth-tab').forEach((btn) => {
  btn.addEventListener('click', () => {
    document.querySelectorAll('.auth-tab').forEach((b) => b.classList.remove('active'));
    btn.classList.add('active');
    const tab = btn.dataset.authTab;
    $('login-form').classList.toggle('hidden', tab !== 'login');
    $('register-form').classList.toggle('hidden', tab !== 'register');
    $('auth-error').classList.add('hidden');
    $('reg-error').classList.add('hidden');
  });
});

$('login-form').addEventListener('submit', async (e) => {
  e.preventDefault();
  await ejecutarLogin($('login-email').value, $('login-pass').value);
});

$('register-form').addEventListener('submit', async (e) => {
  e.preventDefault();
  $('reg-error').classList.add('hidden');
  try {
    const data = await api('/api/register', {
      method: 'POST',
      body: {
        nombre: $('reg-name').value,
        correo: $('reg-email').value,
        password: $('reg-pass').value,
      },
    });
    iniciarSesionEnUI(data);
    toast('Cuenta creada y sesión iniciada.');
  } catch (err) {
    $('reg-error').textContent = err.message;
    $('reg-error').classList.remove('hidden');
  }
});

async function quickLogin(correo, password) {
  $('login-email').value = correo;
  $('login-pass').value = password;
  await ejecutarLogin(correo, password);
}

async function ejecutarLogin(correo, password) {
  $('auth-error').classList.add('hidden');
  try {
    const data = await api('/api/login', { method: 'POST', body: { correo, password } });
    iniciarSesionEnUI(data);
    toast(`Bienvenido, ${data.usuario.nombre}`);
  } catch (err) {
    $('auth-error').textContent = err.message;
    $('auth-error').classList.remove('hidden');
  }
}

function iniciarSesionEnUI(data) {
  sessionToken = data.token;
  currentUser = data.usuario;
  localStorage.setItem('spr_token', sessionToken);
  $('auth-screen').classList.add('hidden');
  $('app-shell').classList.remove('hidden');

  $('user-badge').textContent = currentUser.rol;
  $('user-name').textContent = currentUser.nombre;

  const esAdmin = currentUser.rol === 'ADMINISTRADOR';
  const esStaff = esAdmin || currentUser.rol === 'VENDEDOR';
  document.querySelectorAll('.admin-only').forEach((el) => {
    el.classList.toggle('hidden', !esAdmin && !el.dataset.view);
    if (el.dataset.view === 'reportes') el.classList.toggle('hidden', !esStaff);
  });

  $('canchas-fecha').value = hoyISO();
  $('rep-inicio').value = haceDiasISO(7);
  $('rep-fin').value = hoyISO();
  refrescarTodo();
}

function logout() {
  sessionToken = '';
  currentUser = null;
  cart = [];
  localStorage.removeItem('spr_token');
  $('app-shell').classList.add('hidden');
  $('auth-screen').classList.remove('hidden');
}

// ---------- NAVEGACIÓN ----------
document.querySelectorAll('.nav-tab').forEach((btn) => {
  btn.addEventListener('click', () => {
    document.querySelectorAll('.nav-tab').forEach((b) => b.classList.remove('active'));
    document.querySelectorAll('.view').forEach((v) => v.classList.remove('active'));
    btn.classList.add('active');
    $(`view-${btn.dataset.view}`).classList.add('active');
    if (btn.dataset.view === 'reportes') cargarPreviewReporte();
    if (btn.dataset.view === 'pagos' || btn.dataset.view === 'patrones') cargarOperaciones();
  });
});

async function refrescarTodo() {
  await Promise.all([cargarCanchas(), cargarProductos(), cargarOperaciones()]);
}

// ---------- CANCHAS Y RESERVAS (RF-022, RF-023) ----------
$('canchas-fecha').addEventListener('change', cargarCanchas);

async function cargarCanchas() {
  try {
    const fecha = $('canchas-fecha').value || hoyISO();
    const data = await api(`/api/canchas?fecha=${encodeURIComponent(fecha)}`);
    const grid = $('canchas-grid');
    grid.innerHTML = '';

    data.canchas.forEach((c) => {
      const card = document.createElement('div');
      card.className = 'court-card';
      const slotsHtml = c.franjas.map((s) => {
        const cls = s.estado.toLowerCase();
        const label = s.estado === 'LIBRE' ? s.etiqueta : `${s.etiqueta.slice(0, 5)} (${s.estado === 'CONFIRMADA' ? 'Ocup.' : 'Pend.'})`;
        const disabled = s.estado !== 'LIBRE' ? 'disabled' : '';
        return `<button class="slot-btn ${cls}" ${disabled} onclick="reservarFranja('${c.id}','${fecha}',${s.horaInicio})">${label}</button>`;
      }).join('');
      card.innerHTML = `
        <div class="court-top">
          <div>
            <h4>${c.nombre}</h4>
            <span class="hint-text">${c.tipo} · Horario ${c.horaApertura}:00 - ${c.horaCierre}:00</span>
          </div>
          <span class="court-price">$${c.tarifaHora.toFixed(2)} / h</span>
        </div>
        <div class="slots-grid">${slotsHtml}</div>
      `;
      grid.appendChild(card);
    });

    $('reservas-tbody').innerHTML = data.reservas.map((r) => `
      <tr>
        <td><strong>${r.id}</strong></td>
        <td>${r.nombreCancha}</td>
        <td>${r.fecha}</td>
        <td>${r.franja}</td>
        <td>${r.correoCliente}</td>
        <td>$${r.monto.toFixed(2)}</td>
        <td><span class="badge-state st-${r.estado}">${r.estado}</span></td>
      </tr>
    `).join('');
  } catch (err) {
    toast(err.message, true);
  }
}

async function reservarFranja(idCancha, fecha, horaInicio) {
  try {
    const metodoPago = $('reserva-metodo').value;
    const res = await api('/api/reservas', {
      method: 'POST',
      body: { idCancha, fecha, horaInicio, metodoPago },
    });
    toast(`Reserva ${res.reserva.id} creada. Pago ${res.pago.idPago} en estado "${res.pago.estado}".`);
    await refrescarTodo();
  } catch (err) {
    toast(err.message, true);
  }
}

// ---------- TIENDA Y PEDIDOS (RF-007, RF-010, RF-030) ----------
$('tienda-buscar').addEventListener('input', () => { currentPage = 1; cargarProductos(); });
$('tienda-categoria').addEventListener('change', () => { currentPage = 1; cargarProductos(); });

function toggleNuevoProducto() {
  $('card-nuevo-producto').classList.toggle('hidden');
}

$('form-nuevo-producto').addEventListener('submit', async (e) => {
  e.preventDefault();
  try {
    await api('/api/productos', {
      method: 'POST',
      body: {
        nombre: $('prod-nombre').value,
        categoria: $('prod-categoria').value,
        precio: parseFloat($('prod-precio').value),
        stock: parseInt($('prod-stock').value, 10),
      },
    });
    $('form-nuevo-producto').reset();
    $('card-nuevo-producto').classList.add('hidden');
    toast('Producto registrado en el catálogo (RF-007).');
    await cargarProductos();
  } catch (err) {
    toast(err.message, true);
  }
});

async function cargarProductos() {
  try {
    const q = $('tienda-buscar').value || '';
    const cat = $('tienda-categoria').value || 'TODAS';
    const data = await api(`/api/productos?q=${encodeURIComponent(q)}&categoria=${encodeURIComponent(cat)}&page=${currentPage}`);

    const selectCat = $('tienda-categoria');
    if (selectCat.options.length <= 1 && data.categorias) {
      data.categorias.forEach((c) => {
        const opt = document.createElement('option');
        opt.value = c;
        opt.textContent = c;
        selectCat.appendChild(opt);
      });
    }

    $('catalogo-meta').textContent = `${data.totalItems} productos · Máx. 8 por página (RF-010) · Respuesta: ${data.responseTimeMs} ms`;
    $('paginacion-info').textContent = `Página ${data.page} de ${data.totalPages}`;
    $('btn-prev-page').disabled = data.page <= 1;
    $('btn-next-page').disabled = data.page >= data.totalPages;

    $('productos-grid').innerHTML = data.items.map((p) => `
      <div class="product-card">
        <div>
          <span class="prod-cat">${p.categoria}</span>
          <div class="prod-name">${p.nombre}</div>
        </div>
        <div>
          <div class="prod-meta">
            <span class="prod-price">$${p.precio.toFixed(2)}</span>
            <span class="hint-text">Disp: <strong>${p.stockDisponible}</strong>${p.stockReservadoTemporal > 0 ? ` (Temp: ${p.stockReservadoTemporal})` : ''}</span>
          </div>
          <button class="btn btn-primary btn-sm btn-full mt-16" ${p.stockDisponible <= 0 ? 'disabled' : ''}
            onclick="agregarCarrito('${p.id}','${p.nombre.replace(/'/g, "\\'")}',${p.precio},${p.stockDisponible})">
            ${p.stockDisponible > 0 ? 'Agregar al pedido' : 'Sin stock'}
          </button>
        </div>
      </div>
    `).join('');
  } catch (err) {
    toast(err.message, true);
  }
}

function cambiarPagina(delta) {
  currentPage += delta;
  cargarProductos();
}

function agregarCarrito(idProducto, nombre, precio, maxStock) {
  const existing = cart.find((i) => i.idProducto === idProducto);
  if (existing) {
    if (existing.cantidad >= maxStock) {
      toast('No hay más stock disponible para este producto.', true);
      return;
    }
    existing.cantidad++;
  } else {
    cart.push({ idProducto, nombre, precio, cantidad: 1 });
  }
  renderCarrito();
}

function quitarCarrito(idProducto) {
  cart = cart.filter((i) => i.idProducto !== idProducto);
  renderCarrito();
}

function renderCarrito() {
  if (cart.length === 0) {
    $('cart-items').innerHTML = '<p class="empty-note">Agrega snacks o bebidas del catálogo.</p>';
    $('cart-total').textContent = '$0.00';
    return;
  }
  let total = 0;
  $('cart-items').innerHTML = cart.map((i) => {
    total += i.precio * i.cantidad;
    return `
      <div class="cart-row">
        <div><strong>${i.cantidad}x</strong> ${i.nombre}</div>
        <div>
          <span>$${(i.precio * i.cantidad).toFixed(2)}</span>
          <button class="btn btn-ghost btn-sm" onclick="quitarCarrito('${i.idProducto}')">×</button>
        </div>
      </div>
    `;
  }).join('');
  $('cart-total').textContent = `$${total.toFixed(2)}`;
}

async function enviarPedido() {
  if (cart.length === 0) {
    toast('Agrega al menos un producto al pedido.', true);
    return;
  }
  try {
    const data = await api('/api/pedidos', {
      method: 'POST',
      body: {
        zonaEntrega: $('pedido-zona').value,
        metodoPago: $('pedido-metodo').value,
        items: cart.map((i) => ({ idProducto: i.idProducto, cantidad: i.cantidad })),
      },
    });
    cart = [];
    renderCarrito();
    toast(`Pedido ${data.pedido.id} registrado (stock reservado 5 min). Pago ${data.pago.idPago} pendiente.`);
    await refrescarTodo();
  } catch (err) {
    toast(err.message, true);
  }
}

// ---------- PAGOS, STATE Y ADAPTER (RF-038, RF-040) ----------
async function cargarOperaciones() {
  if (!sessionToken) return;
  try {
    const data = await api('/api/operaciones');
    $('adapter-provider-pill').textContent = data.proveedorBancario;
    const esStaff = currentUser && (currentUser.rol === 'ADMINISTRADOR' || currentUser.rol === 'VENDEDOR');

    $('pagos-tbody').innerHTML = data.pagos.map((pg) => {
      const acciones = [];
      if (pg.estado === 'pendiente') {
        if (pg.metodoPago === 'EFECTIVO' && esStaff) {
          acciones.push(`<button class="btn btn-primary btn-sm" onclick="confirmarEfectivo('${pg.idPago}')">Confirmar</button>`);
        }
        if (pg.metodoPago === 'TRANSFERENCIA') {
          acciones.push(`<button class="btn btn-gold btn-sm" onclick="seleccionarPagoAdapter('${pg.idPago}')">Validar</button>`);
        }
        acciones.push(`<button class="btn btn-amber btn-sm" onclick="expirarPago('${pg.idPago}')">Expirar 15m</button>`);
      } else if (pg.estado === 'confirmado' && esStaff) {
        acciones.push(`<button class="btn btn-danger btn-sm" onclick="reembolsarPago('${pg.idPago}')">Reembolsar</button>`);
      }
      const tiempoTxt = pg.estado === 'pendiente' ? `<br><small class="hint-text">Expira en ${pg.segundosParaExpirar}s</small>` : '';
      return `
        <tr>
          <td><strong>${pg.idPago}</strong></td>
          <td>${pg.tipoRecurso} ${pg.idRecursoAsociado}</td>
          <td>${pg.metodoPago}</td>
          <td>$${pg.monto.toFixed(2)}</td>
          <td><span class="badge-state st-${pg.estado}">${pg.estado}</span>${tiempoTxt}<br><small class="hint-text">${pg.claseEstado}</small></td>
          <td><small>${pg.referenciaBanco || '—'}</small></td>
          <td class="actions-cell">${acciones.join('') || '<small class="hint-text">Terminal</small>'}</td>
        </tr>
      `;
    }).join('');

    const pendientesTransf = data.pagos.filter((p) => p.estado === 'pendiente' && p.metodoPago === 'TRANSFERENCIA');
    $('adapter-id-pago').innerHTML = pendientesTransf.length
      ? pendientesTransf.map((p) => `<option value="${p.idPago}">${p.idPago} — ${p.tipoRecurso} ${p.idRecursoAsociado} ($${p.monto.toFixed(2)})</option>`).join('')
      : '<option value="">No hay transferencias pendientes</option>';

    $('traza-tbody').innerHTML = data.trazaPatrones.map((t) => `
      <tr>
        <td>${t.hora}</td>
        <td><strong>${t.patron}</strong></td>
        <td><span class="tag-info">${t.requisito}</span></td>
        <td>${t.detalle}</td>
      </tr>
    `).join('');
  } catch (err) {
    toast(err.message, true);
  }
}

function seleccionarPagoAdapter(idPago) {
  $('adapter-id-pago').value = idPago;
  $('adapter-token').focus();
}

function setTokenPreset(tok) {
  $('adapter-token').value = tok;
}

$('form-adapter').addEventListener('submit', async (e) => {
  e.preventDefault();
  const idPago = $('adapter-id-pago').value;
  if (!idPago) {
    toast('No hay pago en transferencia pendiente seleccionado.', true);
    return;
  }
  try {
    const res = await api('/api/pagos/procesar', {
      method: 'POST',
      body: {
        idPago,
        ambienteBanco: $('adapter-ambiente').value,
        tokenTransaccion: $('adapter-token').value,
      },
    });
    const rb = res.respuestaBancaria;
    const box = $('adapter-result');
    box.classList.remove('hidden');
    box.innerHTML = `
      <strong>Resultado Adapter (${rb.codigoEstado}):</strong> ${rb.mensaje}<br>
      Ref: <code>${rb.referenciaBanco || 'N/A'}</code> · Intentos: <strong>${rb.intentosRealizados}</strong> · Idempotente: <strong>${rb.desdeCacheIdempotente}</strong>
    `;
    toast(`Pago ${res.pago.idPago}: estado "${res.pago.estado}".`);
    await refrescarTodo();
  } catch (err) {
    toast(err.message, true);
  }
});

async function confirmarEfectivo(idPago) {
  try {
    await api('/api/pagos/procesar', { method: 'POST', body: { idPago, ambienteBanco: '', tokenTransaccion: '' } });
    toast(`Pago en efectivo ${idPago} confirmado (State -> Confirmado).`);
    await refrescarTodo();
  } catch (err) {
    toast(err.message, true);
  }
}

async function expirarPago(idPago) {
  try {
    const res = await api('/api/pagos/expirar', { method: 'POST', body: { idPago } });
    toast(`Expiración ejecutada: ${res.pago.idPago} liberó ${res.pago.idRecursoAsociado}.`);
    await refrescarTodo();
  } catch (err) {
    toast(err.message, true);
  }
}

async function reembolsarPago(idPago) {
  try {
    await api('/api/pagos/reembolsar', { method: 'POST', body: { idPago } });
    toast(`Pago ${idPago} reembolsado (descontado en RF-044).`);
    await refrescarTodo();
  } catch (err) {
    toast(err.message, true);
  }
}

// ---------- REPORTES Y STRATEGY (RF-044) ----------
async function cargarPreviewReporte() {
  try {
    const q = new URLSearchParams({
      tipo: $('rep-tipo').value,
      inicio: $('rep-inicio').value,
      fin: $('rep-fin').value,
      metodo: $('rep-metodo').value,
    });
    const data = await api(`/api/reportes/preview?${q.toString()}`);
    $('rep-titulo-tabla').textContent = `Reporte: ${data.tipoReporte} (${data.fechaInicio} a ${data.fechaFin})`;
    $('rep-tiempo').textContent = `${data.filas.length} registros · ${data.responseTimeMs} ms (< 5s)`;

    if (data.tipoReporte === 'INGRESOS') {
      $('reporte-kpis').innerHTML = `
        <div class="kpi-card"><span>Ingresos Tienda</span><strong>$${data.totalTienda.toFixed(2)}</strong></div>
        <div class="kpi-card"><span>Ingresos Canchas</span><strong>$${data.totalCanchas.toFixed(2)}</strong></div>
        <div class="kpi-card"><span>Devoluciones</span><strong>-$${data.totalDevoluciones.toFixed(2)}</strong></div>
        <div class="kpi-card"><span>Total Neto (RF-044)</span><strong>$${data.totalNeto.toFixed(2)}</strong></div>
      `;
    } else {
      $('reporte-kpis').innerHTML = `
        <div class="kpi-card"><span>Reporte Activo</span><strong>${data.tipoReporte}</strong></div>
        <div class="kpi-card"><span>Registros Encontrados</span><strong>${data.filas.length}</strong></div>
      `;
    }

    $('reporte-filas').innerHTML = data.filas.length
      ? data.filas.map((f) => `<li>${f}</li>`).join('')
      : '<li class="empty-note">Sin registros para los filtros seleccionados.</li>';
  } catch (err) {
    toast(err.message, true);
  }
}

function descargarReporte(formato) {
  const q = new URLSearchParams({
    tipo: $('rep-tipo').value,
    formato,
    inicio: $('rep-inicio').value,
    fin: $('rep-fin').value,
    metodo: $('rep-metodo').value,
    token: sessionToken,
  });
  window.open(`/api/reportes/exportar?${q.toString()}`, '_blank');
  toast(`Descargando reporte con Strategy (${formato})...`);
  setTimeout(cargarOperaciones, 600);
}

// ---------- AUTO-SESIÓN ----------
(async function init() {
  if (!sessionToken) return;
  try {
    const data = await api('/api/me');
    iniciarSesionEnUI({ token: sessionToken, usuario: data.usuario });
  } catch {
    logout();
  }
})();
