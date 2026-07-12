package com.mycompany.abesensirfid.gui.panel;

import com.mycompany.abesensirfid.gui.AdminPage;
import com.mycompany.abesensirfid.gui.AttendancePage;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Frame;
import java.util.HashMap;
import java.util.Map;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

/**
 * Komponen Sidebar Navigasi Utama Aplikasi - I18n Ready
 *
 * @author ADVAN
 */
public class SidebarMainMenu extends JPanel implements com.mycompany.abesensirfid.service.I18nService.I18nChangeListener {

    // Palet Warna Kustom Tema Coffee Shop (Warm & Cozy)
    private final Color SIDEBAR_BG = new Color(44, 34, 30);
    private final Color MENU_BG = new Color(62, 49, 43);
    private final Color SUBMENU_BG = new Color(34, 25, 21);
    private final Color HOVER_BG = new Color(141, 110, 99);
    private final Color ACTIVE_BG = new Color(109, 76, 65);
    private final Color TEXT_COLOR = new Color(245, 245, 220);

    private JButton activeButton = null;

    // ➔ RAHASIA I18N: Menyimpan tombol dan kunci kamusnya agar bisa di-translate otomatis
    private final Map<JButton, String> translatableButtons = new HashMap<>();

    public SidebarMainMenu() {
        this.setPreferredSize(new Dimension(260, 0));
        this.setBackground(SIDEBAR_BG);
        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        // ➔ Daftarkan ke mesin bahasa
        com.mycompany.abesensirfid.service.I18nService.registerListener(this);

        // 0. HALAMAN UTAMA
        this.add(createAccordion("menu.main", new String[]{"menu.dashboard"}));

        // 1. DATA MASTER
        this.add(createAccordion("menu.master", new String[]{"menu.employee", "menu.shift"}));

        // 2. KEHADIRAN & SHIFT
        this.add(createAccordion("menu.attendance", new String[]{"menu.kiosk", "menu.log", "menu.summary"}));

        // 3. SETTINGS
        this.add(createAccordion("menu.settings", new String[]{"menu.general", "menu.security"}));

        this.add(Box.createVerticalGlue());

        // ➔ Langsung ubah teksnya sesuai bahasa terakhir yang tersimpan saat aplikasi dibuka
        onLanguageChanged();

        SwingUtilities.invokeLater(() -> {
            showPage(new AdminPanel());
        });
    }

    /**
     * FUNGSI TERJEMAHAN OTOMATIS
     */
    @Override
    public void onLanguageChanged() {
        for (Map.Entry<JButton, String> entry : translatableButtons.entrySet()) {
            entry.getKey().setText(com.mycompany.abesensirfid.service.I18nService.get(entry.getValue()));
        }
    }

    private JPanel createAccordion(String titleKey, String[] menuKeys) {
        JPanel container = new JPanel();
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
        container.setBackground(SIDEBAR_BG);

        // HEADER BUTTON
        JButton header = new JButton();
        translatableButtons.put(header, titleKey); // Simpan tombol ini ke memori translator
        header.setFocusPainted(false);
        header.setBackground(MENU_BG);
        header.setForeground(TEXT_COLOR);
        header.setBorder(new EmptyBorder(15, 15, 15, 15));
        header.setHorizontalAlignment(SwingConstants.LEFT);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        header.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // BODY PANEL
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(SIDEBAR_BG);

        for (String key : menuKeys) {
            JButton btn = new JButton();
            translatableButtons.put(btn, key); // Simpan tombol submenu ini

            btn.setFocusPainted(false);
            btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
            btn.setBackground(SUBMENU_BG);
            btn.setForeground(TEXT_COLOR);
            btn.setBorder(new EmptyBorder(10, 20, 10, 10));
            btn.setHorizontalAlignment(SwingConstants.LEFT);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

            btn.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseEntered(java.awt.event.MouseEvent evt) {
                    if (activeButton != btn) {
                        btn.setBackground(HOVER_BG);
                    }
                }

                @Override
                public void mouseExited(java.awt.event.MouseEvent evt) {
                    if (activeButton != btn) {
                        btn.setBackground(SUBMENU_BG);
                    }
                }
            });

            // ➔ SEKARANG TOMBOL DITEKAN BERDASARKAN KUNCI (KEY), BUKAN TEKS
            btn.addActionListener(e -> {
                switch (key) {
                    case "menu.dashboard":
                        showPage(new AdminPanel());
                        break;
                    case "menu.employee":
                        showPage(new KaryawanPanel());
                        break;
                    case "menu.log":
                        showPage(new LogKehadiranPanel());
                        break;
                    case "menu.kiosk":
                        showPage(new AttendancePage());
                        break;
                    case "menu.security":
                        showPage(new SettingsSecurity());
                        break;
                    case "menu.shift":
                        showPage(new ShiftJadwalPanel());
                        break;
                    case "menu.summary":
                        showPage(new RekapShiftPanel());
                        break;
                    case "menu.general":
                        showPage(new SettingsGeneral());
                        break;
                    default:
                        showPage(null);
                        break;
                }

                if (activeButton != null) {
                    activeButton.setBackground(SUBMENU_BG);
                }
                activeButton = btn;
                btn.setBackground(ACTIVE_BG);
            });

            body.add(btn);
        }

        if (!titleKey.equals("menu.main")) {
            body.setVisible(false);
        }

        header.addActionListener(e -> {
            body.setVisible(!body.isVisible());
            container.revalidate();
            container.repaint();
        });

        container.add(header);
        container.add(body);

        return container;
    }

    private void showPage(Component comp) {
        if (comp == null) {
            return;
        }

        if (comp instanceof JPanel) {
            JPanel pnl = (JPanel) comp;
            AdminPage.appContentPane.removeAll();
            AdminPage.appContentPane.add(pnl, BorderLayout.CENTER);

            AdminPage.appContentPane.revalidate();
            AdminPage.appContentPane.repaint();
        } else if (comp instanceof JFrame) {
            JFrame frm = (JFrame) comp;
            JFrame mainFrame = (JFrame) SwingUtilities.getWindowAncestor(SidebarMainMenu.this);
            if (mainFrame != null) {
                mainFrame.dispose();
            }

            frm.setExtendedState(Frame.MAXIMIZED_BOTH);
            frm.setVisible(true);
        }
    }
}
