package Controller;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import model.Menu;

public class MenuController {

    public ArrayList<Menu> getAllMenu() {

        ArrayList<Menu> listMenu = new ArrayList<>();

        try {

            Connection conn = Koneksi.getConnection();

            String sql = "SELECT * FROM menu";

            PreparedStatement ps = conn.prepareStatement(sql);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                Menu menu = new Menu();

                menu.setIdMenu(rs.getInt("id_menu"));
                menu.setNamaMenu(rs.getString("nama_menu"));
                menu.setKategori(rs.getString("kategori"));
                menu.setHarga(rs.getDouble("harga"));
                menu.setStok(rs.getInt("stok"));

                listMenu.add(menu);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return listMenu;
    }
}