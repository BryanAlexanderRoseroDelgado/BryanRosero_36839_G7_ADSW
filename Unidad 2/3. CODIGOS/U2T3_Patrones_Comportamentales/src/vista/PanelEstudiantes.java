package vista;

import modelo.Estudiante;
import modelo.iterator.IteradorEstudiantes;
import modelo.mediator.CentralAcademicaMediator;
import modelo.reportes.GeneradorReporteFacade;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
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
import java.awt.Insets;
import java.util.List;
import java.util.Locale;

/**
 * Interfaz grafica sobria para el CRUD de Estudiantes con:
 * - Solo los campos requeridos (ID, Apellidos, Nombres, Email, Nota P1, P2, P3, Promedio y Resultado).
 * - Evidencia visual directa de los patrones Iterator, Mediator y State.
 */
public class PanelEstudiantes extends JPanel {
    private final CentralAcademicaMediator mediador;
    private final GeneradorReporteFacade generadorReporte;

    private final JTextField txtId = new JTextField(11);
    private final JTextField txtApellidos = new JTextField(16);
    private final JTextField txtNombres = new JTextField(16);
    private final JTextField txtEmail = new JTextField(20);
    private final JTextField txtP1 = new JTextField(6);
    private final JTextField txtP2 = new JTextField(6);
    private final JTextField txtP3 = new JTextField(6);
    private final JTextField txtPromedio = new JTextField(6);
    private final JTextField txtResultado = new JTextField(12);
    private final JLabel lblDetalleEstado = new JLabel("Seleccione o registre un estudiante para ver su estado.");

    private final JComboBox<String> cmbRecorrido = new JComboBox<>(new String[] {
        "Todos",
        "Solo APROBADO",
        "Solo NO APROBADO",
        "Ranking por Promedio"
    });
    private final DefaultTableModel modeloTabla;
    private final JTable tablaEstudiantes;

    private final JTextArea areaBitacora = new JTextArea(6, 50);

    public PanelEstudiantes(CentralAcademicaMediator mediador) {
        this.mediador = mediador;
        this.generadorReporte = new GeneradorReporteFacade(mediador);
        this.modeloTabla = new DefaultTableModel(
            new Object[] { "ID", "Apellidos", "Nombres", "Email", "P1", "P2", "P3", "Promedio", "Resultado" },
            0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        this.tablaEstudiantes = new JTable(modeloTabla);
        this.tablaEstudiantes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        this.tablaEstudiantes.setRowHeight(22);

        construirInterfaz();
        configurarEventos();
        recargarTabla();
        if (modeloTabla.getRowCount() > 0) {
            tablaEstudiantes.setRowSelectionInterval(0, 0);
            cargarEstudiante(String.valueOf(modeloTabla.getValueAt(0, 0)));
        }
        actualizarBitacora();
    }

    private void construirInterfaz() {
        setLayout(new BorderLayout(8, 8));
        setBorder(new EmptyBorder(10, 10, 10, 10));
        setBackground(new Color(245, 246, 248));

        JLabel titulo = new JLabel("CRUD de Estudiantes y Notas Parciales | Patrones: Iterator, Mediator y State");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 13));
        titulo.setForeground(new Color(20, 55, 95));
        add(titulo, BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(8, 8));
        centro.setOpaque(false);
        centro.add(crearPanelFormulario(), BorderLayout.NORTH);
        centro.add(crearPanelTabla(), BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);

