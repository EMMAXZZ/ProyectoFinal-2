package modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Representa un movimiento bancario (tabla movimientos).
 * Las cuentas de origen y destino pueden ser null segun el tipo.
 */
public class Movimiento {

    private int idMovimiento;
    private LocalDateTime fecha;
    private String tipo;
    private String cuentaOrigen;
    private String cuentaDestino;
    private BigDecimal monto;
    private String estado;
    private String detalle;

    public Movimiento(int idMovimiento, LocalDateTime fecha, String tipo, String cuentaOrigen,
            String cuentaDestino, BigDecimal monto, String estado, String detalle) {
        this.idMovimiento = idMovimiento;
        this.fecha = fecha;
        this.tipo = tipo;
        this.cuentaOrigen = cuentaOrigen;
        this.cuentaDestino = cuentaDestino;
        this.monto = monto;
        this.estado = estado;
        this.detalle = detalle;
    }

    public int getIdMovimiento() {
        return idMovimiento;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public String getTipo() {
        return tipo;
    }

    public String getCuentaOrigen() {
        return cuentaOrigen;
    }

    public String getCuentaDestino() {
        return cuentaDestino;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public String getEstado() {
        return estado;
    }

    public String getDetalle() {
        return detalle;
    }
}
