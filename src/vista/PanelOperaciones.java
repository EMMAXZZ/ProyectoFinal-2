package vista;

import controlador.CuentaControlador;
import controlador.OperacionControlador;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.JComboBox;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import modelo.Cuenta;
import modelo.OperacionBancaria;
import modelo.ResultadoOperacion;
import modelo.Solicitud;

/**
 * RF-03 y RF-05: operaciones individuales y procesamiento con hilos.
 * Formulario de NetBeans (JPanel Form): el diseno esta en PanelOperaciones.form.
 */
public class PanelOperaciones extends javax.swing.JPanel {

    private final OperacionControlador controlador = new OperacionControlador();
    private final CuentaControlador cuentaControlador = new CuentaControlador();
    private final DefaultTableModel modeloSaldos = Formato.modelo("Cuenta", "Propietario", "Saldo");
    private final DefaultTableModel modeloSolicitudes = Formato.modelo("ID", "Tipo", "Origen", "Destino",
            "Monto", "Estado", "Resultado", "Hilo");
    /** La ventana principal lo usa para bloquear las otras pestañas mientras trabajan los hilos. */
    private Consumer<Boolean> bloquearVentana = b -> {
    };

    public PanelOperaciones() {
        initComponents();
        tablaSaldos.setModel(modeloSaldos);
        tablaSaldos.setRowHeight(24);
        tablaSolicitudes.setModel(modeloSolicitudes);
        tablaSolicitudes.setRowHeight(24);
        tablaSolicitudes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaSolicitudes.getColumnModel().getColumn(6).setPreferredWidth(300);
        ajustarCampos();
    }

    public void setBloquearVentana(Consumer<Boolean> bloquearVentana) {
        this.bloquearVentana = bloquearVentana;
    }

    /** Muestra solo los campos que usa el tipo de operacion. */
    private void ajustarCampos() {
        String tipo = (String) cmbTipo.getSelectedItem();
        boolean usaOrigen = !OperacionBancaria.DEPOSITO.equals(tipo);
        boolean usaDestino = !OperacionBancaria.RETIRO.equals(tipo);
        boolean transferencia = OperacionBancaria.TRANSFERENCIA.equals(tipo);
        lblOrigen.setVisible(usaOrigen);
        cmbOrigen.setVisible(usaOrigen);
        lblDestino.setVisible(usaDestino);
        cmbDestino.setVisible(usaDestino);
        chkSimularError.setVisible(transferencia);
        if (!transferencia) {
            chkSimularError.setSelected(false);
        }
    }

    /** Recarga las cuentas activas, los saldos y la lista de solicitudes. */
    public void refrescar() {
        try {
            List<Cuenta> activas = cuentaControlador.listarActivas();
            recargarCombo(cmbOrigen, activas);
            recargarCombo(cmbDestino, activas);
            modeloSaldos.setRowCount(0);
            for (Cuenta c : activas) {
                modeloSaldos.addRow(new Object[]{c.getCodigo(), c.getNombreCliente(), Formato.colones(c.getSaldo())});
            }
        } catch (Exception ex) {
            Formato.error(this, ex);
        }
        refrescarSolicitudes();
    }

    private void recargarCombo(JComboBox<Cuenta> combo, List<Cuenta> cuentas) {
        Cuenta actual = (Cuenta) combo.getSelectedItem();
        combo.removeAllItems();
        for (Cuenta c : cuentas) {
            combo.addItem(c);
            if (actual != null && actual.getIdCuenta() == c.getIdCuenta()) {
                combo.setSelectedItem(c);
            }
        }
    }

    private void refrescarSolicitudes() {
        int fila = tablaSolicitudes.getSelectedRow();
        modeloSolicitudes.setRowCount(0);
        for (Solicitud s : controlador.getSolicitudes()) {
            modeloSolicitudes.addRow(new Object[]{s.getId(), s.getTipo(),
                s.getOrigen() != null ? s.getOrigen().getCodigo() : "—",
                s.getDestino() != null ? s.getDestino().getCodigo() : "—",
                Formato.colones(s.getMonto()), s.getEstado(), s.getResultado(), s.getHilo()});
        }
        if (fila >= 0 && fila < modeloSolicitudes.getRowCount()) {
            tablaSolicitudes.setRowSelectionInterval(fila, fila);
        }
    }

