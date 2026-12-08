package vista;

import controlador.EstudianteController;
import modelo.Estudiante;
import modelo.iterator.IteradorEstudiantes;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.List;
import java.util.Locale;

/**
 * Panel grafico principal (Swing) sobrio y funcional para el CRUD de Estudiantes.
 *
 * Evidencia visual de los 6 patrones de diseno:
 * - [FACADE]: Toda la vista invoca exclusivamente a EstudianteController -> GestionAcademicaFacade.
 * - [ITERATOR]: Selector de vista en tabla (Todos, Aprobados, No Aprobados, Supletorio, Ranking).
 * - [COMPOSITE]: Panel de rubros ponderados por parcial y arbol consolidado semestral.
 * - [DECORATOR]: Casillas de bonos/penalizacion y calculo dinamico sobre el promedio base.
 * - [STATE]: Panel de estado academico, diagnostico y habilitacion contextual de Supletorio/Certificado.
 * - [MEDIATOR]: Panel inferior de alertas tempranas y bitacora de auditoria en vivo.
 */
public class PanelAcademico extends JPanel {
    private final EstudianteController controlador;

    private final JTextField txtId = new JTextField(11);
    private final JTextField txtApellidos = new JTextField(15);
    private final JTextField txtNombres = new JTextField(15);
    private final JTextField txtEmail = new JTextField(18);
    private final JTextField txtP1 = new JTextField(5);
    private final JTextField txtP2 = new JTextField(5);
    private final JTextField txtP3 = new JTextField(5);
    private final JTextField txtPromedio = new JTextField(5);
    private final JTextField txtResultado = new JTextField(11);
    private final JTextField txtEstado = new JTextField(11);

    private final JComboBox<String> cmbRecorrido = new JComboBox<>(new String[] {
        "Todos (Secuencial)",
        "Solo APROBADO",
        "Solo NO APROBADO",
        "Estado SUPLETORIO",
        "Ranking por Promedio"
    });
    private final DefaultTableModel modeloTabla;
    private final JTable tablaEstudiantes;

    private final JComboBox<Integer> cmbParcialRubro = new JComboBox<>(new Integer[] { 1, 2, 3 });
    private final JTextField txtNombreRubro = new JTextField(9);
    private final JTextField txtNotaRubro = new JTextField(4);
    private final JTextField txtPesoRubro = new JTextField(4);
    private final JTextArea areaComposite = new JTextArea(6, 30);

    private final JCheckBox chkAsistencia = new JCheckBox("Asistencia destacada (+0.50)");
    private final JCheckBox chkProyecto = new JCheckBox("Proyecto integrador (+1.00)");
    private final JCheckBox chkHonor = new JCheckBox("Mencion de honor (>=18)", true);
    private final JTextField txtPenalizacion = new JTextField("0.00", 5);
    private final JLabel lblNotaDecorada = new JLabel("Nota final decorada: --");
    private final JTextArea areaDecorator = new JTextArea(3, 30);

    private final JTextArea areaDiagnosticoState = new JTextArea("Seleccione un estudiante para ver su estado.", 3, 30);
    private final JTextField txtNotaSupletorio = new JTextField(5);
    private final JButton btnAplicarSupletorio = new JButton("Registrar Supletorio");
    private final JButton btnEmitirCertificado = new JButton("Emitir Certificado");

    private final JTextArea areaMediator = new JTextArea(6, 60);

    public PanelAcademico(EstudianteController controlador) {
        this.controlador = controlador;

        modeloTabla = new DefaultTableModel(
            new Object[] { "ID", "Apellidos", "Nombres", "Email", "P1", "P2", "P3", "Prom.", "Resultado", "Estado" },
            0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaEstudiantes = new JTable(modeloTabla);
        tablaEstudiantes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaEstudiantes.setRowHeight(22);

        construirInterfaz();
        configurarEventos();
        recargarTabla();
        if (modeloTabla.getRowCount() > 0) {
            tablaEstudiantes.setRowSelectionInterval(0, 0);
            cargarEstudianteEnFormulario(String.valueOf(modeloTabla.getValueAt(0, 0)));
        }
        actualizarPanelMediator();
    }

    private void construirInterfaz() {
        setLayout(new BorderLayout(8, 8));
        setBorder(new EmptyBorder(10, 10, 10, 10));
        setBackground(new Color(245, 246, 248));

        JLabel titulo = new JLabel("Sistema Academico CRUD Estudiantes | MVC + Facade, Composite, Decorator, Iterator, Mediator y State");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 13));
        titulo.setForeground(new Color(20, 55, 95));
        titulo.setBorder(new EmptyBorder(0, 2, 4, 2));
        add(titulo, BorderLayout.NORTH);

