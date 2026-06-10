package Controller;

import java.sql.*;
import model.User;

public class LoginController {

    public User login(String username, String password) {

        User user = null;

        try {

            Connection conn = Koneksi.getConnection();

            String sql =
                "SELECT * FROM users WHERE username=? AND password=?";

            PreparedStatement ps =
                conn.prepareStatement(sql);

            ps.setString(1, username);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                user = new User();

                user.setIdUser(rs.getInt("id_user"));
                user.setNama(rs.getString("nama"));
                user.setUsername(rs.getString("username"));
                user.setRole(rs.getString("role"));

            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return user;
    }
}