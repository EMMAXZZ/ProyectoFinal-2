package controlador;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import modelo.Cuenta;
import modelo.OperacionBancaria;
import modelo.ResultadoOperacion;
import modelo.Solicitud;

/**
 * Operaciones individuales y manejo de la lista de solicitudes.
 */
public class OperacionControlador {

    private final OperacionBancaria operacion = new OperacionBancaria();
    private final ProcesadorSolicitudes procesador = new ProcesadorSolicitudes();
    private final List<Solicitud> solicitudes = new ArrayList<>();
    private int consecutivo = 1;

    public ResultadoOperacion ejecutar(String tipo, Cuenta origen, Cuenta destino, String montoTexto,
            boolean simularError) {
        BigDecimal monto;
        try {
            monto = leerMonto(montoTexto);
        } catch (IllegalArgumentException ex) {
            return new ResultadoOperacion(ResultadoOperacion.Tipo.INVALIDA, ex.getMessage());
        }
        Integer idOrigen = origen != null ? origen.getIdCuenta() : null;
        Integer idDestino = destino != null ? destino.getIdCuenta() : null;
        switch (tipo) {
            case OperacionBancaria.DEPOSITO:
                return operacion.depositar(idDestino, monto);
            case OperacionBancaria.RETIRO:
                return operacion.retirar(idOrigen, monto);
            default:
                return operacion.transferir(idOrigen, idDestino, monto, simularError);
        }
    }

    /** Agrega una solicitud pendiente. No toca saldos ni la base de datos. */
    public Solicitud agregarSolicitud(String tipo, Cuenta origen, Cuenta destino, String montoTexto) {
        BigDecimal monto = leerMonto(montoTexto);
        if (!OperacionBancaria.DEPOSITO.equals(tipo) && origen == null) {
            throw new IllegalArgumentException("Seleccione la cuenta de origen.");
        }
        if (!OperacionBancaria.RETIRO.equals(tipo) && destino == null) {
            throw new IllegalArgumentException("Seleccione la cuenta de destino.");
        }
        if (OperacionBancaria.TRANSFERENCIA.equals(tipo) && origen.getIdCuenta() == destino.getIdCuenta()) {
            throw new IllegalArgumentException("La cuenta de origen y destino deben ser diferentes.");
        }
        Solicitud s = new Solicitud(consecutivo++, tipo,
                OperacionBancaria.DEPOSITO.equals(tipo) ? null : origen,
                OperacionBancaria.RETIRO.equals(tipo) ? null : destino, monto);
        solicitudes.add(s);
        return s;
    }

    public void eliminarSolicitud(Solicitud s) {
        if (s == null || !s.isPendiente()) {
            throw new IllegalArgumentException("Solo se pueden eliminar solicitudes pendientes.");
        }
        solicitudes.remove(s);
    }

    public List<Solicitud> getSolicitudes() {
        return solicitudes;
    }

    /**
     * Inicia el procesamiento con dos hilos.
     * En la prueba concurrente se exigen exactamente dos solicitudes pendientes.
     */
    public void procesar(boolean pruebaConcurrente, Runnable alActualizar, Runnable alFinalizar) {
        List<Solicitud> pendientes = new ArrayList<>();
        for (Solicitud s : solicitudes) {
            if (s.isPendiente()) {
                pendientes.add(s);
            }
        }
        if (pendientes.isEmpty()) {
            throw new IllegalArgumentException("No hay solicitudes pendientes.");
        }
        if (pruebaConcurrente && pendientes.size() != 2) {
            throw new IllegalArgumentException("La prueba concurrente requiere exactamente dos solicitudes pendientes.");
        }
        procesador.procesar(pendientes, pruebaConcurrente, alActualizar, alFinalizar);
    }

    private BigDecimal leerMonto(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new IllegalArgumentException("Ingrese el monto.");
        }
        BigDecimal monto;
        try {
            monto = new BigDecimal(texto.trim().replace(",", "."));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Ingrese un monto numerico valido.");
        }
        String error = OperacionBancaria.validarMonto(monto);
        if (error != null) {
            throw new IllegalArgumentException(error);
        }
        return monto;
    }
}
