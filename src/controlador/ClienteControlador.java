package controlador;

import dao.ClienteDAO;
import java.sql.SQLException;
import java.util.List;
import modelo.Cliente;

/**
 * Validaciones y reglas del modulo de clientes.
 * Lanza IllegalArgumentException con un mensaje para el usuario.
 */
public class ClienteControlador {

    private final ClienteDAO dao = new ClienteDAO();

    public List<Cliente> listar(String filtro) throws SQLException {
        return dao.listar(filtro);
    }

    public void registrar(String identificacion, String nombre, String telefono, String correo) throws SQLException {
        Cliente c = validar(0, identificacion, nombre, telefono, correo);
        dao.insertar(c);
    }

    public void modificar(int idCliente, String identificacion, String nombre, String telefono, String correo)
            throws SQLException {
        Cliente c = validar(idCliente, identificacion, nombre, telefono, correo);
        if (!dao.actualizar(c)) {
            throw new IllegalArgumentException("El cliente ya no existe.");
        }
    }

    public void eliminar(int idCliente) throws SQLException {
        if (dao.tieneCuentas(idCliente)) {
            throw new IllegalArgumentException("No se puede eliminar: el cliente tiene cuentas asociadas.");
        }
        if (!dao.eliminar(idCliente)) {
            throw new IllegalArgumentException("El cliente ya no existe.");
        }
    }

    private Cliente validar(int id, String identificacion, String nombre, String telefono, String correo)
            throws SQLException {
        identificacion = limpiar(identificacion);
        nombre = limpiar(nombre);
        telefono = limpiar(telefono);
        correo = limpiar(correo);
        if (identificacion.isEmpty() || nombre.isEmpty() || telefono.isEmpty() || correo.isEmpty()) {
            throw new IllegalArgumentException("Todos los campos son obligatorios.");
        }
        if (!correo.contains("@") || !correo.contains(".") || correo.contains(" ")) {
            throw new IllegalArgumentException("El correo electronico no tiene un formato valido.");
        }
        if (dao.existeIdentificacion(identificacion, id)) {
            throw new IllegalArgumentException("Ya existe un cliente con esa identificacion.");
        }
        return new Cliente(id, identificacion, nombre, telefono, correo);
    }

    private String limpiar(String texto) {
        return texto == null ? "" : texto.trim();
    }
}