        add(crearPanelBitacora(), BorderLayout.SOUTH);
    }

    private JPanel crearPanelFormulario() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBackground(Color.WHITE);
        panel.setBorder(crearTituloBorde("Datos del Estudiante, Notas Parciales y Estado [State + Mediator]"));

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 5, 4, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        configurarSoloLectura(txtPromedio);
        configurarSoloLectura(txtResultado);
        for (JTextField f : new JTextField[] { txtId, txtApellidos, txtNombres, txtEmail, txtP1, txtP2, txtP3, txtPromedio, txtResultado }) {
            f.setMinimumSize(new Dimension(80, 24));
        }

        // Fila 0: ID y Email
        gbc.gridy = 0;
        gbc.weightx = 0.0; gbc.gridx = 0; grid.add(new JLabel("ID (L00XXXXXX):"), gbc);
        gbc.weightx = 1.0; gbc.gridx = 1; grid.add(txtId, gbc);
        gbc.weightx = 0.0; gbc.gridx = 2; grid.add(new JLabel("Email:"), gbc);
        gbc.weightx = 2.0; gbc.gridx = 3; gbc.gridwidth = 3; grid.add(txtEmail, gbc);
        gbc.gridwidth = 1;

        // Fila 1: Apellidos y Nombres
        gbc.gridy = 1;
        gbc.weightx = 0.0; gbc.gridx = 0; grid.add(new JLabel("Apellidos:"), gbc);
        gbc.weightx = 1.0; gbc.gridx = 1; grid.add(txtApellidos, gbc);
        gbc.weightx = 0.0; gbc.gridx = 2; grid.add(new JLabel("Nombres:"), gbc);
        gbc.weightx = 2.0; gbc.gridx = 3; gbc.gridwidth = 3; grid.add(txtNombres, gbc);
        gbc.gridwidth = 1;

        // Fila 2: Nota P1, P2, P3
        gbc.gridy = 2;
        gbc.weightx = 0.0; gbc.gridx = 0; grid.add(new JLabel("Nota P1 (0-20):"), gbc);
        gbc.weightx = 1.0; gbc.gridx = 1; grid.add(txtP1, gbc);
        gbc.weightx = 0.0; gbc.gridx = 2; grid.add(new JLabel("Nota P2 (0-20):"), gbc);
        gbc.weightx = 1.0; gbc.gridx = 3; grid.add(txtP2, gbc);
        gbc.weightx = 0.0; gbc.gridx = 4; grid.add(new JLabel("Nota P3 (0-20):"), gbc);
        gbc.weightx = 1.0; gbc.gridx = 5; grid.add(txtP3, gbc);

        // Fila 3: Promedio (calculado, no editable) y Resultado (State)
        gbc.gridy = 3;
        gbc.weightx = 0.0; gbc.gridx = 0; grid.add(new JLabel("Promedio (calc.):"), gbc);
        gbc.weightx = 1.0; gbc.gridx = 1; grid.add(txtPromedio, gbc);
        gbc.weightx = 0.0; gbc.gridx = 2; grid.add(new JLabel("Resultado (State):"), gbc);
        gbc.weightx = 1.0; gbc.gridx = 3; grid.add(txtResultado, gbc);
        gbc.weightx = 2.0; gbc.gridx = 4; gbc.gridwidth = 2; grid.add(lblDetalleEstado, gbc);
        gbc.gridwidth = 1;

        panel.add(grid, BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        botones.setOpaque(false);
        JButton btnRegistrar = new JButton("Registrar");
        JButton btnModificar = new JButton("Modificar");
        JButton btnEliminar = new JButton("Eliminar");
        JButton btnBuscar = new JButton("Buscar por ID");
        JButton btnLimpiar = new JButton("Limpiar");

        btnRegistrar.addActionListener(e -> accionRegistrar());
        btnModificar.addActionListener(e -> accionModificar());
        btnEliminar.addActionListener(e -> accionEliminar());
        btnBuscar.addActionListener(e -> accionBuscar());
        btnLimpiar.addActionListener(e -> limpiarCampos());

        botones.add(btnRegistrar);
        botones.add(btnModificar);
        botones.add(btnEliminar);
        botones.add(btnBuscar);
        botones.add(btnLimpiar);
        panel.add(botones, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearPanelTabla() {
        JPanel panel = new JPanel(new BorderLayout(4, 4));
        panel.setBackground(Color.WHITE);
        panel.setBorder(crearTituloBorde("Listado de Estudiantes [Patron Iterator]"));

        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        barra.setOpaque(false);
        barra.add(new JLabel("Recorrido (Iterator):"));
        barra.add(cmbRecorrido);
        JButton btnAplicar = new JButton("Aplicar");
        btnAplicar.addActionListener(e -> recargarTabla());
        barra.add(btnAplicar);

        JButton btnReporte = new JButton("Generar Reporte");
        btnReporte.addActionListener(e -> accionGenerarReporte());
        barra.add(btnReporte);

        panel.add(barra, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablaEstudiantes), BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelBitacora() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(crearTituloBorde("Bitacora de Eventos Coordinados [Patron Mediator]"));

        areaBitacora.setEditable(false);
        areaBitacora.setFont(new Font("Monospaced", Font.PLAIN, 11));
        areaBitacora.setBackground(new Color(248, 249, 251));
        panel.add(new JScrollPane(areaBitacora), BorderLayout.CENTER);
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
                cargarEstudiante(id);
            }
        });
    }

    private void cargarEstudiante(String id) {
        try {
            Estudiante est = mediador.buscarPorId(id);
            txtId.setText(est.getId());
            txtApellidos.setText(est.getApellidos());
            txtNombres.setText(est.getNombres());
            txtEmail.setText(est.getEmail());
            txtP1.setText(String.format(Locale.US, "%.2f", est.getNotaP1()));
            txtP2.setText(String.format(Locale.US, "%.2f", est.getNotaP2()));
            txtP3.setText(String.format(Locale.US, "%.2f", est.getNotaP3()));
            txtPromedio.setText(String.format(Locale.US, "%.2f", est.getPromedio()));
            txtResultado.setText(est.getResultado());
            txtResultado.setForeground(est.getEstado().esAprobado() ? new Color(20, 110, 50) : new Color(165, 35, 35));
            lblDetalleEstado.setText(est.getDetalleEstado());
        } catch (Exception ex) {
            mostrarError(ex);
        }
    }

    public void recargarTabla() {
        modeloTabla.setRowCount(0);
        String criterio = switch (cmbRecorrido.getSelectedIndex()) {
            case 1 -> "APROBADO";
            case 2 -> "NO APROBADO";
            case 3 -> "RANKING";
            default -> "TODOS";
        };
        IteradorEstudiantes it = mediador.crearIterador(criterio);
        while (it.tieneSiguiente()) {
            Estudiante est = it.siguiente();
            modeloTabla.addRow(new Object[] {
                est.getId(),
                est.getApellidos(),
                est.getNombres(),
                est.getEmail(),
                String.format(Locale.US, "%.2f", est.getNotaP1()),
                String.format(Locale.US, "%.2f", est.getNotaP2()),
                String.format(Locale.US, "%.2f", est.getNotaP3()),
                String.format(Locale.US, "%.2f", est.getPromedio()),
                est.getResultado()
            });
        }
    }

    private void actualizarBitacora() {
        List<String> eventos = mediador.obtenerBitacora();
        if (eventos.isEmpty()) {
            areaBitacora.setText("Sin eventos registrados en esta sesion.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (String linea : eventos) {
            sb.append(linea).append('\n');
        }
        areaBitacora.setText(sb.toString());
    }

    private double leerNota(JTextField campo, String nombreCampo) {
        String texto = campo.getText().trim().replace(',', '.');
        if (texto.isEmpty()) {
            throw new IllegalArgumentException("El campo " + nombreCampo + " es obligatorio.");
        }
        try {
            return Double.parseDouble(texto);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El campo " + nombreCampo + " debe ser un decimal valido entre 0 y 20.");
        }
    }

    private void accionRegistrar() {
        try {
            Estudiante est = mediador.registrarEstudiante(
                txtId.getText(),
                txtApellidos.getText(),
                txtNombres.getText(),
                txtEmail.getText(),
                leerNota(txtP1, "Nota P1"),
                leerNota(txtP2, "Nota P2"),
                leerNota(txtP3, "Nota P3")
            );
            recargarTabla();
            cargarEstudiante(est.getId());
            actualizarBitacora();
            JOptionPane.showMessageDialog(this, "Estudiante registrado correctamente.");
        } catch (Exception ex) {
            mostrarError(ex);
        }
    }

    private void accionModificar() {
        try {
            Estudiante est = mediador.modificarEstudiante(
                txtId.getText(),
                txtApellidos.getText(),
                txtNombres.getText(),
                txtEmail.getText(),
                leerNota(txtP1, "Nota P1"),
                leerNota(txtP2, "Nota P2"),
                leerNota(txtP3, "Nota P3")
            );
            recargarTabla();
            cargarEstudiante(est.getId());
            actualizarBitacora();
            JOptionPane.showMessageDialog(this, "Estudiante modificado correctamente.");
        } catch (Exception ex) {
            mostrarError(ex);
        }
    }

    private void accionEliminar() {
        try {
            mediador.eliminarEstudiante(txtId.getText());
            limpiarCampos();
            recargarTabla();
            actualizarBitacora();
            JOptionPane.showMessageDialog(this, "Estudiante eliminado.");
        } catch (Exception ex) {
            mostrarError(ex);
        }
    }

    private void accionBuscar() {
        try {
            cargarEstudiante(txtId.getText());
        } catch (Exception ex) {
            mostrarError(ex);
        }
    }

    private void accionGenerarReporte() {
        try {
            String criterio = switch (cmbRecorrido.getSelectedIndex()) {
                case 1 -> "APROBADO";
                case 2 -> "NO APROBADO";
                case 3 -> "RANKING";
                default -> "TODOS";
            };
            String texto = generadorReporte.generarReporte(criterio, true, true);
            java.nio.file.Path ruta = generadorReporte.exportarReporteTXT(criterio, true, true);

            JTextArea vistaReporte = new JTextArea(texto + "\nArchivo guardado en: " + ruta, 16, 76);
            vistaReporte.setEditable(false);
            vistaReporte.setFont(new Font("Monospaced", Font.PLAIN, 11));
            JOptionPane.showMessageDialog(
                this,
                new JScrollPane(vistaReporte),
                "Reporte de Estudiantes (" + criterio + ")",
                JOptionPane.INFORMATION_MESSAGE
            );
        } catch (Exception ex) {
            mostrarError(ex);
        }
    }

    private void limpiarCampos() {
        txtId.setText("");
        txtApellidos.setText("");
        txtNombres.setText("");
        txtEmail.setText("");
        txtP1.setText("");
        txtP2.setText("");
        txtP3.setText("");
        txtPromedio.setText("");
        txtResultado.setText("");
        lblDetalleEstado.setText("Seleccione o registre un estudiante para ver su estado.");
        tablaEstudiantes.clearSelection();
    }

    private void mostrarError(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Validacion / Error", JOptionPane.ERROR_MESSAGE);
    }
}

