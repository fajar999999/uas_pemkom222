/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.abesensirfid.service;

import com.mongodb.client.model.Filters;
import com.mycompany.abesensirfid.dao.GenericDAO;
import com.mycompany.abesensirfid.gui.panel.KaryawanPanel;
import com.mycompany.abesensirfid.object.Karyawan;
import com.mycompany.abesensirfid.util.EncryptionUtils;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import org.bson.conversions.Bson;

/**
 * Service Layer Pengelolaan Logika CRUD Entitas Karyawan - I18n Ready
 * @author mnish
 */
public class KaryawanService {

    private final GenericDAO<Karyawan> DAO;

    public KaryawanService() {
        this.DAO = new GenericDAO<>("karyawan", Karyawan.class);
    }

    public void tambahKaryawan(Karyawan karyawanBaru) {
        DAO.save(karyawanBaru); 
    }

    public void tambahKaryawan(String uidRfid, String idKaryawan, String namaLengkap, String departemen) {
        Karyawan karyawanBaru = new Karyawan(uidRfid, idKaryawan, namaLengkap, departemen);
        DAO.save(karyawanBaru); 
    }

    public void tampilkanDaftarKaryawan() {
        List<Karyawan> daftar = DAO.findAll();
        System.out.println("--- Daftar Karyawan ---");
        for (Karyawan k : daftar) {
            System.out.println(k.toString()); 
        }
    }

