package filey.modelo.persistencia;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class ConexionBD {
    private static final String URL =
            "jdbc:mysql://localhost:3306/filey?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Merida";
    private static final String ARCHIVO = "db.properties";

    private ConexionBD() { }

    
    public static Connection obtener() throws SQLException {
        return conectar("FILEY_DB_USER", "FILEY_DB_PASS");
    }

  
    public static Connection obtenerEscritura() throws SQLException {
        return conectar("FILEY_DB_USER_W", "FILEY_DB_PASS_W");
    }

    private static Connection conectar(String varUsuario, String varClave) throws SQLException {
        String usuario = leer(varUsuario);
        String clave = leer(varClave);
        if (usuario == null || clave == null) {
            throw new IllegalStateException("Faltan " + varUsuario + " y " + varClave
                    + ". Se buscó en las variables de entorno, en src/main/resources/db.properties y en: "
                    + new File(ARCHIVO).getAbsolutePath());
        }
        try {
            return DriverManager.getConnection(URL, usuario, clave);
        } catch (SQLException e) {
           
            throw new SQLException(e.getMessage() + " [usuario: " + usuario
                    + ", credenciales tomadas de: " + origen(varClave) + "]",
                    e.getSQLState(), e.getErrorCode(), e);
        }
    }

    private static String origen(String nombre) {
        String valor = System.getenv(nombre);
        return (valor != null && !valor.isBlank()) ? "variable de entorno " + nombre : ARCHIVO;
    }

 
    private static String leer(String nombre) {
        String valor = System.getenv(nombre);
        if (valor != null && !valor.isBlank()) {
            return valor;
        }
        String valor2 = cargarPropiedades().getProperty(nombre);
        return valor2 == null ? null : valor2.strip(); 
    }

    private static Properties cargarPropiedades() {
        Properties props = new Properties();
        try (InputStream in = ConexionBD.class.getResourceAsStream("/" + ARCHIVO)) {
            if (in != null) {
                props.load(in);
                return props;
            }
        } catch (IOException e) {
           
        }
        try (FileInputStream in = new FileInputStream(ARCHIVO)) {
            props.load(in);
        } catch (IOException e) {
            
        }
        return props;
    }

  
    public static String diagnostico() {
        StringBuilder t = new StringBuilder();
        t.append("Carpeta de trabajo: ").append(System.getProperty("user.dir")).append('\n');
        java.net.URL recurso = ConexionBD.class.getResource("/" + ARCHIVO);
        t.append("db.properties en el classpath: ").append(recurso == null ? "NO ENCONTRADO" : recurso).append('\n');
        t.append("db.properties en la carpeta de trabajo: ")
                .append(new File(ARCHIVO).exists() ? "SÍ existe" : "no existe").append('\n');
        t.append("URL: ").append(URL).append('\n');
        for (String nombre : new String[] {"FILEY_DB_USER", "FILEY_DB_USER_W"}) {
            t.append(nombre).append(" = ").append(leer(nombre)).append("   (").append(origen(nombre)).append(")\n");
        }
        for (String nombre : new String[] {"FILEY_DB_PASS", "FILEY_DB_PASS_W"}) {
            String clave = leer(nombre);
            t.append(nombre).append(": ");
            if (clave == null || clave.isEmpty()) {
                t.append("VACÍA O NO ENCONTRADA");
            } else {
                t.append(clave.length()).append(" caracteres, empieza con '").append(clave.charAt(0))
                        .append("' y termina con '").append(clave.charAt(clave.length() - 1)).append("'");
                if (clave.chars().anyMatch(c -> c > 127 || c == '\\' || c == ' ')) {
                    t.append("  <-- ATENCIÓN: tiene espacios, acentos o diagonal invertida");
                }
            }
            t.append("   (").append(origen(nombre)).append(")\n");
        }
        return t.toString();
    }
}
