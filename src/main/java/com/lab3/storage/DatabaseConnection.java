package com.lab3.storage;

import java.util.List;
import java.util.Map;

import com.lab3.model.Item;

public class DatabaseConnection {
    private static DatabaseConnection instance;

    private final String filePath;
    private final Storage storage;

    private DatabaseConnection(String filePath) {
        this.filePath = filePath;
        this.storage = new Storage();
    }

    public static synchronized DatabaseConnection getInstance(String filePath) {
        if (instance == null) {
            instance = new DatabaseConnection(filePath);
        }
        return instance;
    }

    public String getFilePath() {
        return filePath;
    }

    public void load() {
        storage.loadFromFile(filePath);
    }

    public void save() {
        storage.saveToFile(filePath);
    }

    public void addAndSave(Item item) {
        storage.addItem(item);
        storage.saveToFile(filePath);
    }

    public Item removeByIdAndSave(int id) {
        Item removed = storage.removeItemById(id);
        if (removed != null) {
            storage.saveToFile(filePath);
        }
        return removed;
    }

    public void replaceAllAndSave(List<Item> items) {
        storage.replaceAll(items);
        storage.saveToFile(filePath);
    }

    public List<Item> getItems() {
        return storage.getItemList();
    }

    public Map<Integer, Item> getItemMap() {
        return storage.getItemMap();
    }
}