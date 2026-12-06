package dao;

import conexion.Conexion;
import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import modelo.Movimiento;

/**
 * Registro (procedimiento almacenado) y consulta del historial de movimientos.
 */
public class MovimientoDAO {

    /**
     * Registra el movimiento con sp_registrar_movimiento.
     * Usa la conexion de la transaccion y NO hace commit ni rollback.
     */
    public void registrar(Connection con, Integer origen, Integer destino, String tipo,
            BigDecimal monto, String estado, String detalle) throws SQLException {
        try (CallableStatement cs = con.prepareCall("{call sp_registrar_movimiento(?, ?, ?, ?, ?, ?)}")) {
            if (origen != null) {
                cs.setInt(1, origen);
            } else {
                cs.setNull(1, Types.INTEGER);
            }
            if (destino != null) {
                cs.setInt(2, destino);
            } else {
                cs.setNull(2, Types.INTEGER);
            }
            cs.setString(3, tipo);
            cs.setBigDecimal(4, monto);
            cs.setString(5, estado);
            cs.setString(6, detalle);
            cs.execute();
        }
    }

    /**
     * Lista los movimientos del mas reciente al mas antiguo.
     * Si idCuenta no es null, trae aquellos donde la cuenta es origen o destino.
     * Se usa LEFT JOIN porque depositos no tienen origen y retiros no tienen destino.
     */
    public List<Movimiento> listar(Integer idCuenta) throws SQLException {
        String sql = "SELECT m.id_movimiento, m.fecha, m.tipo, o.id_cuenta AS id_origen, "
                + "d.id_cuenta AS id_destino, m.monto, m.estado, m.detalle "
                + "FROM movimientos m "
                + "LEFT JOIN cuentas o ON m.cuenta_origen = o.id_cuenta "
                + "LEFT JOIN cuentas d ON m.cuenta_destino = d.id_cuenta "
                + (idCuenta != null ? "WHERE m.cuenta_origen = ? OR m.cuenta_destino = ? " : "")
                + "ORDER BY m.fecha DESC, m.id_movimiento DESC";
        List<Movimiento> lista = new ArrayList<>();
        try (Connection con = Conexion.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            if (idCuenta != null) {
                ps.setInt(1, idCuenta);
                ps.setInt(2, idCuenta);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Movimiento(rs.getInt("id_movimiento"),
                            rs.getTimestamp("fecha").toLocalDateTime(), rs.getString("tipo"),
                            codigo(rs, "id_origen"), codigo(rs, "id_destino"), rs.getBigDecimal("monto"),
                            rs.getString("estado"), rs.getString("detalle")));
                }
            }
        }
        return lista;
    }

    private String codigo(ResultSet rs, String columna) throws SQLException {
        int id = rs.getInt(columna);
        return rs.wasNull() ? "—" : String.format("%03d", id);
    }
}
