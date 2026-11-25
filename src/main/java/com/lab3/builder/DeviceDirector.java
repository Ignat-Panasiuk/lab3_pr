package com.lab3.builder;

import java.util.Date;

import com.lab3.model.Item;

public class DeviceDirector {
    public Item constructDevice(DeviceBuilder builder,
                                int id,
                                String type,
                                String model,
                                double price,
                                int ram,
                                Date date) {
        builder.reset();
        builder.buildId(id);
        builder.buildType(type);
        builder.buildModel(model);
        builder.buildPrice(price);
        builder.buildRam(ram);
        builder.buildReleaseDate(date);
        return builder.getResult();
    }
}