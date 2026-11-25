package com.lab3.builder;

import java.util.Date;

import com.lab3.model.Item;

public interface DeviceBuilder {
    void reset();
    void buildId(int id);
    void buildType(String deviceType);
    void buildModel(String modelName);
    void buildPrice(double price);
    void buildRam(int ramSize);
    void buildReleaseDate(Date releaseDate);
    Item getResult();
}