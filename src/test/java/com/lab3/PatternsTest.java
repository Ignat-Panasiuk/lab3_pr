package com.lab3;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.lab3.builder.DesktopBuilder;
import com.lab3.builder.DeviceBuilder;
import com.lab3.builder.DeviceDirector;
import com.lab3.builder.LaptopBuilder;
import com.lab3.builder.TabletBuilder;
import com.lab3.model.Item;
import com.lab3.storage.DatabaseConnection;

import java.nio.file.Path;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class PatternsTest {

    private Date parseDate(String dateStr) throws ParseException {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        sdf.setLenient(false);
        return sdf.parse(dateStr);
    }

    @Test
    void tabletBuilderSetsValidFieldsCorrectly() throws ParseException {
        TabletBuilder builder = new TabletBuilder();
        builder.reset();

        Date releaseDate = parseDate("2025-10-15");
        builder.buildId(1);
        builder.buildType("Планшет");
        builder.buildModel("iPad Air");
        builder.buildPrice(55000.0);
        builder.buildRam(8);
        builder.buildReleaseDate(releaseDate);

        Item tablet = builder.getResult();

        assertNotNull(tablet);
        assertEquals(1, tablet.getId());
        assertEquals("Планшет", tablet.getDeviceType());
        assertEquals("iPad Air", tablet.getModel());
        assertEquals("iPad Air", tablet.getModelName());
        assertEquals(55000.0, tablet.getPrice(), 0.001);
        assertEquals(8, tablet.getRamSize());
        assertEquals(releaseDate, tablet.getReleaseDate());
        assertTrue(tablet.toString().contains("2025-10-15"));
    }

    @Test
    void tabletBuilderFallsBackOnInvalidPriceBlankTypeAndNullDate() {
        TabletBuilder builder = new TabletBuilder();
        builder.reset();

        builder.buildId(2);
        builder.buildType("   ");
        builder.buildModel("Budget Tab");
        builder.buildPrice(500.0);
        builder.buildRam(4);
        builder.buildReleaseDate(null);

        Item tablet = builder.getResult();

        assertNotNull(tablet);
        assertEquals(2, tablet.getId());
        assertEquals("Планшет", tablet.getDeviceType());
        assertEquals("Budget Tab", tablet.getModelName());
        assertEquals(20000.0, tablet.getPrice(), 0.001);
        assertEquals(4, tablet.getRamSize());
        assertNull(tablet.getReleaseDate());
        assertTrue(tablet.toString().contains("не указана"));
    }

    @Test
    void databaseConnectionReturnsSingleInstance(@TempDir Path tempDir) {
        String tempFile = tempDir.resolve("test_items.txt").toString();

        DatabaseConnection first = DatabaseConnection.getInstance(tempFile);
        DatabaseConnection second = DatabaseConnection.getInstance(tempFile);

        assertNotNull(first);
        assertSame(first, second);
    }

    @Test
    void testConstructDeviceWithDesktopBuilder() throws Exception {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        sdf.setLenient(false);
        Date releaseDate = sdf.parse("2024-03-10");

        DeviceBuilder builder = new DesktopBuilder();
        DeviceDirector director = new DeviceDirector();

        Item item = director.constructDevice(
                builder,
                10,
                "Компьютер",
                "DeskPro Tower 500",
                64990.0,
                16,
                releaseDate
        );

        assertNotNull(item);
        assertEquals(10, item.getId());
        assertEquals("Компьютер", item.getDeviceType());
        assertEquals("DeskPro Tower 500", item.getModelName());
        assertEquals(64990.0, item.getPrice(), 0.001);
        assertEquals(16, item.getRamSize());
        assertEquals(releaseDate, item.getReleaseDate());
    }

    @Test
    void testConstructDeviceResetsPreviousState() throws Exception {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        sdf.setLenient(false);

        DeviceBuilder builder = new LaptopBuilder();
        DeviceDirector director = new DeviceDirector();

        Item first = director.constructDevice(
                builder,
                1,
                "Ноутбук",
                "FirstModel",
                50000.0,
                8,
                sdf.parse("2022-01-15")
        );
        Item second = director.constructDevice(
                builder,
                2,
                "Ноутбук",
                "SecondModel",
                85000.0,
                32,
                sdf.parse("2024-09-22")
        );

        assertEquals(1, first.getId());
        assertEquals("FirstModel", first.getModelName());
        assertEquals(2, second.getId());
        assertEquals("SecondModel", second.getModelName());
        assertEquals(32, second.getRamSize());
    }
}