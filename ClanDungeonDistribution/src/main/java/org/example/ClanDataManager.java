package org.example;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.*;

public class ClanDataManager {
    private ClanData data;
    private static final String DATA_FILE = "clan_data.json";

    public ClanDataManager() {
        data = new ClanData();
    }

    public void loadData() {
        File file = new File(DATA_FILE);
        if (file.exists()) {
            try (FileReader reader = new FileReader(file)) {
                Gson gson = new Gson();
                data = gson.fromJson(reader, ClanData.class);
                if (data == null) data = new ClanData();
            } catch (IOException e) {
                data = new ClanData();
            }
        }
    }

    public void saveData() {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        try (FileWriter writer = new FileWriter(DATA_FILE)) {
            gson.toJson(data, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public ClanData getData() { return data; }
}