package com.mycompany.abesensirfid.palette;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JToggleButton;

/**
 * Custom 3-Way Slider Toggle untuk Pilihan Bahasa (Independen & Clean)
 * @author Panji
 */
public class SlidingLanguageToggle extends JToggleButton {

    // Tema warna disesuaikan dengan UI Coffee Shop Abang
    private final Color COLOR_BG = new Color(62, 49, 43);             // Cokelat Gelap (Warna Wadah)
    private final Color COLOR_SLIDER_ACTIVE = new Color(211, 84, 0);  // Oranye/Emas Hangat (Slider Aktif)
    
    private final int cornerRadius = 24; // Bentuk kapsul/pil halus
    
    // Indeks Bahasa: 0 = Indonesia, 1 = Inggris, 2 = Malaysia
    private int selectedLanguageIndex = 0; 
    
    private final String[] languages = {"Indonesia", "Inggris", "Français"};
    private final String[] langcodes = {"id", "en", "fr"};

    public SlidingLanguageToggle() {
        super();

        // Matikan render bawaan Swing agar bisa digambar manual
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Menggunakan font kebangsaan aplikasi Abang
        setFont(new Font("Century Gothic", Font.BOLD, 12)); 

        // Logika klik mandiri (Hanya mengubah tampilan dan menyimpan variabel dalam tombol ini saja)
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                int width = getWidth();
                int sectionWidth = width / 3;
                int clickX = e.getX();

                // Tentukan indeks berdasarkan koordinat klik X
                if (clickX < sectionWidth) {
                    selectedLanguageIndex = 0;
                } else if (clickX < sectionWidth * 2) {
                    selectedLanguageIndex = 1;
                } else {
                    selectedLanguageIndex = 2;
                }
                
                repaint(); // Gambar ulang slider ke posisi baru
            }
        });
    }

    // --- GETTER & SETTER ---

    public int getSelectedLanguageIndex() {
        return selectedLanguageIndex;
    }

    public void setSelectedLanguageIndexByString(String lang) {
        switch (lang) {
            case "id": this.selectedLanguageIndex = 0; break;
            case "en": this.selectedLanguageIndex = 1; break;
            case "fr": this.selectedLanguageIndex = 2; break;
            default: this.selectedLanguageIndex = 0; break;
        }
        repaint();
    }

    public String getSelectedLanguageString() {
        return langcodes[selectedLanguageIndex];
    }

    // --- RENDER GRAFIS KUSTOM ---

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();

        // Mengaktifkan anti-aliasing agar lengkungan tidak bergerigi (pixelated)
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int margin = 5; 
        
        // Lebar slider dibagi 3 bagian dikurangi margin
        int sliderWidth = (w / 3) - (margin + (margin / 3));
        int sliderHeight = h - (margin * 2);

        // 1. GAMBAR BACKGROUND WADAH
        g2.setColor(COLOR_BG);
        g2.fillRoundRect(0, 0, w, h, cornerRadius, cornerRadius);

        // 2. KALKULASI & GAMBAR SLIDER BERGESER
        int sliderX = margin + (selectedLanguageIndex * (w / 3));
        if (selectedLanguageIndex == 1) sliderX += 2;
        if (selectedLanguageIndex == 2) sliderX = w - sliderWidth - margin;

        g2.setColor(COLOR_SLIDER_ACTIVE);
        g2.fillRoundRect(sliderX, margin, sliderWidth, sliderHeight, cornerRadius - 6, cornerRadius - 6);

        // 3. TATA LETAK TEKS 3 KOLOM
        FontMetrics fm = g2.getFontMetrics();
        int textY = (h / 2) + (fm.getAscent() / 2) - 2;

        for (int i = 0; i < languages.length; i++) {
            String text = languages[i];
            int targetCenterX = (w / 6) + (i * (w / 3));
            int textX = targetCenterX - (fm.stringWidth(text) / 2);

            // Jika teks tersorot slider, warnai putih. Jika tidak, warnai krem redup.
            if (i == selectedLanguageIndex) {
                g2.setColor(Color.WHITE);
            } else {
                g2.setColor(new Color(200, 190, 180)); 
            }
            
            g2.drawString(text, textX, textY);
        }

        g2.dispose();
    }
}