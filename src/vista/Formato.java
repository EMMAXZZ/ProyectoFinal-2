package vista;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.Component;

/**
 * Utilidades de presentacion: colones, fechas, tablas y mensajes.
 */
public final class Formato {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private Formato() {
    }

    /** Ejemplo: ₡100.000,00 */
    public static String colones(BigDecimal monto) {
        if (monto == null) {
            return "";
        }
        DecimalFormatSymbols simbolos = new DecimalFormatSymbols();
        simbolos.setGroupingSeparator('.');
        simbolos.setDecimalSeparator(',');
        return "₡" + new DecimalFormat("#,##0.00", simbolos).format(monto);
    }

    public static String fecha(LocalDateTime fecha) {
        return fecha == null ? "" : fecha.format(FECHA);
    }

    /** Modelo de tabla de solo lectura. */
    public static DefaultTableModel modelo(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }

    public static JTable tabla(DefaultTableModel modelo) {
        JTable tabla = new JTable(modelo);
        tabla.setRowHeight(24);
        tabla.setFillsViewportHeight(true);
        tabla.getTableHeader().setReorderingAllowed(false);
        return tabla;
    }

    public static void info(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "Sistema bancario", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void aviso(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "Sistema bancario", JOptionPane.WARNING_MESSAGE);
    }

    public static void error(Component padre, Exception ex) {
        String mensaje = ex instanceof IllegalArgumentException
                ? ex.getMessage()
                : "Error de base de datos: " + ex.getMessage();
        JOptionPane.showMessageDialog(padre, mensaje, "Sistema bancario",
                ex instanceof IllegalArgumentException ? JOptionPane.WARNING_MESSAGE : JOptionPane.ERROR_MESSAGE);
    }
}
