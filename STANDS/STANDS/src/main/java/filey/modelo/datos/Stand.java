package filey.modelo.datos;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

import filey.modelo.excepciones.DatosInvalidosException;
import filey.modelo.excepciones.OperacionNoPermitidaException;

public final class Stand {
    private final int id;
    private BigDecimal ancho;
    private BigDecimal largo;
    private BigDecimal precioPorMetroCuadrado;
    private EstadoStand estado = EstadoStand.DISPONIBLE;
    private Reserva reservaActual;

    public Stand(int id, BigDecimal ancho, BigDecimal largo, BigDecimal precioPorMetroCuadrado) {
        if (id <= 0) {
            throw new DatosInvalidosException("El ID del stand debe ser positivo.");
        }
        asignarMedidas(ancho, largo, precioPorMetroCuadrado);
        this.id = id;
    }

    public int getId() { return id; }
    public BigDecimal getAncho() { return ancho; }
    public BigDecimal getLargo() { return largo; }
    public BigDecimal getPrecioPorMetroCuadrado() { return precioPorMetroCuadrado; }
    public EstadoStand getEstado() { return estado; }
    public BigDecimal getSuperficie() { return ancho.multiply(largo); }
    public BigDecimal getPrecioTotal() {
        return getSuperficie().multiply(precioPorMetroCuadrado).setScale(2, RoundingMode.HALF_UP);
    }

   
    public void editarMedidas(BigDecimal nuevoAncho, BigDecimal nuevoLargo, BigDecimal nuevoPrecio) {
        if (estado == EstadoStand.RESERVADO || estado == EstadoStand.OCUPADO) {
            throw new OperacionNoPermitidaException(
                    "El stand " + id + " tiene una reserva activa; no se pueden cambiar sus medidas ni su precio.");
        }
        asignarMedidas(nuevoAncho, nuevoLargo, nuevoPrecio);
    }

    private void asignarMedidas(BigDecimal nuevoAncho, BigDecimal nuevoLargo, BigDecimal nuevoPrecio) {
        if (nuevoAncho == null || nuevoLargo == null || nuevoPrecio == null) {
            throw new DatosInvalidosException("El ancho, el largo y el precio son obligatorios.");
        }
        if (nuevoAncho.signum() <= 0 || nuevoLargo.signum() <= 0 || nuevoPrecio.signum() <= 0) {
            throw new DatosInvalidosException("El ancho, el largo y el precio deben ser positivos.");
        }
        if (decimales(nuevoAncho) > 2 || decimales(nuevoLargo) > 2 || decimales(nuevoPrecio) > 2) {
            throw new DatosInvalidosException("El ancho, el largo y el precio admiten máximo 2 decimales.");
        }
        BigDecimal a = nuevoAncho.setScale(2, RoundingMode.UNNECESSARY);
        BigDecimal l = nuevoLargo.setScale(2, RoundingMode.UNNECESSARY);
        BigDecimal p = nuevoPrecio.setScale(2, RoundingMode.UNNECESSARY);
        if (a.multiply(l).multiply(p).setScale(2, RoundingMode.HALF_UP).signum() <= 0) {
            throw new DatosInvalidosException("El precio total debe ser al menos un centavo.");
        }
        this.ancho = a;
        this.largo = l;
        this.precioPorMetroCuadrado = p;
    }

    private static int decimales(BigDecimal numero) {
        return Math.max(0, numero.stripTrailingZeros().scale());
    }

    public void bloquear() {
        exigirEstado(EstadoStand.DISPONIBLE);
        estado = EstadoStand.BLOQUEADO;
    }

    public void desbloquear() {
        exigirEstado(EstadoStand.BLOQUEADO);
        estado = EstadoStand.DISPONIBLE;
    }

  
    public Reserva reservar(int idReserva, Editorial editorial, LocalDate fecha,
                            LocalDate vencimiento, LocalDate limiteLiquidacion) {
        exigirEstado(EstadoStand.DISPONIBLE);
        Reserva nueva = new Reserva(idReserva, editorial, this, fecha, vencimiento, limiteLiquidacion);
        reservaActual = nueva;
        estado = EstadoStand.RESERVADO;
        return nueva;
    }

   
    void confirmarOcupacion(Reserva reserva) {
        exigirReservaActual(reserva);
        exigirEstado(EstadoStand.RESERVADO);
        if (!reserva.alcanzaMinimo()) {
            throw new OperacionNoPermitidaException("No se ha cubierto el 15%.");
        }
        estado = EstadoStand.OCUPADO;
    }

    
    void revertirOcupacion(Reserva reserva) {
        exigirReservaActual(reserva);
        exigirEstado(EstadoStand.OCUPADO);
        estado = EstadoStand.RESERVADO;
    }

    void liberar(Reserva reserva) {
        exigirReservaActual(reserva);
        exigirEstado(EstadoStand.RESERVADO);
        if (!reserva.isVencida()) {
            throw new OperacionNoPermitidaException("La reserva no ha vencido.");
        }
        reservaActual = null;
        estado = EstadoStand.DISPONIBLE;
    }


    void cancelarReserva(Reserva reserva) {
        exigirReservaActual(reserva);
        exigirEstado(EstadoStand.RESERVADO);
        reservaActual = null;
        estado = EstadoStand.DISPONIBLE;
    }

    private void exigirEstado(EstadoStand esperado) {
        if (estado != esperado) {
            throw new OperacionNoPermitidaException("El stand " + id + " está " + estado
                    + " y esta operación requiere que esté " + esperado + ".");
        }
    }

    private void exigirReservaActual(Reserva reserva) {
        if (reservaActual != reserva) {
            throw new OperacionNoPermitidaException("La reserva no corresponde a la asignación actual del stand.");
        }
    }
}
