package filey.modelo.persistencia;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** Ejecútalo cuando la conexión falle: muestra qué credenciales se usan y si MySQL las acepta. */
public final class DiagnosticoBD {
    private DiagnosticoBD() { }

    public static void main(String[] args) {
        System.out.println("===== DIAGNÓSTICO DE LA BASE DE DATOS =====");
        System.out.println(ConexionBD.diagnostico());
        probar("Observador (lectura)", false);
        probar("Gestor (escritura)", true);
    }

    private static void probar(String nombre, boolean escritura) {
        System.out.println("--- Probando " + nombre);
        try (Connection con = escritura ? ConexionBD.obtenerEscritura() : ConexionBD.obtener();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT CURRENT_USER(), @@hostname, @@port, @@version")) {
            rs.next();
            System.out.println("CONECTÓ. Usuario: " + rs.getString(1) + " | equipo: " + rs.getString(2)
                    + " | puerto: " + rs.getInt(3) + " | versión: " + rs.getString(4));
        } catch (SQLException | RuntimeException e) {
            System.out.println("FALLÓ: " + e.getMessage());
        }
    }
}
