import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Клас "Фургон", що містить вантаж кави (масив/список об'єктів).
 * Керує завантаженням, сортуванням та пошуком товарів.
 */
public class Van {

    // Використовуємо List<Coffee> замість масиву Coffee[] для гнучкості
    private List<Coffee> load;
    private final double maxVolumeM3;
    private final double maxValueUah;
    private double currentVolumeM3;
    private double currentValueUah;

    /**
     * Створює новий фургон з заданими обмеженнями.
     *
     * @param maxVolumeM3 Максимальний обсяг вантажу в м^3
     * @param maxValueUah Максимальна вартість вантажу в грн
     * @throws IllegalArgumentException якщо обмеження <= 0
     */
    public Van(double maxVolumeM3, double maxValueUah) {
        if (maxVolumeM3 <= 0 || maxValueUah <= 0) {
            throw new IllegalArgumentException("Максимальний обсяг та вартість фургону повинні бути > 0");
        }
        this.maxVolumeM3 = maxVolumeM3;
        this.maxValueUah = maxValueUah;
        this.load = new ArrayList<>();
        this.currentVolumeM3 = 0;
        this.currentValueUah = 0;
    }

    /**
     * Додає один товар (каву) до фургону.
     * Цей метод є публічним для можливості ручного додавання,
     * але в основному використовується методом loadVan.
     *
     * @param coffee Об'єкт кави для додавання
     * @throws VanCapacityException якщо додавання товару перевищить ліміти (обсяг або вартість)
     * @throws NullPointerException якщо переданий об'єкт coffee є null
     */
    public void addCoffee(Coffee coffee) throws VanCapacityException {
        // Обробка винятку, якщо намагаємось додати null
        Objects.requireNonNull(coffee, "Неможливо додати null-об'єкт кави до фургону");

        // Перевірка обмеження за обсягом
        if (currentVolumeM3 + coffee.getTotalVolumeM3() > maxVolumeM3) {
            throw new VanCapacityException(String.format(
                "Перевищено ліміт обсягу! (%.4f + %.4f > %.4f). Неможливо додати: %s",
                currentVolumeM3, coffee.getTotalVolumeM3(), maxVolumeM3, coffee.getName()
            ));
        }
        
        // Перевірка обмеження за вартістю
        if (currentValueUah + coffee.getPriceUah() > maxValueUah) {
            throw new VanCapacityException(String.format(
                "Перевищено ліміт вартості! (%.2f + %.2f > %.2f). Неможливо додати: %s",
                currentValueUah, coffee.getPriceUah(), maxValueUah, coffee.getName()
            ));
        }

        // Якщо всі перевірки пройдено
        this.load.add(coffee);
        this.currentVolumeM3 += coffee.getTotalVolumeM3();
        this.currentValueUah += coffee.getPriceUah();
        System.out.println("-> Додано: " + coffee.getName());
    }

    /**
     * Завантажує фургон зі списку доступних товарів (склад).
     * Додає товари послідовно, доки не спрацює одне з обмежень.
     * Обробляє VanCapacityException всередині, щоб продовжити
     * пробувати інші товари, які ще можуть вміститися.
     *
     * @param availableStock Список товарів, доступних для завантаження
     */
    public void loadVan(List<Coffee> availableStock) {
        if (availableStock == null || availableStock.isEmpty()) {
            System.out.println("Список товарів для завантаження порожній.");
            return;
        }
        
        System.out.println("--- Початок завантаження ---");
        for (Coffee item : availableStock) {
            try {
                // Намагаємось додати кожен товар
                addCoffee(item);
            } catch (VanCapacityException e) {
                // Ловимо виняток, якщо товар не вліз
                System.err.println("! Помилка завантаження: " + e.getMessage());
                // Не кидаємо виняток далі, а просто переходимо до наступного
                // товару, адже він може бути меншим і вміститися.
            } catch (NullPointerException e) {
                // Обробка, якщо у списку stock опинився null
                System.err.println("! Пропущено null-об'єкт у списку товарів.");
            }
        }
        System.out.println("--- Завантаження завершено ---");
    }

    /**
     * Сортує вантаж у фургоні за спаданням співвідношення ціна/вага.
     * (Найвигідніші товари - на початку списку)
     */
    public void sortLoadByPriceToWeightRatio() {
        if (load.isEmpty()) {
            System.out.println("Фургон порожній, нічого сортувати.");
            return;
        }
        
        // Сортування за спаданням (Comparator.reversed())
        // Використовуємо посилання на метод Coffee::getPricePerWeightRatio
        this.load.sort(Comparator.comparingDouble(Coffee::getPricePerWeightRatio).reversed());
        System.out.println("Вантаж відсортовано за співвідношенням ціна/вага (за спаданням).");
    }

    /**
     * Знаходить товари у фургоні, що відповідають заданому діапазону якості.
     *
     * @param minQuality Мінімальна якість (включно)
     * @param maxQuality Максимальна якість (включно)
     * @return Список знайдених товарів (може бути порожнім)
     * @throws IllegalArgumentException якщо діапазон некоректний
     */
    public List<Coffee> findCoffeeByQualityRange(double minQuality, double maxQuality) {
        if (minQuality > maxQuality) {
            throw new IllegalArgumentException("Мінімальна якість не може бути більшою за максимальну.");
        }
        if (minQuality < 0 || maxQuality < 0) {
             throw new IllegalArgumentException("Якість не може бути від'ємною.");
        }

        // Використання Stream API для фільтрації
        return this.load.stream()
                .filter(coffee -> coffee.getQuality() >= minQuality && coffee.getQuality() <= maxQuality)
                .collect(Collectors.toList());
    }

    /**
     * Друкує детальний звіт про поточний стан вантажу фургону.
     */
    public void printLoadReport() {
        System.out.println("\n==================================================");
        System.out.println("               ЗВІТ ПРО ВАНТАЖ ФУРГОНУ");
        System.out.println("--------------------------------------------------");
        System.out.printf("Загальний обсяг:   %.4f / %.4f м^3 (%.1f%%)%n",
                currentVolumeM3, maxVolumeM3, (currentVolumeM3 / maxVolumeM3) * 100);
        System.out.printf("Загальна вартість: %.2f / %.2f грн (%.1f%%)%n",
                currentValueUah, maxValueUah, (currentValueUah / maxValueUah) * 100);
        System.out.println("--------------------------------------------------");
        System.out.println("Вантаж (" + load.size() + " од.):");
        
        if (load.isEmpty()) {
            System.out.println("... Фургон порожній ...");
        } else {
            for (int i = 0; i < load.size(); i++) {
                // Використовуємо toString() об'єкта кави
                System.out.printf(" %d. %s%n", i + 1, load.get(i));
            }
        }
        System.out.println("==================================================\n");
    }

    // Getters для доступу до стану фургону (опціонально)
    public List<Coffee> getLoad() {
        // Повертаємо копію, щоб не можна було змінити список ззовні
        return new ArrayList<>(load);
    }
    public double getCurrentVolumeM3() { return currentVolumeM3; }
    public double getCurrentValueUah() { return currentValueUah; }
}