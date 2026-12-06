package modelo;

/**
 * Resultado de una operacion bancaria (deposito, retiro o transferencia).
 */
public class ResultadoOperacion {

    public enum Tipo {
        APLICADA, RECHAZADA, INVALIDA, ERROR
    }

    private final Tipo tipo;
    private final String mensaje;

    public ResultadoOperacion(Tipo tipo, String mensaje) {
        this.tipo = tipo;
        this.mensaje = mensaje;
    }

    public Tipo getTipo() {
        return tipo;
    }

    public String getMensaje() {
        return mensaje;
    }

    public boolean isAplicada() {
        return tipo == Tipo.APLICADA;
    }
}
