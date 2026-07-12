/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.abesensirfid.palette;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JToggleButton;

/**
 *
 * @author mnish
 */
public class SlidingStatusToggle extends JToggleButton {

    // Tema warna dark-mode disesuaikan dengan Bootstrap modern
    private final Color COLOR_BG = new Color(39, 45, 54);            // Background wadah abu-abu gelap
    private final Color COLOR_SLIDER_MASUK = new Color(25, 135, 84);    // Slider Hijau (Masuk - Kiri)
    private final Color COLOR_SLIDER_PULANG = new Color(220, 53, 69);   // Slider Merah (Pulang - Kanan)

    private final int cornerRadius = 24; // Membuat bentuk kapsul/pil yang halus

    public SlidingStatusToggle() {
        super();

        // Matikan render bawaan agar tidak merusak custom painting kita
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);

        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setFont(new Font("SansSerif", Font.BOLD, 14));

        // Memicu gambar ulang (repaint) setiap kali status tombol berubah klik
        addActionListener(e -> repaint());
    }

    /**
     * Mengubah status toggle berdasarkan variabel String ("Masuk" / "Pulang")
     * Biasanya dipanggil saat inisialisasi / muat ulang halaman.
     * @param status
     */
    public void setStatusByString(String status) {
        if ("Pulang".equalsIgnoreCase(status)) {
            this.setSelected(true);  // Geser ke Kanan (Pulang)
        } else {
            this.setSelected(false); // Geser ke Kiri (Masuk)
        }
        repaint(); // Gambar ulang posisi slider
    }

    /**
     * Mengambil status saat ini dalam bentuk String
     * @return 
     */
    public String getStatusString() {
        return isSelected() ? "Pulang" : "Masuk";
    }

    // ... (Bagian atas kelas tetap sama) ...

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int margin = 5;
        int sliderWidth = (w / 2) - margin;
        int sliderHeight = h - (margin * 2);

        boolean isPulangActive = isSelected();

        g2.setColor(COLOR_BG);
        g2.fillRoundRect(0, 0, w, h, cornerRadius, cornerRadius);

        int sliderX = isPulangActive ? (w / 2) : margin;
        g2.setColor(isPulangActive ? COLOR_SLIDER_PULANG : COLOR_SLIDER_MASUK);
        g2.fillRoundRect(sliderX, margin, sliderWidth, sliderHeight, cornerRadius - 6, cornerRadius - 6);

        // --- BAGIAN YANG DIUBAH: Mengambil teks dari I18nService ---
        String textLeft = com.mycompany.abesensirfid.service.I18nService.get("status.masuk");
        String textRight = com.mycompany.abesensirfid.service.I18nService.get("status.pulang");

        FontMetrics fm = g2.getFontMetrics();
        int textY = (h / 2) + (fm.getAscent() / 2) - 2;

        int textLeftX = (w / 4) - (fm.stringWidth(textLeft) / 2);
        g2.setColor(!isPulangActive ? Color.WHITE : new Color(130, 135, 145));
        g2.drawString(textLeft, textLeftX, textY);

        int textRightX = ((w / 4) * 3) - (fm.stringWidth(textRight) / 2);
        g2.setColor(isPulangActive ? Color.WHITE : new Color(130, 135, 145));
        g2.drawString(textRight, textRightX, textY);

        g2.dispose();
    }
    
    // Tambahkan method ini agar UI ter-refresh saat bahasa berubah
    public void refreshUI() {
        repaint();
    }
}
