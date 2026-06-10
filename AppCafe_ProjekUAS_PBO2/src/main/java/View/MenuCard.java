package view;

import model.Menu;

public class MenuCard extends javax.swing.JPanel {

    private Menu menu;

    public MenuCard() {
        initComponents();

        addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {

                if (listener != null) {
                    listener.onMenuSelected(menu);
                }

            }
        });
    }
    
    private MenuCardListener listener;
    
    public interface MenuCardListener {
        void onMenuSelected(Menu menu);
    }
    
    public void setListener(MenuCardListener listener) {
        this.listener = listener;
    }

    public void setData(Menu menu) {

        this.menu = menu;

        lblNama.setText(
                menu.getNamaMenu()
        );

        lblHarga.setText(
                "Rp " +
                String.format("%,.0f",
                        menu.getHarga())
        );
    }

    public Menu getMenu() {
        return menu;
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {

        lblNama = new javax.swing.JLabel();
        lblHarga = new javax.swing.JLabel();

        setBorder(
                javax.swing.BorderFactory
                        .createEtchedBorder()
        );

        lblNama.setFont(
                new java.awt.Font(
                        "Segoe UI",
                        1,
                        16
                )
        );

        lblHarga.setFont(
                new java.awt.Font(
                        "Segoe UI",
                        0,
                        14
                )
        );

        javax.swing.GroupLayout layout =
                new javax.swing.GroupLayout(this);

        this.setLayout(layout);

        layout.setHorizontalGroup(
                layout.createParallelGroup(
                        javax.swing.GroupLayout.Alignment.LEADING
                )
                        .addGroup(layout.createSequentialGroup()
                                .addContainerGap()
                                .addGroup(layout.createParallelGroup(
                                        javax.swing.GroupLayout.Alignment.LEADING
                                )
                                        .addComponent(lblNama)
                                        .addComponent(lblHarga))
                                .addContainerGap(80,
                                        Short.MAX_VALUE))
        );

        layout.setVerticalGroup(
                layout.createParallelGroup(
                        javax.swing.GroupLayout.Alignment.LEADING
                )
                        .addGroup(layout.createSequentialGroup()
                                .addGap(15)
                                .addComponent(lblNama)
                                .addGap(10)
                                .addComponent(lblHarga)
                                .addContainerGap(20,
                                        Short.MAX_VALUE))
        );
    }

    private javax.swing.JLabel lblHarga;
    private javax.swing.JLabel lblNama;
}