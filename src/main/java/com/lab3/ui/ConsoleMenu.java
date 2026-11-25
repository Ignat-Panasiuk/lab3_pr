package com.lab3.ui;

import javax.crypto.SecretKey;

import com.lab3.builder.DesktopBuilder;
import com.lab3.builder.DeviceBuilder;
import com.lab3.builder.DeviceDirector;
import com.lab3.builder.LaptopBuilder;
import com.lab3.builder.TabletBuilder;
import com.lab3.io.ArchiveHandler;
import com.lab3.io.EncryptionHandler;
import com.lab3.io.JsonHandler;
import com.lab3.io.XmlDom;
import com.lab3.io.XmlSax;
import com.lab3.model.Item;
import com.lab3.storage.DatabaseConnection;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.*;

public class ConsoleMenu {
    private static final String TXT_FILE = "data.txt";
    private static final String XML_FILE = "data.xml";
    private static final String JSON_FILE = "data.json";
    private static final String ZIP_FILE = "backup.zip";
    private static final String JAR_FILE = "backup.jar";
    private static final String DATE_PATTERN = "yyyy-MM-dd";

    private final DatabaseConnection dbConnection = DatabaseConnection.getInstance(TXT_FILE);
    private final Scanner scanner = new Scanner(System.in);
    private final SecretKey secretKey = EncryptionHandler.generateKey();

    public void start() {
        dbConnection.load();

        int choice = -1;
        do {
            System.out.println("\n=== ФАБРИКА КОМПЬЮТЕРОВ, ПЛАНШЕТОВ И НОУТБУКОВ ===");
            System.out.println("1. Показать все устройства (Iterator)");
            System.out.println("2. Добавить новое устройство (Builder + Director)");
            System.out.println("3. Редактировать устройство по ID (в List, Map и data.txt)");
            System.out.println("4. Удалить устройство по ID (из List, Map и data.txt)");
            System.out.println("5. Сортировать по цене (Comparator / лямбда)");
            System.out.println("6. Сортировать по модели (Comparator / лямбда)");
            System.out.println("7. Сортировать по дате выпуска (Comparator / лямбда)");
            System.out.println("8. XML: сохранить (DOM) / загрузить (SAX или DOM)");
            System.out.println("9. JSON: сохранить / загрузить");
            System.out.println("10. Шифрование (MD5 пароль + AES данные)");
            System.out.println("11. Архивировать data.txt в ZIP");
            System.out.println("12. Перезагрузить данные из data.txt");
            System.out.println("13. Сортировать по оперативке");
            System.out.println("14. Архивировать data.txt в JAR");
            System.out.println("0. Выход");
            System.out.print("Выберите пункт: ");

            String input = scanner.nextLine().trim();
            try {
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: введите целое число от 0 до 14.");
                continue;
            }

            switch (choice) {
                case 1 -> printItemsIterator();
                case 2 -> addItem();
                case 3 -> editItem();
                case 4 -> removeItem();
                case 5 -> sortByPrice();
                case 6 -> sortByModel();
                case 7 -> sortByDate();
                case 8 -> workWithXml();
                case 9 -> workWithJson();
                case 10 -> workWithEncryption();
                case 11 -> archiveTxtFile();
                case 12 -> dbConnection.load();
                case 13 -> sortByRAM();
                case 14 -> jarTxtFile();
                case 0 -> System.out.println("Выход из программы.");
                default -> System.out.println("Неверный выбор. Попробуйте снова.");
            }
        } while (choice != 0);
    }

    private void printItemsIterator() {
        List<Item> list = dbConnection.getItems();
        if (list.isEmpty()) {
            System.out.println("Список устройств пуст.");
            return;
        }
        System.out.println("\n--- Список устройств (всего: " + list.size() + ") ---");
        Iterator<Item> iterator = list.iterator();
        while (iterator.hasNext()) {
            System.out.println(iterator.next());
        }
    }

    private DeviceBuilder resolveBuilderByType(String type) {
        String normalized = type.toLowerCase(Locale.ROOT);
        if (normalized.contains("комп") || normalized.contains("десктоп") || normalized.contains("desktop")) {
            return new DesktopBuilder();
        }
        if (normalized.contains("ноут") || normalized.contains("laptop")) {
            return new LaptopBuilder();
        }
        if (normalized.contains("планш") || normalized.contains("tablet")) {
            return new TabletBuilder();
        }
        throw new IllegalArgumentException("Неизвестный тип устройства: " + type);
    }

