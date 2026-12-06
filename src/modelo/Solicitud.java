package modelo;

import java.math.BigDecimal;

/**
 * Solicitud bancaria que se agrega a la lista y luego procesan los hilos.
 * Agregarla no toca la base de datos.
 */
public class Solicitud {

    public static final String PENDIENTE = "PENDIENTE";
    public static final String PROCESANDO = "PROCESANDO";
    public static final String APLICADA = "APLICADA";
    public static final String RECHAZADA = "RECHAZADA";
    public static final String ERROR = "ERROR";

    private final int id;
    private final String tipo;
    private final Cuenta origen;
    private final Cuenta destino;
    private final BigDecimal monto;

    // Se modifican desde los hilos trabajadores, por eso son volatile
    private volatile String estado = PENDIENTE;
    private volatile String resultado = "";
    private volatile String hilo = "";

    public Solicitud(int id, String tipo, Cuenta origen, Cuenta destino, BigDecimal monto) {
        this.id = id;
        this.tipo = tipo;
        this.origen = origen;
        this.destino = destino;
        this.monto = monto;
    }

    public int getId() {
        return id;
    }

    public String getTipo() {
        return tipo;
    }

    public Cuenta getOrigen() {
        return origen;
    }

    public Cuenta getDestino() {
        return destino;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getResultado() {
        return resultado;
    }

    public void setResultado(String resultado) {
        this.resultado = resultado;
    }

    public String getHilo() {
        return hilo;
    }

    public void setHilo(String hilo) {
        this.hilo = hilo;
    }

    public boolean isPendiente() {
        return PENDIENTE.equals(estado);
    }
}
