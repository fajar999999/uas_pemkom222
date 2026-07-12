/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.abesensirfid.service;

/**
 *
 * @author PF3RS
 */

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import static com.mongodb.client.model.Filters.eq;
import com.mycompany.abesensirfid.util.MongoManager;
import org.bson.Document;
import org.bson.types.ObjectId;
import java.util.ArrayList;
import java.util.List;

/**
 * Service Layer untuk pengelolaan CRUD Data Shift Kerja
 * @author PF3RS
 */
public class ShiftService {

    // Model Objek Data Shift yang akan dikirim bolak-balik antara Service dan Panel
    public static class ShiftModel {
        public String id;
        public String namaShift;
        public String jamMulai;
        public String jamSelesai;
        public String hari;

        public ShiftModel(String id, String namaShift, String jamMulai, String jamSelesai, String hari) {
            this.id = id;
            this.namaShift = namaShift;
            this.jamMulai = jamMulai;
            this.jamSelesai = jamSelesai;
            this.hari = hari;
        }
    }

    /**
     * READ: Mengambil semua daftar shift dari database
     */
    public List<ShiftModel> getAllShifts() {
        List<ShiftModel> list = new ArrayList<>();
        try {
            MongoCollection<Document> collection = MongoManager.getDatabase().getCollection("shifts");
            try (MongoCursor<Document> cursor = collection.find().iterator()) {
                while (cursor.hasNext()) {
                    Document doc = cursor.next();
                    list.add(new ShiftModel(
                        doc.getObjectId("_id").toString(), 
                        doc.getString("nama_shift"),
                        doc.getString("jam_mulai"),
                        doc.getString("jam_selesai"),
                        doc.getString("hari")
                    ));
                }
            }
        } catch (Exception e) {
            System.out.println("Error menarik data shift: " + e.getMessage());
        }
        return list;
    }

    /**
     * CREATE: Menyimpan shift baru
     */
    public boolean tambahShift(String nama, String hari, String mulai, String selesai) {
        try {
            MongoCollection<Document> collection = MongoManager.getDatabase().getCollection("shifts");
            Document newShift = new Document("nama_shift", nama)
                                    .append("hari", hari)
                                    .append("jam_mulai", mulai)
                                    .append("jam_selesai", selesai);
            collection.insertOne(newShift);
            return true;
        } catch (Exception e) {
            System.out.println("Error tambah shift: " + e.getMessage());
            return false;
        }
    }

    /**
     * UPDATE: Memperbarui data shift yang ada
     */
    public boolean updateShift(String id, String nama, String hari, String mulai, String selesai) {
        try {
            MongoCollection<Document> collection = MongoManager.getDatabase().getCollection("shifts");
            ObjectId objId = new ObjectId(id);
            Document updateData = new Document("nama_shift", nama)
                                        .append("hari", hari)
                                        .append("jam_mulai", mulai)
                                        .append("jam_selesai", selesai);
            collection.updateOne(eq("_id", objId), new Document("$set", updateData));
            return true;
        } catch (Exception e) {
            System.out.println("Error update shift: " + e.getMessage());
            return false;
        }
    }

    /**
     * DELETE: Menghapus shift dari database
     */
    public boolean hapusShift(String id) {
        try {
            MongoCollection<Document> collection = MongoManager.getDatabase().getCollection("shifts");
            collection.deleteOne(eq("_id", new ObjectId(id)));
            return true;
        } catch (Exception e) {
            System.out.println("Error hapus shift: " + e.getMessage());
            return false;
        }
    }
}