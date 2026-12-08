package vista;

import comando.*;
import estrategia.*;
import modelo.Estudiante;
import receptor.EstudianteRepositorio;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * [Patrón Command - Client] y selector de [Patrón Strategy]
 * Crea los comandos concretos al presionar los botones y selecciona dinámicamente
 * la estrategia de ordenamiento para la tabla sin mezclar lógica de negocio aquí.
 */
public class PantallaPrincipal extends JFrame {
    private final EstudianteRepositorio repositorio;
    private final InvocadorComandos invocador;

    private JTextField txtCodigo;
    private JTextField txtNombres;
    private JTextField txtApellidos;
    private JTextField txtCorreo;
    private JComboBox<EstrategiaOrdenamiento> cmbOrden;
    private JTable tablaEstudiantes;
    private DefaultTableModel modeloTabla;

    public PantallaPrincipal(EstudianteRepositorio repositorio, InvocadorComandos invocador) {
        this.repositorio = repositorio;
        this.invocador = invocador;
        configurarVentana();
        inicializarComponentes();
        cargarTabla();
    }

    private void configurarVentana() {
        setTitle("CRUD de Estudiantes - Patrones Command y Strategy");
        setSize(820, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
    }

    private void inicializarComponentes() {
        // Panel superior: Formulario de 4 campos obligatorios
        JPanel panelFormulario = new JPanel(new GridLayout(4, 2, 8, 8));
        panelFormulario.setBorder(BorderFactory.createTitledBorder("Datos del Estudiante"));

        txtCodigo = new JTextField();
        txtCodigo.setEditable(true);
        txtCodigo.setBackground(Color.WHITE);
        txtCodigo.setToolTipText("Obligatorio y único: estructura L00XXXXXX (ej. L00412021)");

        txtNombres = new JTextField();
        txtApellidos = new JTextField();
        txtCorreo = new JTextField();

        panelFormulario.add(new JLabel("ID (L00XXXXXX):"));
        panelFormulario.add(txtCodigo);
        panelFormulario.add(new JLabel("Nombres:"));
        panelFormulario.add(txtNombres);
        panelFormulario.add(new JLabel("Apellidos:"));
        panelFormulario.add(txtApellidos);
        panelFormulario.add(new JLabel("Email:"));
        panelFormulario.add(txtCorreo);

        // Panel de botones (Disparadores de Comandos y selector de Estrategia)
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        JButton btnRegistrar = new JButton("Registrar");
        JButton btnActualizar = new JButton("Actualizar");
        JButton btnEliminar = new JButton("Eliminar");
        JButton btnLimpiar = new JButton("Limpiar Campos");

        // Selector de estrategia de ordenamiento sin usar condicionales if/switch
        cmbOrden = new JComboBox<>(new EstrategiaOrdenamiento[]{
            new OrdenPorCodigo(),
            new OrdenPorApellidos(),
            new OrdenPorEmail()
        });

        panelBotones.add(btnRegistrar);
        panelBotones.add(btnActualizar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnLimpiar);
        panelBotones.add(new JLabel("Ordenar por:"));
        panelBotones.add(cmbOrden);

        JPanel panelNorte = new JPanel(new BorderLayout());
        panelNorte.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        panelNorte.add(panelFormulario, BorderLayout.CENTER);
        panelNorte.add(panelBotones, BorderLayout.SOUTH);

        add(panelNorte, BorderLayout.NORTH);

        // Panel central: Tabla de registros
        String[] columnas = {"ID", "Nombres", "Apellidos", "Email"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaEstudiantes = new JTable(modeloTabla);
        tablaEstudiantes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(tablaEstudiantes);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Estudiantes Registrados (datos/estudiantes.txt)"));
        add(scrollPane, BorderLayout.CENTER);

        // Eventos de botones -> Creación y envío de Comandos al Invocador
        btnRegistrar.addActionListener(e -> accionRegistrar());
        btnActualizar.addActionListener(e -> accionActualizar());
        btnEliminar.addActionListener(e -> accionEliminar());
        btnLimpiar.addActionListener(e -> limpiarCampos());
        // Al cambiar la estrategia seleccionada, se recarga la tabla con el nuevo orden
        cmbOrden.addActionListener(e -> cargarTabla());

        // Al hacer clic en una fila, cargar datos en el formulario y proteger el ID
        tablaEstudiantes.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tablaEstudiantes.getSelectedRow() != -1) {
                int fila = tablaEstudiantes.getSelectedRow();
                txtCodigo.setText(modeloTabla.getValueAt(fila, 0).toString());
                txtCodigo.setEditable(false);
                txtCodigo.setBackground(new Color(235, 235, 235));
                txtNombres.setText(modeloTabla.getValueAt(fila, 1).toString());
                txtApellidos.setText(modeloTabla.getValueAt(fila, 2).toString());
                txtCorreo.setText(modeloTabla.getValueAt(fila, 3).toString());
            }
        });
    }

    private void accionRegistrar() {
        if (!txtCodigo.isEditable()) {
            JOptionPane.showMessageDialog(this, "Presione 'Limpiar Campos' antes de registrar un nuevo estudiante.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            if (txtCodigo.getText().trim().isEmpty() ||
                txtNombres.getText().trim().isEmpty() ||
                txtApellidos.getText().trim().isEmpty() ||
                txtCorreo.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Todos los campos son obligatorios (ID, Nombres, Apellidos y Email).", "Campos obligatorios", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Comando cmd = new RegistrarComando(
                repositorio,
                txtCodigo.getText(),
                txtNombres.getText(),
                txtApellidos.getText(),
                txtCorreo.getText()
            );
            invocador.ejecutarComando(cmd);
            JOptionPane.showMessageDialog(this, "Estudiante registrado correctamente.");
            limpiarCampos();
            cargarTabla();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void accionActualizar() {
        String codigo = txtCodigo.getText().trim();
        if (codigo.isEmpty() || tablaEstudiantes.getSelectedRow() == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione primero un estudiante de la tabla.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            if (txtNombres.getText().trim().isEmpty() ||
                txtApellidos.getText().trim().isEmpty() ||
                txtCorreo.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Todos los campos obligatorios deben completarse.", "Campos obligatorios", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Comando cmd = new ActualizarComando(
                repositorio,
                codigo,
                txtNombres.getText(),
                txtApellidos.getText(),
                txtCorreo.getText()
            );
            invocador.ejecutarComando(cmd);
            JOptionPane.showMessageDialog(this, "Estudiante actualizado correctamente.");
            limpiarCampos();
            cargarTabla();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void accionEliminar() {
        String codigo = txtCodigo.getText().trim();
        if (codigo.isEmpty() || tablaEstudiantes.getSelectedRow() == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione primero un estudiante de la tabla.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "¿Está seguro de eliminar al estudiante " + codigo + "?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                Comando cmd = new EliminarComando(repositorio, codigo);
                invocador.ejecutarComando(cmd);
                JOptionPane.showMessageDialog(this, "Estudiante eliminado.");
                limpiarCampos();
                cargarTabla();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void cargarTabla() {
        // Obtiene la estrategia activa del JComboBox y la inyecta en ListarComando
        EstrategiaOrdenamiento estrategia = (EstrategiaOrdenamiento) cmbOrden.getSelectedItem();
        Comando cmdListar = new ListarComando(repositorio, estrategia, this::actualizarModeloTabla);
        invocador.ejecutarComando(cmdListar);
    }

    private void actualizarModeloTabla(List<Estudiante> lista) {
        modeloTabla.setRowCount(0);
        for (Estudiante est : lista) {
            modeloTabla.addRow(new Object[]{
                est.getCodigo(),
                est.getNombres(),
                est.getApellidos(),
                est.getCorreo()
            });
        }
    }

    private void limpiarCampos() {
        txtCodigo.setText("");
        txtCodigo.setEditable(true);
        txtCodigo.setBackground(Color.WHITE);
        txtNombres.setText("");
        txtApellidos.setText("");
        txtCorreo.setText("");
        tablaEstudiantes.clearSelection();
    }
}