    private void addItem() {
        try {
            System.out.print("Введите ID (целое число): ");
            int id = Integer.parseInt(scanner.nextLine().trim());

            System.out.print("Введите тип (Компьютер / Ноутбук / Планшет): ");
            String type = scanner.nextLine().trim();
            if (type.isEmpty()) throw new IllegalArgumentException("Тип не может быть пустым.");

            System.out.print("Введите модель: ");
            String model = scanner.nextLine().trim();
            if (model.isEmpty()) throw new IllegalArgumentException("Модель не может быть пустой.");

            System.out.print("Введите цену (>= 0): ");
            double price = Double.parseDouble(scanner.nextLine().trim().replace(',', '.'));
            if (price < 0) throw new IllegalArgumentException("Цена не может быть отрицательной.");

            System.out.print("Введите объем ОЗУ (ГБ > 0): ");
            int ram = Integer.parseInt(scanner.nextLine().trim());
            if (ram <= 0) throw new IllegalArgumentException("ОЗУ должно быть больше 0.");

            System.out.print("Введите дату выпуска (yyyy-MM-dd): ");
            SimpleDateFormat sdf = new SimpleDateFormat(DATE_PATTERN);
            sdf.setLenient(false);
            Date date = sdf.parse(scanner.nextLine().trim());

DeviceBuilder builder = resolveBuilderByType(type);
DeviceDirector director = new DeviceDirector();
Item newItem = director.constructDevice(builder, id, type, model, price, ram, date);

            dbConnection.addAndSave(newItem);
            System.out.println("Устройство добавлено: " + newItem);
        } catch (Exception e) {
            System.out.println("Ошибка при добавлении: " + e.getMessage());
        }
    }

    private void editItem() {
        try {
            System.out.print("Введите ID устройства для редактирования: ");
            int id = Integer.parseInt(scanner.nextLine().trim());
            Item item = dbConnection.getItemMap().get(id);

            if (item == null) {
                System.out.println("Устройство с ID " + id + " не найдено.");
                return;
            }

            SimpleDateFormat sdf = new SimpleDateFormat(DATE_PATTERN);
            sdf.setLenient(false);

            System.out.println("Текущие данные: " + item);
            System.out.println("(Оставьте поле пустым и нажмите Enter, чтобы не менять)");

            System.out.print("Новый тип [" + item.getDeviceType() + "]: ");
            String type = scanner.nextLine().trim();
            if (!type.isEmpty()) item.setDeviceType(type);

            System.out.print("Новая модель [" + item.getModelName() + "]: ");
            String model = scanner.nextLine().trim();
            if (!model.isEmpty()) item.setModelName(model);

            System.out.print("Новая цена [" + item.getPrice() + "]: ");
            String priceStr = scanner.nextLine().trim().replace(',', '.');
            if (!priceStr.isEmpty()) {
                double newPrice = Double.parseDouble(priceStr);
                if (newPrice < 0) throw new IllegalArgumentException("Цена не может быть отрицательной.");
                item.setPrice(newPrice);
            }

            System.out.print("Новый объем ОЗУ [" + item.getRamSize() + "]: ");
            String ramStr = scanner.nextLine().trim();
            if (!ramStr.isEmpty()) {
                int newRam = Integer.parseInt(ramStr);
                if (newRam <= 0) throw new IllegalArgumentException("ОЗУ должно быть больше 0.");
                item.setRamSize(newRam);
            }

            String currentDate = item.getReleaseDate() != null ? sdf.format(item.getReleaseDate()) : "не указана";
            System.out.print("Новая дата (yyyy-MM-dd) [" + currentDate + "]: ");
            String dateStr = scanner.nextLine().trim();
            if (!dateStr.isEmpty()) {
                item.setReleaseDate(sdf.parse(dateStr));
            }

            dbConnection.save();
            System.out.println("Устройство обновлено: " + item);
        } catch (Exception e) {
            System.out.println("Ошибка при редактировании: " + e.getMessage());
        }
    }

