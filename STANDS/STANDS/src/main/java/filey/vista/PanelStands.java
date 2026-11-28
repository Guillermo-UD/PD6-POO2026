package filey.vista;

import java.awt.BorderLayout;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import filey.controlador.ControladorFiley;
import filey.modelo.datos.Reserva;
import filey.modelo.datos.Stand;

public final class PanelStands extends PanelBase {
    private final JTextField campoId = new JTextField(5);
    private final JTextField campoAncho = new JTextField(6);
    private final JTextField campoLargo = new JTextField(6);
    private final JTextField campoPrecio = new JTextField(8);
    private final DefaultTableModel modelo = crearModelo(
            "ID", "Ancho (m)", "Largo (m)", "m²", "Precio/m²", "Total", "Estado", "Editorial");
    private final JTable tabla = new JTable(modelo);

    public PanelStands(ControladorFiley controlador) {
        super(controlador);
        JButton botonCrear = new JButton("Crear");
        JButton botonEditar = new JButton("Editar medidas");
        JButton botonEliminar = new JButton("Eliminar");
        JButton botonBloquear = new JButton("Bloquear");
        JButton botonDesbloquear = new JButton("Desbloquear");
        JButton botonLimpiar = new JButton("Limpiar");

        javax.swing.JPanel arriba = new javax.swing.JPanel();
        arriba.setLayout(new javax.swing.BoxLayout(arriba, javax.swing.BoxLayout.Y_AXIS));
        arriba.add(fila(new JLabel("ID:"), campoId, new JLabel("Ancho:"), campoAncho,
                new JLabel("Largo:"), campoLargo, new JLabel("Precio por m²:"), campoPrecio));
        arriba.add(fila(botonCrear, botonEditar, botonEliminar, botonBloquear, botonDesbloquear, botonLimpiar));
        add(arriba, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        botonCrear.addActionListener(e -> {
            if (ejecutar(() -> controlador.crearStand(Entradas.entero(campoId.getText(), "ID"),
                    Entradas.decimal(campoAncho.getText(), "Ancho"),
                    Entradas.decimal(campoLargo.getText(), "Largo"),
                    Entradas.decimal(campoPrecio.getText(), "Precio por m²")))) {
                limpiar();
            }
        });
        botonEditar.addActionListener(e -> ejecutar(() -> controlador.editarStand(
                Entradas.entero(campoId.getText(), "ID"),
                Entradas.decimal(campoAncho.getText(), "Ancho"),
                Entradas.decimal(campoLargo.getText(), "Largo"),
                Entradas.decimal(campoPrecio.getText(), "Precio por m²"))));
        botonEliminar.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "¿Eliminar el stand " + campoId.getText().strip() + "?",
                    "Confirmar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION
                    && ejecutar(() -> controlador.eliminarStand(Entradas.entero(campoId.getText(), "ID")))) {
                limpiar();
            }
        });
        botonBloquear.addActionListener(e -> ejecutar(
                () -> controlador.bloquearStand(Entradas.entero(campoId.getText(), "ID"))));
        botonDesbloquear.addActionListener(e -> ejecutar(
                () -> controlador.desbloquearStand(Entradas.entero(campoId.getText(), "ID"))));
        botonLimpiar.addActionListener(e -> limpiar());

        tabla.getSelectionModel().addListSelectionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (!e.getValueIsAdjusting() && fila >= 0) {
                campoId.setText(String.valueOf(modelo.getValueAt(fila, 0)));
                campoAncho.setText(String.valueOf(modelo.getValueAt(fila, 1)));
                campoLargo.setText(String.valueOf(modelo.getValueAt(fila, 2)));
                campoPrecio.setText(String.valueOf(modelo.getValueAt(fila, 4)));
            }
        });
        refrescar();
    }

    private void limpiar() {
        campoId.setText("");
        campoAncho.setText("");
        campoLargo.setText("");
        campoPrecio.setText("");
        tabla.clearSelection();
    }

    @Override
    public void refrescar() {
      
        Map<Integer, String> editorialPorStand = new HashMap<>();
        for (Reserva r : controlador.consultarReservas()) {
            if (!r.isVencida()) {
                editorialPorStand.put(r.getStand().getId(), r.getEditorial().getNombre());
            }
        }
        modelo.setRowCount(0);
        for (Stand s : controlador.consultarStands()) {
            modelo.addRow(new Object[] {s.getId(), s.getAncho(), s.getLargo(),
                    s.getSuperficie().setScale(2, RoundingMode.HALF_UP), s.getPrecioPorMetroCuadrado(),
                    s.getPrecioTotal(), s.getEstado(), editorialPorStand.getOrDefault(s.getId(), "-")});
        }
    }
}
