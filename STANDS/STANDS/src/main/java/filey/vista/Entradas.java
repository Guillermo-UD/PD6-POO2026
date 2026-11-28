package filey.vista;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import filey.modelo.excepciones.DatosInvalidosException;


public final class Entradas {
    private Entradas() { }

    public static int entero(String texto, String campo) {
        try {
            return Integer.parseInt(texto.strip());
        } catch (NumberFormatException e) {
            throw new DatosInvalidosException("El campo " + campo + " debe ser un número entero.");
        }
    }

    public static BigDecimal decimal(String texto, String campo) {
        try {
            return new BigDecimal(texto.strip().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new DatosInvalidosException("El campo " + campo + " debe ser un número (por ejemplo 150.50).");
        }
    }

    public static LocalDate fecha(String texto, String campo) {
        try {
            return LocalDate.parse(texto.strip());
        } catch (DateTimeParseException e) {
            throw new DatosInvalidosException(
                    "El campo " + campo + " debe tener el formato AAAA-MM-DD (por ejemplo 2026-12-15).");
        }
    }
}
