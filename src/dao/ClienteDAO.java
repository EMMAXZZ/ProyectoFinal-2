package dao;

import conexion.Conexion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import modelo.Cliente;

/**
 * CRUD de clientes con PreparedStatement.
 */
public class ClienteDAO {

    public List<Cliente> listar(String filtro) throws SQLException {
        String sql = "SELECT id_cliente, identificacion, nombre, telefono, correo FROM clientes "
                + "WHERE nombre LIKE ? OR identificacion LIKE ? ORDER BY id_cliente";
        List<Cliente> lista = new ArrayList<>();
        String patron = "%" + (filtro == null ? "" : filtro.trim()) + "%";
        try (Connection con = Conexion.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, patron);
            ps.setString(2, patron);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Cliente(rs.getInt("id_cliente"), rs.getString("identificacion"),
                            rs.getString("nombre"), rs.getString("telefono"), rs.getString("correo")));
                }
            }
        }
        return lista;
    }

    /** Indica si la identificacion ya la tiene otro cliente (distinto de idExcluir). */
    public boolean existeIdentificacion(String identificacion, int idExcluir) throws SQLException {
        String sql = "SELECT COUNT(*) FROM clientes WHERE identificacion = ? AND id_cliente <> ?";
        try (Connection con = Conexion.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, identificacion);
            ps.setInt(2, idExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public void insertar(Cliente c) throws SQLException {
        String sql = "INSERT INTO clientes (identificacion, nombre, telefono, correo) VALUES (?, ?, ?, ?)";
        try (Connection con = Conexion.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getIdentificacion());
            ps.setString(2, c.getNombre());
            ps.setString(3, c.getTelefono());
            ps.setString(4, c.getCorreo());
            ps.executeUpdate();
        }
    }

    public boolean actualizar(Cliente c) throws SQLException {
        String sql = "UPDATE clientes SET identificacion = ?, nombre = ?, telefono = ?, correo = ? "
                + "WHERE id_cliente = ?";
        try (Connection con = Conexion.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getIdentificacion());
            ps.setString(2, c.getNombre());
            ps.setString(3, c.getTelefono());
            ps.setString(4, c.getCorreo());
            ps.setInt(5, c.getIdCliente());
            return ps.executeUpdate() == 1;
        }
    }

    /** Cuenta las cuentas del cliente, sin importar si estan activas o cerradas. */
    public boolean tieneCuentas(int idCliente) throws SQLException {
        String sql = "SELECT COUNT(*) FROM cuentas WHERE id_cliente = ?";
        try (Connection con = Conexion.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public boolean eliminar(int idCliente) throws SQLException {
        String sql = "DELETE FROM clientes WHERE id_cliente = ?";
        try (Connection con = Conexion.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            return ps.executeUpdate() == 1;
        }
    }
}