    private void removeItem() {
        try {
            System.out.print("Введите ID для удаления: ");
            int id = Integer.parseInt(scanner.nextLine().trim());
            Item removed = dbConnection.removeByIdAndSave(id);
            if (removed != null) {
                System.out.println("Удалено: " + removed);
            } else {
                System.out.println("Устройство с ID " + id + " не найдено.");
            }
        } catch (Exception e) {
            System.out.println("Ошибка ввода ID: " + e.getMessage());
        }
    }

    private void sortByPrice() {
        dbConnection.getItems().sort((a, b) -> Double.compare(a.getPrice(), b.getPrice()));
        System.out.println("Отсортировано по цене!");
        printItemsIterator();
    }

    private void sortByRAM() {
        dbConnection.getItems().sort(Comparator.comparingInt(Item::getRamSize));
        System.out.println("Отсортировано по RAM!");
        printItemsIterator();
    }

    private void sortByModel() {
        dbConnection.getItems().sort(Comparator.comparing(Item::getModelName, String.CASE_INSENSITIVE_ORDER));
        System.out.println("Отсортировано по названию модели!");
        printItemsIterator();
    }

    private void sortByDate() {
        dbConnection.getItems().sort(
                Comparator.comparing(Item::getReleaseDate, Comparator.nullsLast(Comparator.naturalOrder()))
        );
        System.out.println("Отсортировано по дате выпуска!");
        printItemsIterator();
    }

    private void workWithXml() {
        System.out.println("1. Сохранить текущий список в XML (DOM)");
        System.out.println("2. Загрузить из XML (SAX-парсер)");
        System.out.println("3. Загрузить из XML (DOM-парсер)");
        System.out.print("Выберите действие: ");
        String action = scanner.nextLine().trim();

        switch (action) {
            case "1" -> XmlDom.saveToFile(dbConnection.getItems(), XML_FILE);
            case "2" -> {
                List<Item> items = XmlSax.readFromFile(XML_FILE);
                if (!items.isEmpty()) {
                    dbConnection.replaceAllAndSave(items);
                }
            }
            case "3" -> {
                List<Item> items = XmlDom.readFromFile(XML_FILE);
                if (!items.isEmpty()) {
                    dbConnection.replaceAllAndSave(items);
                }
            }
            default -> System.out.println("Неверный выбор.");
        }
    }

    private void workWithJson() {
        System.out.println("1. Сохранить текущий список в JSON");
        System.out.println("2. Загрузить список из JSON");
        System.out.print("Выберите действие: ");
        String action = scanner.nextLine().trim();

        if ("1".equals(action)) {
            JsonHandler.saveToFile(dbConnection.getItems(), JSON_FILE);
        } else if ("2".equals(action)) {
            List<Item> loaded = JsonHandler.readFromFile(JSON_FILE);
            if (!loaded.isEmpty()) {
                dbConnection.replaceAllAndSave(loaded);
            }
        } else {
            System.out.println("Неверный выбор.");
        }
    }

    private void workWithEncryption() {
        System.out.print("Введите пароль для MD5-хеширования: ");
        String pass = scanner.nextLine();
        System.out.println("MD5 хеш пароля: " + EncryptionHandler.hashPassword(pass));

        List<Item> items = dbConnection.getItems();
        String sample;
        if (!items.isEmpty()) {
            sample = items.get(0).toString();
            System.out.println("Шифруем первое устройство из списка:");
        } else {
            System.out.print("Список пуст. Введите строку для AES-шифрования: ");
            sample = scanner.nextLine();
        }

        String encrypted = EncryptionHandler.encrypt(sample, secretKey);
        String decrypted = EncryptionHandler.decrypt(encrypted, secretKey);
        System.out.println("Исходник:    " + sample);
        System.out.println("Зашифровано: " + encrypted);
        System.out.println("Расшифровано:" + decrypted);
    }

    private void archiveTxtFile() {
        File txt = new File(TXT_FILE);
        if (!txt.exists()) {
            System.out.println("Файл " + TXT_FILE + " ещё не создан. Сначала добавьте хотя бы одно устройство.");
            return;
        }
        ArchiveHandler.zipFile(TXT_FILE, ZIP_FILE);
    }

    private void jarTxtFile() {
        File txt = new File(TXT_FILE);
        if (!txt.exists()) {
            System.out.println("Файл " + TXT_FILE + " ещё не создан. Сначала добавьте хотя бы одно устройство.");
            return;
        }
        ArchiveHandler.jarFile(TXT_FILE, JAR_FILE);
    }
}