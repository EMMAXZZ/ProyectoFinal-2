package controlador;

import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javax.swing.SwingUtilities;
import modelo.OperacionBancaria;
import modelo.ResultadoOperacion;
import modelo.Solicitud;

/**
 * Procesa las solicitudes pendientes con dos hilos trabajadores.
 * Cada operacion abre su propia conexion JDBC (ver OperacionBancaria).
 */
public class ProcesadorSolicitudes {

    private final OperacionBancaria operacion = new OperacionBancaria();

    /**
     * @param pendientes        solicitudes a procesar
     * @param pruebaConcurrente usa CountDownLatch para que ambos hilos inicien juntos
     * @param alActualizar      se ejecuta en Swing cada vez que cambia una solicitud
     * @param alFinalizar       se ejecuta en Swing cuando ambos hilos terminan
     */
    public void procesar(List<Solicitud> pendientes, boolean pruebaConcurrente,
            Runnable alActualizar, Runnable alFinalizar) {

        ConcurrentLinkedQueue<Solicitud> cola = new ConcurrentLinkedQueue<>(pendientes);
        // Nueva instancia compartida en cada ejecucion
        CountDownLatch inicio = pruebaConcurrente ? new CountDownLatch(2) : null;

        Runnable trabajo = () -> {
            boolean primera = true;
            // poll() saca la solicitud de la cola, asi ninguna se procesa dos veces
            Solicitud s = cola.poll();
            while (s != null) {
                s.setEstado(Solicitud.PROCESANDO);
                s.setHilo(Thread.currentThread().getName());
                SwingUtilities.invokeLater(alActualizar);

                boolean puedeContinuar = true;
                if (inicio != null && primera) {
                    primera = false;
                    try {
                        inicio.countDown();
                        if (!inicio.await(5, TimeUnit.SECONDS)) {
                            throw new IllegalStateException("No fue posible coordinar los hilos");
                        }
                    } catch (InterruptedException ex) {
                        Thread.currentThread().interrupt();
                        terminar(s, Solicitud.ERROR, "Hilo interrumpido antes de iniciar la transaccion.", alActualizar);
                        return;
                    } catch (IllegalStateException ex) {
                        terminar(s, Solicitud.ERROR, ex.getMessage(), alActualizar);
                        puedeContinuar = false;
                    }
                }

                if (puedeContinuar) {
                    ResultadoOperacion r = operacion.ejecutar(s);
                    String estado;
                    switch (r.getTipo()) {
                        case APLICADA:
                            estado = Solicitud.APLICADA;
                            break;
                        case ERROR:
                            estado = Solicitud.ERROR;
                            break;
                        default:
                            estado = Solicitud.RECHAZADA;
                            break;
                    }
                    terminar(s, estado, r.getMensaje(), alActualizar);
                }
                s = cola.poll();
            }
        };

        Thread hilo1 = new Thread(trabajo, "Trabajador-1");
        Thread hilo2 = new Thread(trabajo, "Trabajador-2");
        hilo1.start();
        hilo2.start();

        // Se espera a los hilos fuera del hilo de eventos de Swing
        new Thread(() -> {
            try {
                hilo1.join();
                hilo2.join();
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
            SwingUtilities.invokeLater(alFinalizar);
        }, "Supervisor").start();
    }

    private void terminar(Solicitud s, String estado, String mensaje, Runnable alActualizar) {
        s.setResultado(mensaje);
        s.setEstado(estado);
        SwingUtilities.invokeLater(alActualizar);
    }
}
