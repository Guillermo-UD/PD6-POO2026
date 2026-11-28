package filey.vista;

import filey.controlador.ControladorFiley;
import filey.modelo.datos.Editorial;
import java.awt.BorderLayout;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public final class PanelEditoriales extends PanelBase {
    private final JTextField campoId = new JTextField(6);
    private final JTextField campoNombre = new JTextField(22);
    private final DefaultTableModel modelo = crearModelo("ID", "Nombre");
    private final JTable tabla = new JTable(modelo);

    public PanelEditoriales(ControladorFiley controlador) {
        super(controlador);
        JButton botonCrear = new JButton("Crear");
        JButton botonEditar = new JButton("Editar nombre");
        JButton botonEliminar = new JButton("Eliminar");
        JButton botonLimpiar = new JButton("Limpiar");

        add(fila(new JLabel("ID:"), campoId, new JLabel("Nombre:"), campoNombre,
                botonCrear, botonEditar, botonEliminar, botonLimpiar), BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        botonCrear.addActionListener(e -> {
            if (ejecutar(() -> controlador.crearEditorial(
                    Entradas.entero(campoId.getText(), "ID"), campoNombre.getText()))) {
                limpiar();
            }
        });
        botonEditar.addActionListener(e -> ejecutar(() -> controlador.editarEditorial(
                Entradas.entero(campoId.getText(), "ID"), campoNombre.getText())));
        botonEliminar.addActionListener(e -> {
            if (confirmar("¿Eliminar la editorial " + campoId.getText().strip() + "?")
                    && ejecutar(() -> controlador.eliminarEditorial(
                            Entradas.entero(campoId.getText(), "ID")))) {
                limpiar();
            }
        });
        botonLimpiar.addActionListener(e -> limpiar());

        tabla.getSelectionModel().addListSelectionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (!e.getValueIsAdjusting() && fila >= 0) {
                campoId.setText(String.valueOf(modelo.getValueAt(fila, 0)));
                campoNombre.setText(String.valueOf(modelo.getValueAt(fila, 1)));
            }
        });
        refrescar();
    }

    private boolean confirmar(String pregunta) {
        return JOptionPane.showConfirmDialog(this, pregunta, "Confirmar",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    private void limpiar() {
        campoId.setText("");
        campoNombre.setText("");
        tabla.clearSelection();
    }

    @Override
    public void refrescar() {
        modelo.setRowCount(0);
        for (Editorial e : controlador.consultarEditoriales()) {
            modelo.addRow(new Object[] {e.getId(), e.getNombre()});
        }
    }
}