    /**
     * 2. READ (GUI Render): Fungsi untuk mengambil data dan merender komponen Card ke Grid Panel UI
     */
    public void tampilKaryawan(JPanel panelTarget, String key) {
        List<Karyawan> daftarKaryawan;
        if (key.isEmpty()) {
            daftarKaryawan = DAO.findAll();
        } else {
            daftarKaryawan = cariKaryawan(key);
        }
        
        panelTarget.removeAll();
        panelTarget.setLayout(new BorderLayout());
        panelTarget.setBackground(new Color(68, 114, 196));

        JPanel gridPanel = new JPanel(new GridLayout(0, 3, 10, 10));
        gridPanel.setOpaque(false); 
        gridPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10)); 

        try {
            for (Karyawan k : daftarKaryawan) {
                JPanel cardPanel = new JPanel(new GridLayout(4, 1, 0, 0));
                cardPanel.setBackground(new Color(237, 125, 49)); 

                cardPanel.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Color.MAGENTA, 1, true),
                        BorderFactory.createEmptyBorder(15, 15, 15, 15)
                ));

                // ➔ TERJEMAHAN: Label Nama
                JLabel lblNama = new JLabel(com.mycompany.abesensirfid.service.I18nService.get("emp.name") + ": " + k.getNamaLengkap());
                lblNama.setForeground(Color.WHITE);

                // ➔ TERJEMAHAN: Label ID Karyawan
                String plainId = EncryptionUtils.decrypt(k.getIdKaryawan());
                JLabel lblIDK = new JLabel(com.mycompany.abesensirfid.service.I18nService.get("emp.id") + ": " + plainId); 
                lblIDK.setForeground(Color.WHITE);

                // ➔ TERJEMAHAN: Label Departemen
                JLabel lblDept = new JLabel(com.mycompany.abesensirfid.service.I18nService.get("emp.dept") + ": " + k.getDepartemen());
                lblDept.setForeground(Color.WHITE);

                JPanel controlPanel = new JPanel(new GridLayout(1, 2, 20, 15));
                controlPanel.setBackground(new Color(237, 125, 49));

                // ➔ TERJEMAHAN: Tombol Edit
                JButton tombolEdit = new JButton(com.mycompany.abesensirfid.service.I18nService.get("btn.edit"));
                tombolEdit.setBackground(Color.ORANGE);
                tombolEdit.setCursor(new Cursor(Cursor.HAND_CURSOR));
                
                tombolEdit.addActionListener((ActionEvent e) -> {
                    KaryawanPanel panelForm = (KaryawanPanel) javax.swing.SwingUtilities.getAncestorOfClass(
                            KaryawanPanel.class, panelTarget
                    );
                    if (panelForm != null) {
                        panelForm.siapkanModeEdit(k, plainId);
                    }
                });

                // ➔ TERJEMAHAN: Tombol Delete
                JButton tombolDelete = new JButton(com.mycompany.abesensirfid.service.I18nService.get("btn.delete"));
                tombolDelete.setBackground(Color.RED);
                tombolDelete.setForeground(Color.WHITE);
                tombolDelete.setCursor(new Cursor(Cursor.HAND_CURSOR));
                tombolDelete.addActionListener((ActionEvent e) -> {
                    // Translate opsi pop-up juga
                    Object[] options = {com.mycompany.abesensirfid.service.I18nService.get("btn.delete"), com.mycompany.abesensirfid.service.I18nService.get("btn.cancel")};
                    int choice = JOptionPane.showOptionDialog(
                            null, 
                            "Hapus data / Delete data: " + k.getNamaLengkap() + "?", 
                            "Konfirmasi / Confirmation", 
                            JOptionPane.YES_NO_OPTION, 
                            JOptionPane.QUESTION_MESSAGE, 
                            null, 
                            options, 
                            options[1] 
                    );

                    if (choice == JOptionPane.YES_OPTION) {
                        hapusKaryawan(k.getIdKaryawan());
                    }
                });

                controlPanel.add(tombolEdit);
                controlPanel.add(tombolDelete);

                cardPanel.add(lblNama);
                cardPanel.add(lblIDK);
                cardPanel.add(lblDept);
                cardPanel.add(controlPanel);

                gridPanel.add(cardPanel);
            }

            panelTarget.add(gridPanel, BorderLayout.NORTH);
            panelTarget.revalidate();
            panelTarget.repaint();
        } catch (Exception e) {
            System.out.println("Error rendering cards: " + e.getMessage());
        }
    }

    public List<Karyawan> cariKaryawan(String key) {
        List<Bson> filters = new ArrayList<>();
        for (Field field : Karyawan.class.getDeclaredFields()) {
            if (field.getName().equals("uidRfid")) {
                continue;
            }
            filters.add(Filters.regex(field.getName(), key, "i"));
        }
        return DAO.findMany(Filters.or(filters));
    }
    
    public Karyawan findByUid(String hashedUid) {
        Bson filter = Filters.eq("uidRfid", hashedUid);
        return DAO.findOne(filter);
    }

    public void updateKaryawan(Karyawan newK) {
        Bson filter = Filters.eq("uidRfid", newK.getUidRfid());
        Karyawan k = DAO.findOne(filter);
        if (k != null) {
            DAO.update(filter, newK);
            KaryawanPanel.showData("");
            JOptionPane.showMessageDialog(null, "Data berhasil diperbarui / Data successfully updated!", "Info", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(null, "Gagal memperbarui / Update failed!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void hapusKaryawan(String idK) {
        Bson filter = Filters.eq("idKaryawan", idK);
        DAO.delete(filter); 
        KaryawanPanel.showData("");
    }

    public long getTotalKaryawan() {
        if (DAO != null) {
            return DAO.findAll().size(); 
        }
        return 0;
    }
    
    public java.util.List<Object[]> getTabelPlottingKaryawan(String namaShiftAktif) {
        java.util.List<Object[]> listData = new java.util.ArrayList<>();
        try {
            com.mongodb.client.MongoCollection<org.bson.Document> karyawanCollection = 
                com.mycompany.abesensirfid.util.MongoManager.getDatabase().getCollection("karyawan");
                
            try (com.mongodb.client.MongoCursor<org.bson.Document> cursor = karyawanCollection.find().iterator()) {
                while (cursor.hasNext()) {
                    org.bson.Document doc = cursor.next();

                    String plainId = "-";
                    if (doc.containsKey("idKaryawan")) {
                        plainId = com.mycompany.abesensirfid.util.EncryptionUtils.decrypt(doc.getString("idKaryawan"));
                    }

                    String shiftSaatIni = doc.getString("shift");
                    boolean isAlreadyInThisShift = (shiftSaatIni != null && shiftSaatIni.equals(namaShiftAktif));

                    listData.add(new Object[]{
                        plainId,
                        doc.getString("namaLengkap"),
                        doc.getString("departemen"),
                        isAlreadyInThisShift
                    });
                }
            }
        } catch (Exception e) {
            System.out.println("Error memuat karyawan ke tabel plot: " + e.getMessage());
        }
        return listData;
    }

    public int simpanPlottingShift(String namaShiftAktif, javax.swing.table.DefaultTableModel tableModel) {
        int counterPlot = 0;
        try {
            com.mongodb.client.MongoCollection<org.bson.Document> karyawanCollection = 
                com.mycompany.abesensirfid.util.MongoManager.getDatabase().getCollection("karyawan");

            for (int i = 0; i < tableModel.getRowCount(); i++) {
                Boolean isChecked = (Boolean) tableModel.getValueAt(i, 3);
                String idKaryawanStr = tableModel.getValueAt(i, 0).toString();
                String encryptedId = com.mycompany.abesensirfid.util.EncryptionUtils.encrypt(idKaryawanStr);

                if (isChecked != null && isChecked) {
                    karyawanCollection.updateOne(
                            com.mongodb.client.model.Filters.eq("idKaryawan", encryptedId),
                            new org.bson.Document("$set", new org.bson.Document("shift", namaShiftAktif))
                    );
                    counterPlot++;
                } else {
                    org.bson.Document docKaryawan = karyawanCollection.find(com.mongodb.client.model.Filters.eq("idKaryawan", encryptedId)).first();
                    if (docKaryawan != null && namaShiftAktif.equals(docKaryawan.getString("shift"))) {
                        karyawanCollection.updateOne(
                                com.mongodb.client.model.Filters.eq("idKaryawan", encryptedId),
                                new org.bson.Document("$unset", new org.bson.Document("shift", ""))
                        );
                    }
                }
            }
            return counterPlot;
        } catch (Exception e) {
            System.out.println("Gagal memproses plotting data: " + e.getMessage());
            return -1;
        }
    }
}