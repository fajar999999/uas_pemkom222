package com.mycompany.abesensirfid.service;

import com.mycompany.abesensirfid.dao.GenericDAO;
import com.mycompany.abesensirfid.object.LogAbsensi;
import com.mycompany.abesensirfid.util.MongoManager;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import static com.mongodb.client.model.Filters.regex;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Service untuk menjembatani penyimpanan dan penarikan log absensi ke MongoDB
 * Sudah diperbaiki untuk mengatasi Bug Timezone lintas Sistem Operasi.
 *
 * @author ADVAN
 */
public class LogAbsensiService {

    // Inisialisasi DAO untuk koleksi "attendance_logs"
    private final GenericDAO<LogAbsensi> logDAO = new GenericDAO<>("attendance_logs", LogAbsensi.class);

    /**
     * CREATE: Menyimpan log absensi lengkap ke MongoDB
     * Versi Anti-Bug Zona Waktu Lintas OS (Ubuntu & Windows)
     */
    public void simpanLog(String hashedUid, String namaKaryawan, String idKaryawan, String departemen, String statusShift, String status) {
        try {
            // Gunakan collection mentah, BUKAN via logDAO (GenericDAO)
            MongoCollection<Document> logCollection = MongoManager.getDatabase().getCollection("attendance_logs");
            
            // Simpan tanggal sebagai String "yyyy-MM-dd HH:mm:ss"
            // Ini format paling aman yang akan dibaca sama persis di OS manapun
            String timestampStr = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

            Document doc = new Document("_id", UUID.randomUUID().toString())
                                .append("uid_hash", hashedUid)
                                .append("nama_karyawan", namaKaryawan)
                                .append("id_karyawan", idKaryawan)
                                .append("departemen", departemen)
                                .append("status_shift", statusShift)
                                .append("status", status)
                                .append("timestamp", timestampStr); // <-- String murni, kebal timezone!

            logCollection.insertOne(doc);
        } catch(Exception e) {
            System.out.println("Gagal menyimpan log: " + e.getMessage());
        }
    }

    /**
     * READ: Mengambil data log dari database untuk dikembalikan ke tabel GUI
     * Panel
     */
    public List<Object[]> getTabelDataLog(String keyword) {
        List<Object[]> listData = new ArrayList<>();

        try {
            MongoCollection<Document> logCollection = MongoManager.getDatabase().getCollection("attendance_logs");
            Document filter = new Document();

            if (keyword != null && !keyword.isEmpty()) {
                filter = new Document("$or", java.util.Arrays.asList(
                        regex("nama_karyawan", keyword, "i"),
                        regex("id_karyawan", keyword, "i")
                ));
            }

            try (MongoCursor<Document> cursor = logCollection.find(filter)
                    .sort(new Document("timestamp", -1)).iterator()) {

                while (cursor.hasNext()) {
                    Document doc = cursor.next();
                    String waktu = doc.get("timestamp") != null ? doc.get("timestamp").toString() : "-";
                    String uid = doc.getString("uid_hash") != null ? doc.getString("uid_hash") : "-";
                    String idKaryawan = doc.getString("id_karyawan") != null ? doc.getString("id_karyawan") : "-";
                    String nama = doc.getString("nama_karyawan") != null ? doc.getString("nama_karyawan") : "-";
                    String dept = doc.getString("departemen") != null ? doc.getString("departemen") : "-";
                    String status = doc.getString("status") != null ? doc.getString("status") : "Masuk";

                    listData.add(new Object[]{waktu, uid, idKaryawan, nama, dept, status});
                }
            }
        } catch (Exception e) {
            System.out.println("Error menarik data log dari database: " + e.getMessage());
        }

        return listData;
    }

    /**
     * READ: Mengambil daftar nama shift yang tersedia dari collection "shifts"
     * Digunakan untuk mengisi opsi JComboBox di panel rekap UI
     */
    public List<String> getDaftarNamaShift() {
        List<String> shiftNames = new ArrayList<>();
        try {
            MongoCollection<Document> shiftCollection = MongoManager.getDatabase().getCollection("shifts");
            try (MongoCursor<Document> cursor = shiftCollection.find().iterator()) {
                while (cursor.hasNext()) {
                    Document doc = cursor.next();
                    String namaShift = doc.getString("nama_shift");
                    if (namaShift != null && !namaShift.isEmpty()) {
                        shiftNames.add(namaShift);
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Error mengambil daftar shift: " + e.getMessage());
        }
        return shiftNames;
    }

    /**
     * READ: Mengambil data Rekap Absensi berdasarkan Filter Shift tertentu
     */
    public List<Object[]> getRekapDataByShift(String shiftFilter) {
        List<Object[]> listData = new ArrayList<>();
        try {
            MongoCollection<Document> logCollection = MongoManager.getDatabase().getCollection("attendance_logs");
            Document queryFilter = new Document();

            if (shiftFilter != null && !shiftFilter.isEmpty()) {
                List<Document> orFilters = new ArrayList<>();
                orFilters.add(new Document("status_shift", shiftFilter));
                orFilters.add(new Document("shift_kerja", shiftFilter));
                orFilters.add(new Document("shift", shiftFilter));
                queryFilter.put("$or", orFilters);
            }

            try (MongoCursor<Document> cursor = logCollection.find(queryFilter)
                    .sort(new Document("timestamp", -1)).iterator()) {

                while (cursor.hasNext()) {
                    Document doc = cursor.next();
                    String idKaryawan = doc.getString("id_karyawan") != null ? doc.getString("id_karyawan") : "-";
                    String nama = doc.getString("nama_karyawan") != null ? doc.getString("nama_karyawan") : "-";
                    String dept = doc.getString("departemen") != null ? doc.getString("departemen") : "-";

                    String shift = "Umum";
                    if (doc.containsKey("status_shift") && doc.getString("status_shift") != null) {
                        shift = doc.getString("status_shift");
                    } else if (doc.containsKey("shift_kerja") && doc.getString("shift_kerja") != null) {
                        shift = doc.getString("shift_kerja");
                    } else if (doc.containsKey("shift") && doc.getString("shift") != null) {
                        shift = doc.getString("shift");
                    }

                    String waktu = doc.get("timestamp") != null ? doc.get("timestamp").toString() : "-";
                    String status = doc.getString("status") != null ? doc.getString("status") : "Masuk";

                    listData.add(new Object[]{idKaryawan, nama, dept, shift, waktu, status});
                }
            }
        } catch (Exception e) {
            System.out.println("Error memuat rekap shift: " + e.getMessage());
        }
        return listData;
    }
}