    private Cuenta origen() {
        return cmbOrigen.isVisible() ? (Cuenta) cmbOrigen.getSelectedItem() : null;
    }

    private Cuenta destino() {
        return cmbDestino.isVisible() ? (Cuenta) cmbDestino.getSelectedItem() : null;
    }

    private String resumen() {
        int aplicadas = 0, rechazadas = 0, errores = 0;
        for (Solicitud s : controlador.getSolicitudes()) {
            switch (s.getEstado()) {
                case Solicitud.APLICADA -> aplicadas++;
                case Solicitud.RECHAZADA -> rechazadas++;
                case Solicitud.ERROR -> errores++;
                default -> {
                }
            }
        }
        return "Procesamiento finalizado.\nAplicadas: " + aplicadas + "\nRechazadas: " + rechazadas
                + "\nCon error: " + errores;
    }

    /** Deshabilita lo que modifica la cola, operaciones individuales y las otras pestañas. */
    private void habilitar(boolean activo) {
        cmbTipo.setEnabled(activo);
        cmbOrigen.setEnabled(activo);
        cmbDestino.setEnabled(activo);
        txtMonto.setEnabled(activo);
        chkSimularError.setEnabled(activo);
        chkPrueba.setEnabled(activo);
        btnEjecutar.setEnabled(activo);
        btnAgregar.setEnabled(activo);
        btnEliminar.setEnabled(activo);
        btnProcesar.setEnabled(activo);
        bloquearVentana.accept(!activo);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        cmbTipo = new javax.swing.JComboBox<>();
        lblOrigen = new javax.swing.JLabel();
        cmbOrigen = new javax.swing.JComboBox<>();
        lblDestino = new javax.swing.JLabel();
        cmbDestino = new javax.swing.JComboBox<>();
        jLabel2 = new javax.swing.JLabel();
        txtMonto = new javax.swing.JTextField();
        chkSimularError = new javax.swing.JCheckBox();
        btnEjecutar = new javax.swing.JButton();
        btnAgregar = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tablaSaldos = new javax.swing.JTable();
        jLabel4 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tablaSolicitudes = new javax.swing.JTable();
        btnEliminar = new javax.swing.JButton();
        chkPrueba = new javax.swing.JCheckBox();
        btnProcesar = new javax.swing.JButton();

        setPreferredSize(new java.awt.Dimension(1100, 560));
        setLayout(null);

        jLabel1.setText("Tipo:");
        add(jLabel1);
        jLabel1.setBounds(20, 15, 130, 25);

        cmbTipo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "DEPOSITO", "RETIRO", "TRANSFERENCIA" }));
        cmbTipo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbTipoActionPerformed(evt);
            }
        });
        add(cmbTipo);
        cmbTipo.setBounds(160, 15, 250, 25);

        lblOrigen.setText("Cuenta de origen:");
        add(lblOrigen);
        lblOrigen.setBounds(20, 50, 130, 25);

        add(cmbOrigen);
        cmbOrigen.setBounds(160, 50, 250, 25);
        lblDestino.setText("Cuenta de destino:");
        add(lblDestino);
        lblDestino.setBounds(20, 85, 130, 25);

        add(cmbDestino);
        cmbDestino.setBounds(160, 85, 250, 25);
        jLabel2.setText("Monto (₡):");
        add(jLabel2);
        jLabel2.setBounds(20, 120, 130, 25);

        add(txtMonto);
        txtMonto.setBounds(160, 120, 250, 25);
        chkSimularError.setText("Simular error en transferencia");
        add(chkSimularError);
        chkSimularError.setBounds(20, 155, 300, 25);

        btnEjecutar.setText("Ejecutar operación");
        btnEjecutar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEjecutarActionPerformed(evt);
            }
        });
        add(btnEjecutar);
        btnEjecutar.setBounds(20, 190, 190, 30);

        btnAgregar.setText("Agregar solicitud");
        btnAgregar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAgregarActionPerformed(evt);
            }
        });
        add(btnAgregar);
        btnAgregar.setBounds(220, 190, 190, 30);

        jLabel3.setText("Saldos de cuentas activas:");
        add(jLabel3);
        jLabel3.setBounds(450, 15, 300, 25);

        jScrollPane1.setViewportView(tablaSaldos);

        add(jScrollPane1);
        jScrollPane1.setBounds(450, 45, 630, 175);

        jLabel4.setText("Solicitudes:");
        add(jLabel4);
        jLabel4.setBounds(20, 235, 200, 25);

        jScrollPane2.setViewportView(tablaSolicitudes);

        add(jScrollPane2);
        jScrollPane2.setBounds(20, 265, 1060, 235);

        btnEliminar.setText("Eliminar solicitud");
        btnEliminar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEliminarActionPerformed(evt);
            }
        });
        add(btnEliminar);
        btnEliminar.setBounds(20, 512, 170, 30);

        chkPrueba.setText("Prueba concurrente (CountDownLatch)");
        add(chkPrueba);
        chkPrueba.setBounds(205, 512, 290, 30);

        btnProcesar.setText("Procesar solicitudes");
        btnProcesar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProcesarActionPerformed(evt);
            }
        });
        add(btnProcesar);
        btnProcesar.setBounds(505, 512, 190, 30);
    }// </editor-fold>//GEN-END:initComponents

    private void cmbTipoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbTipoActionPerformed
        ajustarCampos();
    }//GEN-LAST:event_cmbTipoActionPerformed

    private void btnEjecutarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEjecutarActionPerformed
        ResultadoOperacion r = controlador.ejecutar((String) cmbTipo.getSelectedItem(), origen(), destino(),
                txtMonto.getText(), chkSimularError.isSelected());
        switch (r.getTipo()) {
            case APLICADA -> Formato.info(this, "Operación aplicada.\n" + r.getMensaje());
            case RECHAZADA -> Formato.aviso(this, "Operación rechazada.\n" + r.getMensaje());
            case INVALIDA -> Formato.aviso(this, "Datos inválidos.\n" + r.getMensaje());
            default -> Formato.error(this, new Exception(r.getMensaje()));
        }
        if (r.isAplicada()) {
            txtMonto.setText("");
        }
        refrescar();
    }//GEN-LAST:event_btnEjecutarActionPerformed

    private void btnAgregarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAgregarActionPerformed
        try {
            controlador.agregarSolicitud((String) cmbTipo.getSelectedItem(), origen(), destino(), txtMonto.getText());
            txtMonto.setText("");
            refrescarSolicitudes();
        } catch (Exception ex) {
            Formato.error(this, ex);
        }
    }//GEN-LAST:event_btnAgregarActionPerformed

    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
        int fila = tablaSolicitudes.getSelectedRow();
        if (fila < 0) {
            Formato.aviso(this, "Seleccione una solicitud.");
            return;
        }
        try {
            controlador.eliminarSolicitud(controlador.getSolicitudes().get(fila));
            refrescarSolicitudes();
        } catch (Exception ex) {
            Formato.error(this, ex);
        }
    }//GEN-LAST:event_btnEliminarActionPerformed

    private void btnProcesarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProcesarActionPerformed
        try {
            habilitar(false);
            controlador.procesar(chkPrueba.isSelected(), this::refrescarSolicitudes, () -> {
                habilitar(true);
                refrescar();
                Formato.info(this, resumen());
            });
        } catch (Exception ex) {
            habilitar(true);
            Formato.error(this, ex);
        }
    }//GEN-LAST:event_btnProcesarActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAgregar;
    private javax.swing.JButton btnEjecutar;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnProcesar;
    private javax.swing.JCheckBox chkPrueba;
    private javax.swing.JCheckBox chkSimularError;
    private javax.swing.JComboBox<modelo.Cuenta> cmbDestino;
    private javax.swing.JComboBox<modelo.Cuenta> cmbOrigen;
    private javax.swing.JComboBox<String> cmbTipo;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblDestino;
    private javax.swing.JLabel lblOrigen;
    private javax.swing.JTable tablaSaldos;
    private javax.swing.JTable tablaSolicitudes;
    private javax.swing.JTextField txtMonto;
    // End of variables declaration//GEN-END:variables
}
