package filey.modelo.excepciones;

/** La operación es válida, pero el estado actual del sistema no la permite. */
public class OperacionNoPermitidaException extends FileyException {
    public OperacionNoPermitidaException(String mensaje) { super(mensaje); }
}
