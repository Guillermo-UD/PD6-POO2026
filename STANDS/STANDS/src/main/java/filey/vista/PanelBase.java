package filey.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.util.function.Supplier;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;

import filey.controlador.ControladorFiley;
import filey.modelo.excepciones.FileyException;


public abstract class PanelBase extends JPanel {
    protected final ControladorFiley controlador;
    private final JLabel estado = new JLabel(" ");

    protected PanelBase(ControladorFiley controlador) {
        this.controlador = controlador;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(estado, BorderLayout.SOUTH);
    }

 
    public abstract void refrescar();

    protected static DefaultTableModel crearModelo(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) { return false; }
        };
    }

    protected static JPanel fila(Component... componentes) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        for (Component c : componentes) {
            panel.add(c);
        }
        return panel;
    }

  
    protected boolean ejecutar(Supplier<String> accion) {
        String mensaje;
        try {
            mensaje = accion.get();
        } catch (FileyException e) { 
            mensaje = "No se pudo continuar: " + e.getMessage();
        }
        mostrar(mensaje);
        refrescar();
        return !esError(mensaje);
    }

    protected void mostrar(String mensaje) {
        estado.setForeground(esError(mensaje) ? Color.RED : new Color(0, 120, 0));
        estado.setText(mensaje);
    }

    protected static boolean esError(String mensaje) {
        return mensaje.startsWith("No se pudo");
    }
}
