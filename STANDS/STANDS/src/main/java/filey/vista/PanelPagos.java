package filey.vista;

import java.awt.BorderLayout;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import filey.controlador.ControladorFiley;
import filey.modelo.datos.Pago;
import filey.modelo.datos.Reserva;
import filey.modelo.excepciones.FileyException;
import filey.modelo.negocio.SistemaFiley.PagoRegistrado;


public final class PanelPagos extends PanelBase {
    private final JTextField campoReserva = new JTextField(5);
    private final JTextField campoEditorial = new JTextField(5);
    private final JTextField campoImporte = new JTextField(10);
    private final JTextField campoFecha = new JTextField(LocalDate.now().toString(), 10);
    private final JTextField campoMes = new JTextField(YearMonth.now().toString(), 7);
    private final JLabel resumen = new JLabel("Escribe el ID de una reserva y pulsa «Ver pagos».");
    private final DefaultTableModel modelo = crearModelo("#", "Reserva", "Editorial", "Fecha", "Importe");
    private final JTable tabla = new JTable(modelo);

    public PanelPagos(ControladorFiley controlador) {
        super(controlador);
        JButton botonVer = new JButton("Ver pagos");
        JButton botonVerEditorial = new JButton("Ver por editorial/reserva");
        JButton botonVerMes = new JButton("Ver mes");
        JButton botonRegistrar = new JButton("Registrar pago");
        JButton botonCorregir = new JButton("Corregir último importe");
        JButton botonAnular = new JButton("Anular último pago");

        JPanel arriba = new JPanel();
        arriba.setLayout(new BoxLayout(arriba, BoxLayout.Y_AXIS));
        arriba.add(fila(new JLabel("ID reserva:"), campoReserva, new JLabel("Importe:"), campoImporte,
                new JLabel("Fecha (AAAA-MM-DD):"), campoFecha));
        arriba.add(fila(new JLabel("ID editorial:"), campoEditorial,
                new JLabel("Mes (AAAA-MM):"), campoMes, botonVerEditorial, botonVerMes));
        arriba.add(fila(botonVer, botonRegistrar, botonCorregir, botonAnular));
        arriba.add(fila(resumen));
        add(arriba, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        botonVer.addActionListener(e -> refrescar());
        botonVerEditorial.addActionListener(e -> verPorEditorialYReserva());
        botonVerMes.addActionListener(e -> verPorMes());
        botonRegistrar.addActionListener(e -> ejecutar(() -> controlador.registrarPago(
                Entradas.entero(campoReserva.getText(), "ID reserva"),
                Entradas.decimal(campoImporte.getText(), "Importe"),
                Entradas.fecha(campoFecha.getText(), "Fecha"))));
        botonCorregir.addActionListener(e -> ejecutar(() -> controlador.corregirUltimoPago(
                Entradas.entero(campoReserva.getText(), "ID reserva"),
                Entradas.decimal(campoImporte.getText(), "Importe"))));
        botonAnular.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this,
                    "¿Anular el último pago de la reserva " + campoReserva.getText().strip() + "?",
                    "Confirmar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                ejecutar(() -> controlador.anularUltimoPago(Entradas.entero(campoReserva.getText(), "ID reserva")));
            }
        });
        refrescar();
    }

    @Override
    public void refrescar() {
        modelo.setRowCount(0);
        try {
            int id = Entradas.entero(campoReserva.getText(), "ID reserva");
            List<Pago> pagos = controlador.consultarPagos(id);
            Reserva reserva = controlador.consultarReservas().stream()
                    .filter(r -> r.getId() == id).findFirst().orElseThrow();
            agregarPagos(id, reserva.getEditorial().getNombre(), pagos);
            resumen.setText(controlador.buscarReserva(id));
        } catch (FileyException e) {
            resumen.setText(campoReserva.getText().isBlank()
                    ? "Escribe el ID de una reserva y pulsa «Ver pagos»." : e.getMessage());
        }
    }

    private void verPorEditorialYReserva() {
        modelo.setRowCount(0);
        try {
            int idEditorial = Entradas.entero(campoEditorial.getText(), "ID editorial");
            int idReserva = Entradas.entero(campoReserva.getText(), "ID reserva");
            List<Pago> pagos = controlador.consultarPagos(idEditorial, idReserva);
            String editorial = controlador.consultarEditoriales().stream()
                    .filter(e -> e.getId() == idEditorial).findFirst().orElseThrow().getNombre();
            agregarPagos(idReserva, editorial, pagos);
            resumen.setText(pagos.isEmpty()
                    ? "La reserva " + idReserva + " de " + editorial + " no tiene pagos."
                    : pagos.size() + " pago(s) de la reserva " + idReserva + " de " + editorial + ".");
        } catch (FileyException | IllegalArgumentException e) {
            resumen.setText(e.getMessage());
        }
    }

    private void verPorMes() {
        modelo.setRowCount(0);
        try {
            YearMonth mes = YearMonth.parse(campoMes.getText().strip());
            List<PagoRegistrado> pagos = controlador.consultarPagos(mes);
            int numero = 1;
            for (PagoRegistrado registro : pagos) {
                modelo.addRow(new Object[] {numero++, registro.reserva().getId(),
                        registro.reserva().getEditorial().getNombre(), registro.pago().getFecha(),
                        registro.pago().getImporte()});
            }
            resumen.setText(pagos.isEmpty() ? "No hay pagos registrados en " + mes + "."
                    : pagos.size() + " pago(s) registrado(s) en " + mes + ".");
        } catch (DateTimeParseException e) {
            resumen.setText("El mes debe tener el formato AAAA-MM.");
        }
    }

    private void agregarPagos(int idReserva, String editorial, List<Pago> pagos) {
        int numero = 1;
        for (Pago pago : pagos) {
            modelo.addRow(new Object[] {numero++, idReserva, editorial, pago.getFecha(), pago.getImporte()});
        }
    }
}
