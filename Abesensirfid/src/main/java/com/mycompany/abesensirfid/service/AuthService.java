package com.mycompany.abesensirfid.service;

import com.mongodb.client.model.Filters;
import com.mycompany.abesensirfid.dao.GenericDAO;
import com.mycompany.abesensirfid.gui.AdminPage;
import com.mycompany.abesensirfid.gui.LoginPage;
import com.mycompany.abesensirfid.object.User;
import com.mycompany.abesensirfid.util.SecurityUtils;
import java.awt.Frame;
import javax.swing.JOptionPane;
import java.time.LocalDateTime;

/**
 * Service Autentikasi Admin Terpusat MongoDB
 *
 * @author mnish
 */
public class AuthService {

    private final GenericDAO<User> userDAO = new GenericDAO<>("users", User.class);

    /**
     * Login Utama untuk Form LoginPage (Membuka AdminPage)
     */
    public void login(String username, String plainPassword, LoginPage loginPage) {
        String hashedInput = SecurityUtils.getHash(plainPassword, SecurityUtils.SHA_256);
        User user = userDAO.findOne(Filters.and(Filters.eq("username", username), Filters.eq("password", hashedInput)));

        if (user != null) {
            user.setLastLogin(LocalDateTime.now());
            userDAO.update(Filters.eq("username", username), user);

            JOptionPane.showMessageDialog(null, com.mycompany.abesensirfid.service.I18nService.get("msg.welcome") + user.getFullname());
            AdminPage admPage = new AdminPage();
            admPage.setLocationRelativeTo(null);
            admPage.setVisible(true);
            admPage.setExtendedState(Frame.MAXIMIZED_BOTH);
            loginPage.setVisible(false);
        } else {
            JOptionPane.showMessageDialog(null,
                    com.mycompany.abesensirfid.service.I18nService.get("msg.login_failed"),
                    com.mycompany.abesensirfid.service.I18nService.get("msg.login_failed_title"),
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * PERBAIKAN: Validasi Kredensial Internal untuk Panel Security Settings
     * (SHA-256)
     */
    public boolean cekPasswordLama(String username, String plainPasswordLama) {
        String hashedInput = SecurityUtils.getHash(plainPasswordLama, SecurityUtils.SHA_256);

        User user = userDAO.findOne(Filters.and(
                Filters.eq("username", username),
                Filters.eq("password", hashedInput)
        ));

        return user != null;
    }

    /**
     * PERBAIKAN: Update Password Baru ke MongoDB dengan Enkripsi HASH SHA-256
     */
    public boolean updatePassword(String username, String passwordBaruMentah) {
        try {
            org.bson.conversions.Bson filter = Filters.eq("username", username);
            String hashedPasswordBaru = SecurityUtils.getHash(passwordBaruMentah, SecurityUtils.SHA_256);
            org.bson.Document updateDoc = new org.bson.Document("$set", new org.bson.Document("password", hashedPasswordBaru));
            com.mycompany.abesensirfid.util.MongoManager.getDatabase().getCollection("users").updateOne(filter, updateDoc);
            return true;
        } catch (Exception e) {
            // Log error dengan pesan terjemahan[cite: 1]
            System.out.println(com.mycompany.abesensirfid.service.I18nService.get("msg.db_connection_error") + e.getMessage());
            return false;
        }
    }

    public void registerUser(String fullname, String username, String plainPassword) {
        String hashedPassword = SecurityUtils.getHash(plainPassword, SecurityUtils.SHA_256);
        User newUser = new User(fullname, username, hashedPassword, null);
        try {
            userDAO.save(newUser);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Gagal mendaftarkan user: " + e.getMessage());
        }
    }
}
