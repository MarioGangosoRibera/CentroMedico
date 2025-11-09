package com.example.clinica.Util;

import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

public class MongoUtil {
    private static final MongoDatabase database = MongoClients.create().getDatabase("CentroMedico");

    public static MongoCollection<Document> getCitasCollection() {
        return database.getCollection("Citas");
    }
}