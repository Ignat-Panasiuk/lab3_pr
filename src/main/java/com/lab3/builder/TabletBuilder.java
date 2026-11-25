package com.lab3.builder;

import java.util.Date;

import com.lab3.model.Item;

public class TabletBuilder implements DeviceBuilder {
    private static final double BASE_PRICE = 20000.0;
    private static final double MIN_REALISTIC_PRICE = 3000.0;

    private int id;
    private String deviceType = "Планшет";
    private String modelName;
    private double price = BASE_PRICE;
    private int ramSize;
    private Date releaseDate;

    @Override
    public void reset() {
        this.id = 0;
        this.deviceType = "Планшет";
        this.modelName = "";
        this.price = BASE_PRICE;
        this.ramSize = 8;
        this.releaseDate = null;
    }

    @Override
    public void buildId(int id) {
        this.id = id;
    }

    @Override
    public void buildType(String deviceType) {
        this.deviceType = (deviceType == null || deviceType.isBlank()) ? "Планшет" : deviceType;
    }

    @Override
    public void buildModel(String modelName) {
        this.modelName = modelName;
    }

    @Override
    public void buildPrice(double price) {
        this.price = (price < MIN_REALISTIC_PRICE) ? BASE_PRICE : price;
    }

    @Override
    public void buildRam(int ramSize) {
        this.ramSize = ramSize;
    }

    @Override
    public void buildReleaseDate(Date releaseDate) {
        this.releaseDate = releaseDate;
    }

    @Override
    public Item getResult() {
        return new Item(id, deviceType, modelName, price, ramSize, releaseDate);
    }
}