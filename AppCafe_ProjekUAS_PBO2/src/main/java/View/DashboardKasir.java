package View;

import Controller.Koneksi;
import Controller.MenuController;
import java.awt.FlowLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import model.Menu;
import view.MenuCard;

public class DashboardKasir extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(DashboardKasir.class.getName());

    /**
     * Creates new form Dashboard
     */
    
    private void hitungTotal() {

        double total = 0;

        DefaultTableModel model =
                (DefaultTableModel) tableKeranjang.getModel();

        for (int i = 0; i < model.getRowCount(); i++) {

            Object value = model.getValueAt(i, 4);

            if (value != null) {
                total += Double.parseDouble(
                        value.toString()
                );
            }
        }

        txtTotal.setText(
                String.format("%.0f", total)
        );
    }
    
    private void tambahKeKeranjang(Menu menu) {

        DefaultTableModel model =
                (DefaultTableModel) tableKeranjang.getModel();

        model.addRow(new Object[]{
            menu.getIdMenu(),
            menu.getNamaMenu(),
            menu.getHarga(),
            1,
            menu.getHarga()
        });

        hitungTotal();
    }
    
    private void resetTransaksi() {

        DefaultTableModel model =
                (DefaultTableModel) tableKeranjang.getModel();

        model.setRowCount(0);

        txtTotal.setText("");
        txtCash.setText("");
        txtKembali.setText("");
    }
    
    private void loadMenu() {

        panelMenu.removeAll();

        MenuController Controller =
                new MenuController();

        List<Menu> daftarMenu =
                Controller.getAllMenu();

        for (Menu menu : daftarMenu) {

            MenuCard card = new MenuCard();

            card.setData(menu);

            card.setListener(selectedMenu -> {
                tambahKeKeranjang(selectedMenu);
            });

            panelMenu.add(card);
        }

        panelMenu.revalidate();
        panelMenu.repaint();
    }
    
    private void hideTabHeader() {
    tabMain.setUI(new javax.swing.plaf.basic.BasicTabbedPaneUI() {
        @Override
        protected int calculateTabAreaHeight(int tabPlacement, int horizRunCount, int maxTabHeight) {
            return 0;
        }

        @Override
        protected void paintTabArea(java.awt.Graphics g, int tabPlacement, int selectedIndex) {
        }
    });
    }
    
    private void simpanTransaksi() {

        if (tableKeranjang.getRowCount() == 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "Keranjang masih kosong"
            );

            return;
        }

        if (txtCash.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Masukkan pembayaran"
            );

            return;
        }

        try {

            double total =
                    Double.parseDouble(
                            txtTotal.getText()
                    );

            double bayar =
                    Double.parseDouble(
                            txtCash.getText()
                    );

            if (bayar < total) {

                JOptionPane.showMessageDialog(
                        this,
                        "Pembayaran kurang"
                );

                return;
            }

            Connection conn =
                    Koneksi.getConnection();

            conn.setAutoCommit(false);

            String sqlTransaksi =
                    "INSERT INTO transaksi "
                    + "(id_user,total_harga,bayar,kembalian) "
                    + "VALUES (?,?,?,?)";

            PreparedStatement psTransaksi =
                    conn.prepareStatement(
                            sqlTransaksi,
                            PreparedStatement.RETURN_GENERATED_KEYS
                    );

            int idUser = 1;

            psTransaksi.setInt(
                    1,
                    idUser
            );

            psTransaksi.setDouble(
                    2,
                    total
            );

            psTransaksi.setDouble(
                    3,
                    bayar
            );

            psTransaksi.setDouble(
                    4,
                    Double.parseDouble(
                            txtKembali.getText()
                    )
            );

            psTransaksi.executeUpdate();

            ResultSet rs =
                    psTransaksi.getGeneratedKeys();

            int idTransaksi = 0;

            if (rs.next()) {

                idTransaksi =
                        rs.getInt(1);
            }

            DefaultTableModel model =
                    (DefaultTableModel)
                            tableKeranjang.getModel();

            for (int i = 0;
                    i < model.getRowCount();
                    i++) {

                int idMenu =
                        Integer.parseInt(
                                model.getValueAt(i, 0)
                                        .toString()
                        );

                int qty =
                        Integer.parseInt(
                                model.getValueAt(i, 3)
                                        .toString()
                        );

                double harga =
                        Double.parseDouble(
                                model.getValueAt(i, 2)
                                        .toString()
                        );

                double subtotal =
                        Double.parseDouble(
                                model.getValueAt(i, 4)
                                        .toString()
                        );

                String sqlDetail =
                        "INSERT INTO detail_transaksi "
                        + "(id_transaksi,id_menu,qty,harga_satuan,subtotal) "
                        + "VALUES (?,?,?,?,?)";

                PreparedStatement psDetail =
                        conn.prepareStatement(
                                sqlDetail
                        );

                psDetail.setInt(
                        1,
                        idTransaksi
                );

                psDetail.setInt(
                        2,
                        idMenu
                );

                psDetail.setInt(
                        3,
                        qty
                );

                psDetail.setDouble(
                        4,
                        harga
                );

                psDetail.setDouble(
                        5,
                        subtotal
                );

                psDetail.executeUpdate();

                PreparedStatement psStok =
                        conn.prepareStatement(
                                "UPDATE menu "
                                + "SET stok = stok - ? "
                                + "WHERE id_menu = ?"
                        );

                psStok.setInt(
                        1,
                        qty
                );

                psStok.setInt(
                        2,
                        idMenu
                );

                psStok.executeUpdate();
            }

            conn.commit();

            JOptionPane.showMessageDialog(
                    this,
                    "Transaksi berhasil"
            );

            resetTransaksi();

            loadMenu();

        } catch (Exception e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage()
            );
        }
    }
    
    public DashboardKasir() {
        initComponents();
        hideTabHeader();
        txtTotal.setEditable(false);
        txtKembali.setEditable(false);

        panelMenu.setLayout(
                new FlowLayout(
                        FlowLayout.LEFT,
                        10,
                        10
                )
        );
        
        
        
        DefaultTableModel model = new DefaultTableModel(
            new Object[]{
                "ID",
                "Menu",
                "Harga",
                "Qty",
                "Subtotal"
            },
            0
        );

        tableKeranjang.setModel(model);
        
        layoutTransaksi();
        loadTransaksi();
        loadMenu();
    }
    
    public void layoutTransaksi(){
        DefaultTableModel transaksiModel =
            new DefaultTableModel(
                    new Object[]{
                        "ID",
                        "Tanggal",
                        "Kasir",
                        "Total",
                        "Bayar",
                        "Kembalian"
                    },
                    0
            );

    tableTransaksi.setModel(transaksiModel);
    }
    
    private void loadTransaksi() {

        DefaultTableModel model =
                (DefaultTableModel) tableTransaksi.getModel();

        model.setRowCount(0);

        try {

            Connection conn =
                    Koneksi.getConnection();

            String sql =
                    "SELECT t.id_transaksi, "
                    + "t.tanggal, "
                    + "u.nama, "
                    + "t.total_harga, "
                    + "t.bayar, "
                    + "t.kembalian "
                    + "FROM transaksi t "
                    + "JOIN users u "
                    + "ON t.id_user = u.id_user "
                    + "ORDER BY t.id_transaksi DESC";

            PreparedStatement ps =
                    conn.prepareStatement(sql);

            ResultSet rs =
                    ps.executeQuery();

            while (rs.next()) {

                model.addRow(new Object[]{
                    rs.getInt("id_transaksi"),
                    rs.getTimestamp("tanggal"),
                    rs.getString("nama"),
                    rs.getDouble("total_harga"),
                    rs.getDouble("bayar"),
                    rs.getDouble("kembalian")
                });
            }

        } catch (Exception e) {

            e.printStackTrace();
        }
    }    

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        btnDashboard = new javax.swing.JButton();
        btnKasir = new javax.swing.JButton();
        jButton1 = new javax.swing.JButton();
        tabMain = new javax.swing.JTabbedPane();
        panelKasir = new javax.swing.JScrollPane();
        jSplitPane1 = new javax.swing.JSplitPane();
        panelMenu = new javax.swing.JPanel();
        panelKeranjang = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tableKeranjang = new javax.swing.JTable();
        btnBayar = new javax.swing.JButton();
        txtTotal = new javax.swing.JTextField();
        txtCash = new javax.swing.JTextField();
        txtKembali = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        btnReset = new javax.swing.JButton();
        panelDashboard = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tableTransaksi = new javax.swing.JTable();
        btnEkspor = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel2.setBackground(new java.awt.Color(153, 102, 0));

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel5.setText("Navigation");

        btnDashboard.setText("Dashboard");
        btnDashboard.addActionListener(this::btnDashboardActionPerformed);

        btnKasir.setText("Kasir");
        btnKasir.addActionListener(this::btnKasirActionPerformed);

        jButton1.setBackground(new java.awt.Color(255, 0, 0));
        jButton1.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton1.setForeground(new java.awt.Color(255, 255, 255));
        jButton1.setText("Logout");
        jButton1.addActionListener(this::jButton1ActionPerformed);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnDashboard, javax.swing.GroupLayout.DEFAULT_SIZE, 198, Short.MAX_VALUE)
                    .addComponent(btnKasir, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jButton1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(48, 48, 48)
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnDashboard)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnKasir)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton1)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jSplitPane1.setDividerLocation(400);
        jSplitPane1.setDividerSize(2);

        javax.swing.GroupLayout panelMenuLayout = new javax.swing.GroupLayout(panelMenu);
        panelMenu.setLayout(panelMenuLayout);
        panelMenuLayout.setHorizontalGroup(
            panelMenuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        panelMenuLayout.setVerticalGroup(
            panelMenuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 595, Short.MAX_VALUE)
        );

        jSplitPane1.setLeftComponent(panelMenu);

        panelKeranjang.setBackground(new java.awt.Color(153, 102, 0));

        tableKeranjang.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(tableKeranjang);

        btnBayar.setText("Bayar");
        btnBayar.addActionListener(this::btnBayarActionPerformed);

        txtCash.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtCashKeyReleased(evt);
            }
        });

        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("Kembali");

        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("Cash");

        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setText("Total");

        btnReset.setText("Reset");
        btnReset.addActionListener(this::btnResetActionPerformed);

        javax.swing.GroupLayout panelKeranjangLayout = new javax.swing.GroupLayout(panelKeranjang);
        panelKeranjang.setLayout(panelKeranjangLayout);
        panelKeranjangLayout.setHorizontalGroup(
            panelKeranjangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelKeranjangLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelKeranjangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel4, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(panelKeranjangLayout.createSequentialGroup()
                        .addGroup(panelKeranjangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 302, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(panelKeranjangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addComponent(jLabel2, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGroup(panelKeranjangLayout.createSequentialGroup()
                                    .addComponent(btnReset)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                    .addComponent(btnBayar, javax.swing.GroupLayout.PREFERRED_SIZE, 97, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(javax.swing.GroupLayout.Alignment.LEADING, panelKeranjangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(txtKembali, javax.swing.GroupLayout.PREFERRED_SIZE, 301, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtCash, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 301, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
            .addGroup(panelKeranjangLayout.createSequentialGroup()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 319, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 245, Short.MAX_VALUE))
        );
        panelKeranjangLayout.setVerticalGroup(
            panelKeranjangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelKeranjangLayout.createSequentialGroup()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 362, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel4)
                .addGap(2, 2, 2)
                .addComponent(txtTotal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel3)
                .addGap(1, 1, 1)
                .addComponent(txtCash, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtKembali, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelKeranjangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnBayar)
                    .addComponent(btnReset))
                .addGap(0, 63, Short.MAX_VALUE))
        );

        jSplitPane1.setRightComponent(panelKeranjang);

        panelKasir.setViewportView(jSplitPane1);

        tabMain.addTab("tab3", panelKasir);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("Dashboard");

        tableTransaksi.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane2.setViewportView(tableTransaksi);

        btnEkspor.setText("Ekspor");

        javax.swing.GroupLayout panelDashboardLayout = new javax.swing.GroupLayout(panelDashboard);
        panelDashboard.setLayout(panelDashboardLayout);
        panelDashboardLayout.setHorizontalGroup(
            panelDashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelDashboardLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelDashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 720, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelDashboardLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btnEkspor)))
                .addContainerGap())
        );
        panelDashboardLayout.setVerticalGroup(
            panelDashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelDashboardLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnEkspor)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        tabMain.addTab("tab2", panelDashboard);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(tabMain, javax.swing.GroupLayout.DEFAULT_SIZE, 732, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(tabMain, javax.swing.GroupLayout.DEFAULT_SIZE, 607, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnResetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetActionPerformed
        resetTransaksi();
    }//GEN-LAST:event_btnResetActionPerformed

    private void btnBayarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBayarActionPerformed
        simpanTransaksi();
        resetTransaksi();
    }//GEN-LAST:event_btnBayarActionPerformed

    private void txtCashKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCashKeyReleased

        try {

            if (txtCash.getText().trim().isEmpty()) {
                txtKembali.setText("");
                return;
            }

            double total =
                    Double.parseDouble(
                            txtTotal.getText()
                    );

            double cash =
                    Double.parseDouble(
                            txtCash.getText()
                    );

            double kembali = cash - total;

            txtKembali.setText(
                    String.valueOf(kembali)
            );

        } catch (Exception e) {

            txtKembali.setText("");

        }
    }//GEN-LAST:event_txtCashKeyReleased

    private void btnDashboardActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDashboardActionPerformed
        loadTransaksi();
        tabMain.setSelectedComponent(panelDashboard);
    }//GEN-LAST:event_btnDashboardActionPerformed

    private void btnKasirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnKasirActionPerformed
        tabMain.setSelectedComponent(panelKasir);
    }//GEN-LAST:event_btnKasirActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        java.awt.EventQueue.invokeLater(() -> new Login().setVisible(true));
        this.dispose();
    }//GEN-LAST:event_jButton1ActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new DashboardKasir().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBayar;
    private javax.swing.JButton btnDashboard;
    private javax.swing.JButton btnEkspor;
    private javax.swing.JButton btnKasir;
    private javax.swing.JButton btnReset;
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JSplitPane jSplitPane1;
    private javax.swing.JPanel panelDashboard;
    private javax.swing.JScrollPane panelKasir;
    private javax.swing.JPanel panelKeranjang;
    private javax.swing.JPanel panelMenu;
    private javax.swing.JTabbedPane tabMain;
    private javax.swing.JTable tableKeranjang;
    private javax.swing.JTable tableTransaksi;
    private javax.swing.JTextField txtCash;
    private javax.swing.JTextField txtKembali;
    private javax.swing.JTextField txtTotal;
    // End of variables declaration//GEN-END:variables
}
