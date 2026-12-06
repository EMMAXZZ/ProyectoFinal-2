package dao;

import conexion.Conexion;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import modelo.Cuenta;

/**
 * Creacion (procedimiento almacenado), consulta y cierre de cuentas.
 */
public class CuentaDAO {

    private static final String SELECT_BASE = "SELECT c.id_cuenta, c.id_cliente, c.numero_cuenta, cl.nombre, "
            + "c.saldo, c.fecha_apertura, c.estado FROM cuentas c "
            + "INNER JOIN clientes cl ON c.id_cliente = cl.id_cliente ";

    /** Crea la cuenta con sp_crear_cuenta y devuelve el id generado. */
    public int crear(int idCliente) throws SQLException {
        try (Connection con = Conexion.obtenerConexion();
                CallableStatement cs = con.prepareCall("{call sp_crear_cuenta(?, ?)}")) {
            cs.setInt(1, idCliente);
            cs.registerOutParameter(2, Types.INTEGER);
            cs.execute();
            return cs.getInt(2);
        }
    }

    /** Lista todas las cuentas o solo las de un cliente si idCliente no es null. */
    public List<Cuenta> listar(Integer idCliente) throws SQLException {
        String sql = SELECT_BASE + (idCliente != null ? "WHERE c.id_cliente = ? " : "") + "ORDER BY c.id_cuenta";
        try (Connection con = Conexion.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            if (idCliente != null) {
                ps.setInt(1, idCliente);
            }
            return leer(ps);
        }
    }

    public List<Cuenta> listarActivas() throws SQLException {
        String sql = SELECT_BASE + "WHERE c.estado = 'ACTIVA' ORDER BY c.id_cuenta";
        try (Connection con = Conexion.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            return leer(ps);
        }
    }

    /**
     * Cierra la cuenta solo si esta activa y con saldo cero.
     * La condicion va dentro del UPDATE y se revisan las filas afectadas.
     */
    public boolean cerrar(int idCuenta) throws SQLException {
        String sql = "UPDATE cuentas SET estado = 'CERRADA' "
                + "WHERE id_cuenta = ? AND estado = 'ACTIVA' AND saldo = 0";
        try (Connection con = Conexion.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCuenta);
            return ps.executeUpdate() == 1;
        }
    }

    private List<Cuenta> leer(PreparedStatement ps) throws SQLException {
        List<Cuenta> lista = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Timestamp fecha = rs.getTimestamp("fecha_apertura");
                lista.add(new Cuenta(rs.getInt("id_cuenta"), rs.getInt("id_cliente"),
                        rs.getString("numero_cuenta"), rs.getString("nombre"), rs.getBigDecimal("saldo"),
                        fecha != null ? fecha.toLocalDateTime() : null, rs.getString("estado")));
            }
        }
        return lista;
    }
}
