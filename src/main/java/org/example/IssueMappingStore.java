package org.example;

import org.json.JSONObject;
import java.io.*;
import java.nio.file.*;
import java.util.HashMap;
import java.util.Map;

public class IssueMappingStore {
    private final Path filePath = Paths.get("issue_mapping_store.json");
    private final Map<Integer, String> mapping = new HashMap<>();

    public IssueMappingStore() {
        load();
    }

    public void put(int githubNumber, String ytId) {
        mapping.put(githubNumber, ytId);
        save();
    }

    public String get(int githubNumber) {
        return mapping.get(githubNumber);
    }

    public boolean contains(int githubNumber) {
        return mapping.containsKey(githubNumber);
    }

    private void load() {
        if (Files.exists(filePath)) {
            try {
                String content = Files.readString(filePath);
                JSONObject obj = new JSONObject(content);
                for (String key : obj.keySet()) {
                    mapping.put(Integer.parseInt(key), obj.getString(key));
                }
            } catch (Exception ignored) {}
        }
    }

    private void save() {
        JSONObject obj = new JSONObject();
        for (var entry : mapping.entrySet()) {
            obj.put(String.valueOf(entry.getKey()), entry.getValue());
        }
        try {
            Files.writeString(filePath, obj.toString(2));
        } catch (IOException ignored) {}
    }
}
