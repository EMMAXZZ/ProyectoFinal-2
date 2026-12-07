package controlador;

import dao.MovimientoDAO;
import java.sql.SQLException;
import java.util.List;
import modelo.Cuenta;
import modelo.Movimiento;

/**
 * Consulta del historial de movimientos.
 */
public class HistorialControlador {

    private final MovimientoDAO dao = new MovimientoDAO();

    /** Si cuenta es null devuelve todos los movimientos. */
    public List<Movimiento> listar(Cuenta cuenta) throws SQLException {
        return dao.listar(cuenta != null ? cuenta.getIdCuenta() : null);
    }
}