        JPanel panelIzquierdo = new JPanel(new BorderLayout(6, 6));
        panelIzquierdo.setOpaque(false);
        panelIzquierdo.add(crearPanelFormularioCrud(), BorderLayout.NORTH);
        panelIzquierdo.add(crearPanelTablaIterator(), BorderLayout.CENTER);

        JPanel panelDerecho = new JPanel(new GridLayout(3, 1, 6, 6));
        panelDerecho.setOpaque(false);
        panelDerecho.setPreferredSize(new Dimension(430, 0));
        panelDerecho.add(crearPanelComposite());
        panelDerecho.add(crearPanelDecorator());
        panelDerecho.add(crearPanelState());

        JSplitPane splitCentral = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, panelIzquierdo, panelDerecho);
        splitCentral.setResizeWeight(0.62);
        splitCentral.setDividerLocation(680);
        add(splitCentral, BorderLayout.CENTER);
        add(crearPanelMediator(), BorderLayout.SOUTH);
    }

    private JPanel crearPanelFormularioCrud() {
        JPanel panel = new JPanel(new BorderLayout(4, 6));
        panel.setBackground(Color.WHITE);
        panel.setBorder(crearTituloBorde("Datos del Estudiante y Notas Parciales [Patron Facade: GestionAcademicaFacade]"));

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 4, 3, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        configurarSoloLectura(txtPromedio);
        configurarSoloLectura(txtResultado);
        configurarSoloLectura(txtEstado);

        for (JTextField f : new JTextField[] { txtId, txtApellidos, txtNombres, txtEmail, txtP1, txtP2, txtP3, txtPromedio, txtResultado, txtEstado }) {
            f.setMinimumSize(new Dimension(75, 24));
        }

        gbc.gridy = 0;
        gbc.weightx = 0.0; gbc.gridx = 0; grid.add(new JLabel("ID (L00XXXXXX):"), gbc);
        gbc.weightx = 1.0; gbc.gridx = 1; grid.add(txtId, gbc);
        gbc.weightx = 0.0; gbc.gridx = 2; grid.add(new JLabel("Email:"), gbc);
        gbc.weightx = 2.0; gbc.gridx = 3; gbc.gridwidth = 3; grid.add(txtEmail, gbc);
        gbc.gridwidth = 1;

        gbc.gridy = 1;
        gbc.weightx = 0.0; gbc.gridx = 0; grid.add(new JLabel("Apellidos:"), gbc);
        gbc.weightx = 1.0; gbc.gridx = 1; grid.add(txtApellidos, gbc);
        gbc.weightx = 0.0; gbc.gridx = 2; grid.add(new JLabel("Nombres:"), gbc);
        gbc.weightx = 2.0; gbc.gridx = 3; gbc.gridwidth = 3; grid.add(txtNombres, gbc);
        gbc.gridwidth = 1;

        gbc.gridy = 2;
        gbc.weightx = 0.0; gbc.gridx = 0; grid.add(new JLabel("Nota P1 (0-20):"), gbc);
        gbc.weightx = 1.0; gbc.gridx = 1; grid.add(txtP1, gbc);
        gbc.weightx = 0.0; gbc.gridx = 2; grid.add(new JLabel("Nota P2 (0-20):"), gbc);
        gbc.weightx = 1.0; gbc.gridx = 3; grid.add(txtP2, gbc);
        gbc.weightx = 0.0; gbc.gridx = 4; grid.add(new JLabel("Nota P3 (0-20):"), gbc);
        gbc.weightx = 1.0; gbc.gridx = 5; grid.add(txtP3, gbc);

        gbc.gridy = 3;
        gbc.weightx = 0.0; gbc.gridx = 0; grid.add(new JLabel("Promedio (calc.):"), gbc);
        gbc.weightx = 1.0; gbc.gridx = 1; grid.add(txtPromedio, gbc);
        gbc.weightx = 0.0; gbc.gridx = 2; grid.add(new JLabel("Resultado:"), gbc);
        gbc.weightx = 1.0; gbc.gridx = 3; grid.add(txtResultado, gbc);
        gbc.weightx = 0.0; gbc.gridx = 4; grid.add(new JLabel("Estado:"), gbc);
        gbc.weightx = 1.0; gbc.gridx = 5; grid.add(txtEstado, gbc);

        panel.add(grid, BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        botones.setOpaque(false);
        JButton btnRegistrar = new JButton("Registrar");
        JButton btnActualizarDatos = new JButton("Modificar Datos");
        JButton btnActualizarNotas = new JButton("Actualizar Notas P1-P3");
        JButton btnEliminar = new JButton("Eliminar");
        JButton btnLimpiar = new JButton("Limpiar");

        btnRegistrar.addActionListener(e -> accionRegistrar());
        btnActualizarDatos.addActionListener(e -> accionModificarDatos());
        btnActualizarNotas.addActionListener(e -> accionActualizarNotas());
        btnEliminar.addActionListener(e -> accionEliminar());
        btnLimpiar.addActionListener(e -> limpiarFormulario());

        botones.add(btnRegistrar);
        botones.add(btnActualizarDatos);
        botones.add(btnActualizarNotas);
        botones.add(btnEliminar);
        botones.add(btnLimpiar);
        panel.add(botones, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearPanelTablaIterator() {
        JPanel panel = new JPanel(new BorderLayout(4, 4));
        panel.setBackground(Color.WHITE);
        panel.setBorder(crearTituloBorde("Listado y Consultas [Patron Iterator: CatalogoEstudiantes]"));

        JPanel barraFiltro = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        barraFiltro.setOpaque(false);
        barraFiltro.add(new JLabel("Estrategia de recorrido (Iterator):"));
        barraFiltro.add(cmbRecorrido);
        JButton btnRefrescar = new JButton("Aplicar Recorrido");
        btnRefrescar.addActionListener(e -> recargarTabla());
        barraFiltro.add(btnRefrescar);

        panel.add(barraFiltro, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablaEstudiantes), BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelComposite() {
        JPanel panel = new JPanel(new BorderLayout(4, 4));
        panel.setBackground(Color.WHITE);
        panel.setBorder(crearTituloBorde("Desglose de Parciales por Rubros [Patron Composite]"));

        JPanel controles = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
        controles.setOpaque(false);
        controles.add(new JLabel("P:"));
        controles.add(cmbParcialRubro);
        controles.add(new JLabel("Rubro:"));
        controles.add(txtNombreRubro);
        controles.add(new JLabel("Nota:"));
        controles.add(txtNotaRubro);
        controles.add(new JLabel("Peso:"));
        controles.add(txtPesoRubro);
        JButton btnAgregarRubro = new JButton("+ Rubro");
        btnAgregarRubro.addActionListener(e -> accionAgregarRubro());
        controles.add(btnAgregarRubro);

        areaComposite.setEditable(false);
        areaComposite.setFont(new Font("Monospaced", Font.PLAIN, 11));
        areaComposite.setBackground(new Color(248, 249, 251));

        panel.add(controles, BorderLayout.NORTH);
        panel.add(new JScrollPane(areaComposite), BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelDecorator() {
        JPanel panel = new JPanel(new BorderLayout(4, 4));
        panel.setBackground(Color.WHITE);
        panel.setBorder(crearTituloBorde("Bonos y Penalizaciones [Patron Decorator]"));

        JPanel opciones = new JPanel(new GridLayout(2, 2, 4, 2));
        opciones.setOpaque(false);
        chkAsistencia.setOpaque(false);
        chkProyecto.setOpaque(false);
        chkHonor.setOpaque(false);
        opciones.add(chkAsistencia);
        opciones.add(chkProyecto);
        opciones.add(chkHonor);

        JPanel penPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        penPanel.setOpaque(false);
        penPanel.add(new JLabel("Penal.:"));
        penPanel.add(txtPenalizacion);
        JButton btnAplicarDec = new JButton("Aplicar");
        btnAplicarDec.addActionListener(e -> accionAplicarDecorator());
        penPanel.add(btnAplicarDec);
        opciones.add(penPanel);

        areaDecorator.setEditable(false);
        areaDecorator.setLineWrap(true);
        areaDecorator.setWrapStyleWord(true);
        areaDecorator.setFont(new Font("SansSerif", Font.PLAIN, 11));
        areaDecorator.setBackground(new Color(248, 249, 251));

        lblNotaDecorada.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblNotaDecorada.setForeground(new Color(20, 75, 45));

        panel.add(opciones, BorderLayout.NORTH);
        panel.add(new JScrollPane(areaDecorator), BorderLayout.CENTER);
        panel.add(lblNotaDecorada, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearPanelState() {
        JPanel panel = new JPanel(new BorderLayout(4, 4));
        panel.setBackground(Color.WHITE);
        panel.setBorder(crearTituloBorde("Ciclo Academico y Supletorio [Patron State]"));

        areaDiagnosticoState.setEditable(false);
        areaDiagnosticoState.setLineWrap(true);
        areaDiagnosticoState.setWrapStyleWord(true);
        areaDiagnosticoState.setFont(new Font("SansSerif", Font.PLAIN, 11));
        areaDiagnosticoState.setBackground(new Color(248, 249, 251));
        panel.add(new JScrollPane(areaDiagnosticoState), BorderLayout.NORTH);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        acciones.setOpaque(false);
        acciones.add(new JLabel("Nota Supletorio (0-20):"));
        acciones.add(txtNotaSupletorio);
        acciones.add(btnAplicarSupletorio);
        acciones.add(btnEmitirCertificado);

        btnAplicarSupletorio.setEnabled(false);
        btnEmitirCertificado.setEnabled(false);
        btnAplicarSupletorio.addActionListener(e -> accionSupletorio());
        btnEmitirCertificado.addActionListener(e -> accionCertificado());

        panel.add(acciones, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelMediator() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(crearTituloBorde("Alertas Tempranas y Bitacora de Auditoria [Patron Mediator]"));

        areaMediator.setEditable(false);
        areaMediator.setFont(new Font("Monospaced", Font.PLAIN, 11));
        areaMediator.setBackground(new Color(248, 249, 251));
        panel.add(new JScrollPane(areaMediator), BorderLayout.CENTER);
        return panel;
    }

    private static TitledBorder crearTituloBorde(String titulo) {
        TitledBorder border = BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(180, 190, 205)), titulo
        );
        border.setTitleFont(new Font("SansSerif", Font.BOLD, 11));
        border.setTitleColor(new Color(30, 60, 100));
        return border;
    }

    private static void configurarSoloLectura(JTextField campo) {
        campo.setEditable(false);
        campo.setBackground(new Color(235, 238, 242));
        campo.setFont(new Font("SansSerif", Font.BOLD, 12));
    }

    private void configurarEventos() {
        cmbRecorrido.addActionListener(e -> recargarTabla());
        tablaEstudiantes.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tablaEstudiantes.getSelectedRow() >= 0) {
                String id = String.valueOf(modeloTabla.getValueAt(tablaEstudiantes.getSelectedRow(), 0));
                cargarEstudianteEnFormulario(id);
            }
        });
    }

    public void cargarEstudianteEnFormulario(String id) {
        try {
            Estudiante est = controlador.consultarPorId(id);
            txtId.setText(est.getId());
            txtApellidos.setText(est.getApellidos());
            txtNombres.setText(est.getNombres());
            txtEmail.setText(est.getEmail());
            txtP1.setText(String.format(Locale.US, "%.2f", est.getNotaParcial(1)));
            txtP2.setText(String.format(Locale.US, "%.2f", est.getNotaParcial(2)));
            txtP3.setText(String.format(Locale.US, "%.2f", est.getNotaParcial(3)));
            txtPromedio.setText(String.format(Locale.US, "%.2f", est.getPromedio()));
            txtResultado.setText(est.getResultado());
            txtEstado.setText(est.getNombreEstado());

            areaComposite.setText(controlador.obtenerDetalleComposite(est.getId()));

            chkAsistencia.setSelected(est.isAsistenciaDestacada());
            chkProyecto.setSelected(est.isProyectoIntegrador());
            txtPenalizacion.setText(String.format(Locale.US, "%.2f", est.getPenalizacionAcumulada()));
            actualizarVistaDecorator(est.getId());

            areaDiagnosticoState.setText(est.getNombreEstado() + ": " + est.obtenerDiagnosticoEstado());
            btnAplicarSupletorio.setEnabled("SUPLETORIO".equals(est.getNombreEstado()));
            btnEmitirCertificado.setEnabled(est.puedeGenerarCertificado());
        } catch (Exception ex) {
            mostrarError(ex);
        }
    }

    private void actualizarVistaDecorator(String id) {
        double notaDec = controlador.calcularNotaFinalDecorada(
            id, chkAsistencia.isSelected(), chkProyecto.isSelected(), true, chkHonor.isSelected()
        );
        String desc = controlador.describirCalculoDecorado(
            id, chkAsistencia.isSelected(), chkProyecto.isSelected(), true, chkHonor.isSelected()
        );
        lblNotaDecorada.setText(String.format(Locale.US, "Nota final decorada: %.2f / 20.00", notaDec));
        areaDecorator.setText(desc);
    }

    public void recargarTabla() {
        modeloTabla.setRowCount(0);
        IteradorEstudiantes it = switch (cmbRecorrido.getSelectedIndex()) {
            case 1 -> controlador.iterarPorResultado("APROBADO");
            case 2 -> controlador.iterarPorResultado("NO APROBADO");
            case 3 -> controlador.iterarPorEstado("SUPLETORIO");
            case 4 -> controlador.iterarRanking();
            default -> controlador.iterarTodos();
        };

        while (it.tieneSiguiente()) {
            Estudiante est = it.siguiente();
            modeloTabla.addRow(new Object[] {
                est.getId(),
                est.getApellidos(),
                est.getNombres(),
                est.getEmail(),
                String.format(Locale.US, "%.2f", est.getNotaParcial(1)),
                String.format(Locale.US, "%.2f", est.getNotaParcial(2)),
                String.format(Locale.US, "%.2f", est.getNotaParcial(3)),
                String.format(Locale.US, "%.2f", est.getPromedio()),
                est.getResultado(),
                est.getNombreEstado()
            });
        }
    }

    public void actualizarPanelMediator() {
        StringBuilder sb = new StringBuilder();
        List<String> alertas = controlador.obtenerAlertas();
        sb.append("=== ALERTAS ACADEMICAS (").append(alertas.size()).append(") ===\n");
        if (alertas.isEmpty()) {
            sb.append("Sin alertas tempranas en la sesion actual.\n");
        } else {
            for (String a : alertas) {
                sb.append(a).append('\n');
            }
        }
        List<String> auditoria = controlador.obtenerAuditoria();
        sb.append("\n=== BITACORA DE AUDITORIA (").append(auditoria.size()).append(" eventos) ===\n");
        for (String r : auditoria) {
            sb.append(r).append('\n');
        }
        areaMediator.setText(sb.toString());
    }

    private double parsearDecimal(String texto, String campo) {
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El campo " + campo + " debe ser un numero decimal valido.");
        }
    }

    private void accionRegistrar() {
        try {
            Estudiante est = controlador.registrar(
                txtId.getText(),
                txtApellidos.getText(),
                txtNombres.getText(),
                txtEmail.getText(),
                parsearDecimal(txtP1.getText(), "Nota P1"),
                parsearDecimal(txtP2.getText(), "Nota P2"),
                parsearDecimal(txtP3.getText(), "Nota P3")
            );
            recargarTabla();
            cargarEstudianteEnFormulario(est.getId());
            actualizarPanelMediator();
            JOptionPane.showMessageDialog(this, "Estudiante registrado correctamente.");
        } catch (Exception ex) {
            mostrarError(ex);
        }
    }

    private void accionModificarDatos() {
        try {
            Estudiante est = controlador.modificarDatos(
                txtId.getText(),
                txtApellidos.getText(),
                txtNombres.getText(),
                txtEmail.getText()
            );
            recargarTabla();
            cargarEstudianteEnFormulario(est.getId());
            actualizarPanelMediator();
            JOptionPane.showMessageDialog(this, "Datos personales actualizados.");
        } catch (Exception ex) {
            mostrarError(ex);
        }
    }

    private void accionActualizarNotas() {
        try {
            Estudiante est = controlador.actualizarTresParciales(
                txtId.getText(),
                parsearDecimal(txtP1.getText(), "Nota P1"),
                parsearDecimal(txtP2.getText(), "Nota P2"),
                parsearDecimal(txtP3.getText(), "Nota P3")
            );
            recargarTabla();
            cargarEstudianteEnFormulario(est.getId());
            actualizarPanelMediator();
        } catch (Exception ex) {
            mostrarError(ex);
        }
    }

    private void accionEliminar() {
        try {
            String id = txtId.getText().trim();
            controlador.eliminar(id);
            limpiarFormulario();
            recargarTabla();
            actualizarPanelMediator();
            JOptionPane.showMessageDialog(this, "Estudiante eliminado.");
        } catch (Exception ex) {
            mostrarError(ex);
        }
    }

    private void accionAgregarRubro() {
        try {
            int parcial = (Integer) cmbParcialRubro.getSelectedItem();
            Estudiante est = controlador.agregarRubroParcial(
                txtId.getText().trim(),
                parcial,
                txtNombreRubro.getText(),
                parsearDecimal(txtNotaRubro.getText(), "Nota Rubro"),
                parsearDecimal(txtPesoRubro.getText(), "Peso Rubro")
            );
            txtNombreRubro.setText("");
            txtNotaRubro.setText("");
            txtPesoRubro.setText("");
            recargarTabla();
            cargarEstudianteEnFormulario(est.getId());
            actualizarPanelMediator();
        } catch (Exception ex) {
            mostrarError(ex);
        }
    }

    private void accionAplicarDecorator() {
        try {
            String id = txtId.getText().trim();
            double penalizacion = parsearDecimal(txtPenalizacion.getText(), "Penalizacion");
            controlador.configurarReglasDecorator(id, chkAsistencia.isSelected(), chkProyecto.isSelected(), penalizacion);
            actualizarVistaDecorator(id);
            actualizarPanelMediator();
        } catch (Exception ex) {
            mostrarError(ex);
        }
    }

    private void accionSupletorio() {
        try {
            String id = txtId.getText().trim();
            double notaSup = parsearDecimal(txtNotaSupletorio.getText(), "Nota Supletorio");
            controlador.aplicarSupletorio(id, notaSup);
            txtNotaSupletorio.setText("");
            recargarTabla();
            cargarEstudianteEnFormulario(id);
            actualizarPanelMediator();
        } catch (Exception ex) {
            mostrarError(ex);
        }
    }

    private void accionCertificado() {
        try {
            String cert = controlador.emitirCertificado(txtId.getText().trim());
            JOptionPane.showMessageDialog(this, cert, "Certificado Academico", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            mostrarError(ex);
        }
    }

    private void limpiarFormulario() {
        txtId.setText("");
        txtApellidos.setText("");
        txtNombres.setText("");
        txtEmail.setText("");
        txtP1.setText("");
        txtP2.setText("");
        txtP3.setText("");
        txtPromedio.setText("");
        txtResultado.setText("");
        txtEstado.setText("");
        areaComposite.setText("");
        areaDecorator.setText("");
        lblNotaDecorada.setText("Nota final decorada: --");
        areaDiagnosticoState.setText("Seleccione un estudiante para ver su estado.");
        btnAplicarSupletorio.setEnabled(false);
        btnEmitirCertificado.setEnabled(false);
        tablaEstudiantes.clearSelection();
    }

    private void mostrarError(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Validacion / Error", JOptionPane.ERROR_MESSAGE);
    }
}
