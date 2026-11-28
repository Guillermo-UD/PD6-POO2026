package filey.modelo.datos;

import filey.modelo.excepciones.PagoInvalidoException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public final class Pago {
    private final BigDecimal importe;
    private final LocalDate fecha;

    public Pago(BigDecimal importe, LocalDate fecha) {
        if (importe == null) {
            throw new PagoInvalidoException("El importe es obligatorio.");
        }
        if (fecha == null) {
            throw new PagoInvalidoException("La fecha del pago es obligatoria.");
        }
        if (importe.signum() <= 0) {
            throw new PagoInvalidoException("El pago debe ser mayor que cero.");
        }
        // Se rechazan fracciones menores que un centavo; no se redondean pagos.
        if (importe.stripTrailingZeros().scale() > 2) {
            throw new PagoInvalidoException("El importe admite máximo 2 decimales.");
        }
        this.importe = importe.setScale(2, RoundingMode.UNNECESSARY);
        this.fecha = fecha;
    }

    public BigDecimal getImporte() { return importe; }
    public LocalDate getFecha() { return fecha; }
}
