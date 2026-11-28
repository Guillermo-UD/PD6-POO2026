package filey.modelo.excepciones;

/** Un dato capturado no cumple las reglas (vacío, negativo, fuera de rango). */
public class DatosInvalidosException extends FileyException {
    public DatosInvalidosException(String mensaje) { super(mensaje); }
}
