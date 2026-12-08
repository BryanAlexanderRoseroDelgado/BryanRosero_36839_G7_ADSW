package vista;

import compuesto.ComponenteAcademico;
import compuesto.Estudiante;
import servicio.EstudianteServicio;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class PantallaPrincipal extends JFrame {
    private final EstudianteServicio servicio;
    private Map<String, ComponenteAcademico> nodosComposite;

    private JTextField txtCodigo;
    private JTextField txtNombres;
    private JTextField txtApellidos;
    private JTextField txtCorreo;
    private JTextField txtParcial1;
    private JTextField txtParcial2;
    private JTextField txtParcial3;
    private JTextField txtPromedio;
    private JTextField txtEstado;

    private JComboBox<String> cmbNodoComposite;
    private JLabel lblResumenComposite;

    private JTable tablaEstudiantes;
    private DefaultTableModel modeloTabla;

    public PantallaPrincipal(EstudianteServicio servicio) {
        this.servicio = servicio;
        configurarVentana();
        inicializarComponentes();
        refrescarVistaComposite();
    }

    private void configurarVentana() {
        setTitle("CRUD de Estudiantes - Patrón Estructural COMPOSITE");
        setSize(940, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
    }

    private void inicializarComponentes() {
        JPanel panelFormulario = new JPanel(new GridLayout(5, 4, 10, 8));
        panelFormulario.setBorder(BorderFactory.createTitledBorder("Datos y Calificaciones del Estudiante (Nota mínima: 14.00)"));

        txtCodigo = new JTextField();
        txtCodigo.setToolTipText("Obligatorio y único: formato L00XXXXXX (ej. L00412021)");
        txtNombres = new JTextField();
        txtApellidos = new JTextField();
        txtCorreo = new JTextField();
        txtParcial1 = new JTextField();
        txtParcial2 = new JTextField();
        txtParcial3 = new JTextField();
        txtPromedio = crearCampoSoloLectura("Calculado automáticamente");
        txtEstado = crearCampoSoloLectura("APROBADO / REPROBADO");

        panelFormulario.add(new JLabel("Código:"));
        panelFormulario.add(txtCodigo);
        panelFormulario.add(new JLabel("Parcial 1 (0 - 20):"));
        panelFormulario.add(txtParcial1);

        panelFormulario.add(new JLabel("Nombres:"));
        panelFormulario.add(txtNombres);
        panelFormulario.add(new JLabel("Parcial 2 (0 - 20):"));
        panelFormulario.add(txtParcial2);

        panelFormulario.add(new JLabel("Apellidos:"));
        panelFormulario.add(txtApellidos);
        panelFormulario.add(new JLabel("Parcial 3 (0 - 20):"));
        panelFormulario.add(txtParcial3);

        panelFormulario.add(new JLabel("Correo Electrónico:"));
        panelFormulario.add(txtCorreo);
        panelFormulario.add(new JLabel("Promedio Final:"));
        panelFormulario.add(txtPromedio);

        panelFormulario.add(new JLabel(""));
        panelFormulario.add(new JLabel(""));
        panelFormulario.add(new JLabel("Estado Académico:"));
        panelFormulario.add(txtEstado);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 8));
        JButton btnRegistrar = new JButton("Registrar");
        JButton btnActualizar = new JButton("Actualizar");
        JButton btnEliminar = new JButton("Eliminar");
        JButton btnLimpiar = new JButton("Limpiar");

        panelBotones.add(btnRegistrar);
        panelBotones.add(btnActualizar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnLimpiar);

        JPanel panelNorte = new JPanel(new BorderLayout());
        panelNorte.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        panelNorte.add(panelFormulario, BorderLayout.CENTER);
        panelNorte.add(panelBotones, BorderLayout.SOUTH);

        add(panelNorte, BorderLayout.NORTH);

        String[] columnas = {"Código", "Nombres", "Apellidos", "Correo", "Parcial 1", "Parcial 2", "Parcial 3", "Promedio", "Estado"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaEstudiantes = new JTable(modeloTabla);
        tablaEstudiantes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(tablaEstudiantes);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Jerarquía Académica (datos/estudiantes.txt)"));
        add(scrollPane, BorderLayout.CENTER);

        // Panel inferior: Evaluación uniforme sobre ComponenteAcademico (Grupo o Hoja)
        JPanel panelComposite = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 8));
        panelComposite.setBorder(BorderFactory.createTitledBorder("Consulta Uniforme Patrón Composite (Grupo / Hoja Individual)"));

        cmbNodoComposite = new JComboBox<>(new String[]{
                "Curso General (Todos)",
                "Grupo Aprobados (>= 14.00)",
                "Grupo Reprobados (< 14.00)"
        });
        lblResumenComposite = new JLabel("Total: 0 | Promedio del Componente: 0.00");
        lblResumenComposite.setFont(new Font("SansSerif", Font.BOLD, 12));

        panelComposite.add(new JLabel("Ver Nodo Composite:"));
        panelComposite.add(cmbNodoComposite);
        panelComposite.add(lblResumenComposite);

        add(panelComposite, BorderLayout.SOUTH);

        btnRegistrar.addActionListener(e -> accionRegistrar());
        btnActualizar.addActionListener(e -> accionActualizar());
        btnEliminar.addActionListener(e -> accionEliminar());
        btnLimpiar.addActionListener(e -> limpiarCampos());
        cmbNodoComposite.addActionListener(e -> actualizarTablaSegunNodo());

        tablaEstudiantes.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tablaEstudiantes.getSelectedRow() != -1) {
                int fila = tablaEstudiantes.getSelectedRow();
                String codigo = modeloTabla.getValueAt(fila, 0).toString();
                txtCodigo.setText(codigo);
                txtCodigo.setEditable(false);
                txtCodigo.setBackground(new Color(235, 235, 235));
                txtNombres.setText(modeloTabla.getValueAt(fila, 1).toString());
                txtApellidos.setText(modeloTabla.getValueAt(fila, 2).toString());
                txtCorreo.setText(modeloTabla.getValueAt(fila, 3).toString());
                txtParcial1.setText(modeloTabla.getValueAt(fila, 4).toString());
                txtParcial2.setText(modeloTabla.getValueAt(fila, 5).toString());
                txtParcial3.setText(modeloTabla.getValueAt(fila, 6).toString());
                txtPromedio.setText(modeloTabla.getValueAt(fila, 7).toString());
                txtEstado.setText(modeloTabla.getValueAt(fila, 8).toString());

                // Demostración uniforme: consulta sobre una Hoja (Estudiante) con la misma interfaz
                for (Estudiante est : servicio.leerTodos()) {
                    if (est.getCodigo().equals(codigo)) {
                        mostrarMetricasComponente(est);
                        break;
                    }
                }
            }
        });
    }

    private JTextField crearCampoSoloLectura(String tooltip) {
        JTextField campo = new JTextField();
        campo.setEditable(false);
        campo.setBackground(new Color(235, 235, 235));
        campo.setToolTipText(tooltip);
        return campo;
    }

    private void mostrarMetricasComponente(ComponenteAcademico componente) {
        lblResumenComposite.setText(String.format(Locale.US,
                "Componente: [%s] | Estudiantes: %d | Promedio Consolidado: %.2f",
                componente.getNombreComponente(),
                componente.contarEstudiantes(),
                componente.obtenerPromedio()));
    }

    private void accionRegistrar() {
        try {
            servicio.registrar(
                    txtCodigo.getText(),
                    txtNombres.getText(),
                    txtApellidos.getText(),
                    txtCorreo.getText(),
                    txtParcial1.getText(),
                    txtParcial2.getText(),
                    txtParcial3.getText()
            );
            JOptionPane.showMessageDialog(this, "Estudiante registrado correctamente.");
            limpiarCampos();
            refrescarVistaComposite();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error de Validación", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void accionActualizar() {
        try {
            servicio.actualizar(
                    txtCodigo.getText(),
                    txtNombres.getText(),
                    txtApellidos.getText(),
                    txtCorreo.getText(),
                    txtParcial1.getText(),
                    txtParcial2.getText(),
                    txtParcial3.getText()
            );
            JOptionPane.showMessageDialog(this, "Estudiante actualizado correctamente.");
            limpiarCampos();
            refrescarVistaComposite();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error de Validación", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void accionEliminar() {
        String codigo = txtCodigo.getText().trim();
        if (codigo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Seleccione un estudiante de la tabla.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "¿Eliminar al estudiante " + codigo + "?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                servicio.eliminar(codigo);
                JOptionPane.showMessageDialog(this, "Estudiante eliminado.");
                limpiarCampos();
                refrescarVistaComposite();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void refrescarVistaComposite() {
        nodosComposite = servicio.construirJerarquiaAcademica();
        actualizarTablaSegunNodo();
    }

    private void actualizarTablaSegunNodo() {
        if (nodosComposite == null) return;
        String seleccion = (String) cmbNodoComposite.getSelectedItem();
        ComponenteAcademico nodo = nodosComposite.get(seleccion);
        if (nodo == null) return;

        modeloTabla.setRowCount(0);
        List<Estudiante> lista = nodo.obtenerEstudiantes();
        for (Estudiante est : lista) {
            modeloTabla.addRow(new Object[]{
                    est.getCodigo(),
                    est.getNombres(),
                    est.getApellidos(),
                    est.getCorreo(),
                    String.format(Locale.US, "%.2f", est.getParcial1()),
                    String.format(Locale.US, "%.2f", est.getParcial2()),
                    String.format(Locale.US, "%.2f", est.getParcial3()),
                    String.format(Locale.US, "%.2f", est.getPromedio()),
                    est.getEstado()
            });
        }
        mostrarMetricasComponente(nodo);
    }

    private void limpiarCampos() {
        txtCodigo.setText("");
        txtCodigo.setEditable(true);
        txtCodigo.setBackground(Color.WHITE);
        txtNombres.setText("");
        txtApellidos.setText("");
        txtCorreo.setText("");
        txtParcial1.setText("");
        txtParcial2.setText("");
        txtParcial3.setText("");
        txtPromedio.setText("");
        txtEstado.setText("");
        tablaEstudiantes.clearSelection();
        if (nodosComposite != null) {
            String seleccion = (String) cmbNodoComposite.getSelectedItem();
            ComponenteAcademico nodo = nodosComposite.get(seleccion);
            if (nodo != null) mostrarMetricasComponente(nodo);
        }
    }
}