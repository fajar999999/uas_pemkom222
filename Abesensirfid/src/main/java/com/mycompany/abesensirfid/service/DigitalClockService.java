package com.mycompany.abesensirfid.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.JLabel;

/**
 * Layanan Jam Digital dengan dukungan Locale dinamis.
 */
public class DigitalClockService {

    private final JLabel targetLabel;
    private final String pattern;
    private final Locale locale; // Tambahkan field locale

    // Constructor sekarang menerima Locale
    public DigitalClockService(JLabel targetLabel, String pattern, Locale locale) {
        this.targetLabel = targetLabel;
        this.pattern = pattern;
        this.locale = locale;
    }

    public Thread getThread() {
        Runnable clockTask = () -> {
            // Gunakan locale yang dikirim dari AttendancePage
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern, locale);
            try {
                while (!Thread.currentThread().isInterrupted()) {
                    LocalDateTime now = LocalDateTime.now();
                    String timeFormatted = now.format(formatter);
                    
                    // Update label di thread utama (Swing) agar aman
                    javax.swing.SwingUtilities.invokeLater(() -> targetLabel.setText(timeFormatted));
                    
                    Thread.sleep(1000);
                }
            } catch (InterruptedException e) {
                System.out.println(Thread.currentThread().getName() + " dihentikan.");
            }
        };

        return new Thread(clockTask);
    }
}