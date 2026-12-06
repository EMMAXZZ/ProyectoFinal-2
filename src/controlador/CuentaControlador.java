package controlador;

import dao.CuentaDAO;
import java.sql.SQLException;
import java.util.List;
import modelo.Cliente;
import modelo.Cuenta;

/**
 * Reglas del modulo de cuentas bancarias.
 */
public class CuentaControlador {

    private final CuentaDAO dao = new CuentaDAO();

    public List<Cuenta> listar(Cliente cliente) throws SQLException {
        return dao.listar(cliente != null ? cliente.getIdCliente() : null);
    }

    public List<Cuenta> listarActivas() throws SQLException {
        return dao.listarActivas();
    }

    /** Devuelve el id de la cuenta creada por el procedimiento almacenado. */
    public int crear(Cliente cliente) throws SQLException {
        if (cliente == null) {
            throw new IllegalArgumentException("Seleccione un cliente.");
        }
        return dao.crear(cliente.getIdCliente());
    }

    public void cerrar(Cuenta cuenta) throws SQLException {
        if (cuenta == null) {
            throw new IllegalArgumentException("Seleccione una cuenta.");
        }
        if (!dao.cerrar(cuenta.getIdCuenta())) {
            throw new IllegalArgumentException("Solo se puede cerrar una cuenta activa con saldo ₡0,00.");
        }
    }
}
