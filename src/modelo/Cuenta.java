package modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Representa una cuenta bancaria (tabla cuentas).
 */
public class Cuenta {

    private int idCuenta;
    private int idCliente;
    private String numeroCuenta;
    private String nombreCliente;
    private BigDecimal saldo;
    private LocalDateTime fechaApertura;
    private String estado;

    public Cuenta() {
    }

    public Cuenta(int idCuenta, int idCliente, String numeroCuenta, String nombreCliente,
            BigDecimal saldo, LocalDateTime fechaApertura, String estado) {
        this.idCuenta = idCuenta;
        this.idCliente = idCliente;
        this.numeroCuenta = numeroCuenta;
        this.nombreCliente = nombreCliente;
        this.saldo = saldo;
        this.fechaApertura = fechaApertura;
        this.estado = estado;
    }

    public int getIdCuenta() {
        return idCuenta;
    }

    public void setIdCuenta(int idCuenta) {
        this.idCuenta = idCuenta;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public String getNumeroCuenta() {
        return numeroCuenta;
    }

    public void setNumeroCuenta(String numeroCuenta) {
        this.numeroCuenta = numeroCuenta;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public void setSaldo(BigDecimal saldo) {
        this.saldo = saldo;
    }

    public LocalDateTime getFechaApertura() {
        return fechaApertura;
    }

    public void setFechaApertura(LocalDateTime fechaApertura) {
        this.fechaApertura = fechaApertura;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    /** Codigo corto para mostrar en pantalla, por ejemplo 001. */
    public String getCodigo() {
        return String.format("%03d", idCuenta);
    }

    @Override
    public String toString() {
        return getCodigo() + " - " + nombreCliente;
    }
}
