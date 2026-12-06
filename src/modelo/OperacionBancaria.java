package modelo;

import conexion.Conexion;
import dao.MovimientoDAO;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Depositos, retiros y transferencias dentro de una transaccion JDBC.
 * Se usa igual para operaciones individuales y para los hilos.
 */
public class OperacionBancaria {

    public static final String DEPOSITO = "DEPOSITO";
    public static final String RETIRO = "RETIRO";
    public static final String TRANSFERENCIA = "TRANSFERENCIA";

    /** Maximo que admite DECIMAL(15,2). */
    public static final BigDecimal SALDO_MAXIMO = new BigDecimal("9999999999999.99");

    private final MovimientoDAO movimientoDAO = new MovimientoDAO();

    public ResultadoOperacion depositar(Integer destino, BigDecimal monto) {
        return ejecutar(DEPOSITO, null, destino, monto, false);
    }

    public ResultadoOperacion retirar(Integer origen, BigDecimal monto) {
        return ejecutar(RETIRO, origen, null, monto, false);
    }

    public ResultadoOperacion transferir(Integer origen, Integer destino, BigDecimal monto, boolean simularError) {
        return ejecutar(TRANSFERENCIA, origen, destino, monto, simularError);
    }

    /** Ejecuta una solicitud de la cola reutilizando los mismos metodos. */
    public ResultadoOperacion ejecutar(Solicitud s) {
        Integer origen = s.getOrigen() != null ? s.getOrigen().getIdCuenta() : null;
        Integer destino = s.getDestino() != null ? s.getDestino().getIdCuenta() : null;
        return switch (s.getTipo()) {
            case DEPOSITO -> depositar(destino, s.getMonto());
            case RETIRO -> retirar(origen, s.getMonto());
            default -> transferir(origen, destino, s.getMonto(), false);
        };
    }

    /** Valida el monto: mayor que cero, maximo dos decimales y dentro de DECIMAL(15,2). */
    public static String validarMonto(BigDecimal monto) {
        if (monto == null || monto.signum() <= 0) {
            return "El monto debe ser mayor que cero.";
        }
        if (monto.stripTrailingZeros().scale() > 2) {
            return "El monto admite como maximo dos decimales.";
        }
        if (monto.compareTo(SALDO_MAXIMO) > 0) {
            return "El monto supera la capacidad permitida.";
        }
        return null;
    }

    private ResultadoOperacion ejecutar(String tipo, Integer origen, Integer destino,
            BigDecimal monto, boolean simularError) {
        // 1. Validar datos (si son invalidos no se registra movimiento)
        String error = validarMonto(monto);
        if (error == null && !DEPOSITO.equals(tipo) && origen == null) {
            error = "Debe seleccionar la cuenta de origen.";
        }
        if (error == null && !RETIRO.equals(tipo) && destino == null) {
            error = "Debe seleccionar la cuenta de destino.";
        }
        if (error == null && TRANSFERENCIA.equals(tipo) && origen.equals(destino)) {
            error = "La cuenta de origen y destino deben ser diferentes.";
        }
        if (error != null) {
            return new ResultadoOperacion(ResultadoOperacion.Tipo.INVALIDA, error);
        }
        monto = monto.setScale(2);

        Connection con = null;
        try {
            // 2. Conexion y AutoCommit desactivado
            con = Conexion.obtenerConexion();
            con.setAutoCommit(false);

            // 3. Bloquear cuentas en orden ascendente de id (evita interbloqueos)
            DatosCuenta datosOrigen = null;
            DatosCuenta datosDestino = null;
            if (origen != null && destino != null && destino < origen) {
                datosDestino = bloquear(con, destino);
                datosOrigen = bloquear(con, origen);
            } else {
                if (origen != null) {
                    datosOrigen = bloquear(con, origen);
                }
                if (destino != null) {
                    datosDestino = bloquear(con, destino);
                }
            }
            if ((origen != null && datosOrigen == null) || (destino != null && datosDestino == null)) {
                con.rollback();
                return new ResultadoOperacion(ResultadoOperacion.Tipo.INVALIDA, "La cuenta no existe.");
            }

            // 4. Validar saldos y estados despues de obtener los bloqueos
            String rechazo = null;
            if (datosOrigen != null && !"ACTIVA".equals(datosOrigen.estado)) {
                rechazo = "La cuenta de origen " + codigo(origen) + " esta cerrada.";
            } else if (datosDestino != null && !"ACTIVA".equals(datosDestino.estado)) {
                rechazo = "La cuenta de destino " + codigo(destino) + " esta cerrada.";
            } else if (datosOrigen != null && datosOrigen.saldo.compareTo(monto) < 0) {
                rechazo = "Fondos insuficientes en la cuenta " + codigo(origen) + ".";
            } else if (datosDestino != null && datosDestino.saldo.add(monto).compareTo(SALDO_MAXIMO) > 0) {
                rechazo = "El saldo de la cuenta " + codigo(destino) + " superaria la capacidad permitida.";
            }
            if (rechazo != null) {
                // Rechazado: se registra el motivo y se confirma sin tocar saldos
                movimientoDAO.registrar(con, origen, destino, tipo, monto, "RECHAZADO", rechazo);
                con.commit();
                return new ResultadoOperacion(ResultadoOperacion.Tipo.RECHAZADA, rechazo);
            }

            // 5. Actualizar saldos
            if (origen != null) {
                actualizarSaldo(con, origen, monto.negate());
            }
            if (simularError) {
                throw new SQLException("Error simulado en la transferencia");
            }
            if (destino != null) {
                actualizarSaldo(con, destino, monto);
            }

            // 6. Registrar el movimiento aplicado con la misma conexion
            String detalle = "Operacion aplicada correctamente.";
            movimientoDAO.registrar(con, origen, destino, tipo, monto, "APLICADO", detalle);

            // 7. Confirmar
            con.commit();
            return new ResultadoOperacion(ResultadoOperacion.Tipo.APLICADA, detalle);

        } catch (SQLException ex) {
            if (con != null) {
                try {
                    con.rollback();
                } catch (SQLException e) {
                    // se informa el error original
                }
            }
            return new ResultadoOperacion(ResultadoOperacion.Tipo.ERROR,
                    "Error tecnico, se revirtio la operacion: " + ex.getMessage());
        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                    con.close();
                } catch (SQLException e) {
                    // nada mas que hacer
                }
            }
        }
    }

    /** SELECT ... FOR UPDATE: bloquea el registro hasta commit() o rollback(). */
    private DatosCuenta bloquear(Connection con, int idCuenta) throws SQLException {
        String sql = "SELECT saldo, estado FROM cuentas WHERE id_cuenta = ? FOR UPDATE";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCuenta);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new DatosCuenta(rs.getBigDecimal("saldo"), rs.getString("estado"));
                }
                return null;
            }
        }
    }

    private void actualizarSaldo(Connection con, int idCuenta, BigDecimal cambio) throws SQLException {
        String sql = "UPDATE cuentas SET saldo = saldo + ? WHERE id_cuenta = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBigDecimal(1, cambio);
            ps.setInt(2, idCuenta);
            if (ps.executeUpdate() != 1) {
                throw new SQLException("No se pudo actualizar el saldo de la cuenta " + codigo(idCuenta));
            }
        }
    }

    private String codigo(int idCuenta) {
        return String.format("%03d", idCuenta);
    }

    /** Saldo y estado leidos con el bloqueo. */
    private static class DatosCuenta {

        final BigDecimal saldo;
        final String estado;

        DatosCuenta(BigDecimal saldo, String estado) {
            this.saldo = saldo;
            this.estado = estado;
        }
    }
}
