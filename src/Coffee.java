import java.util.Objects;

/**
 * Абстрактний базовий клас, що описує каву.
 * Зберігає загальні характеристики для всіх видів кави (назва, сорт, якість,
 * вага, обсяг, ціна та тип упаковки).
 */
public abstract class Coffee {

    protected String name;
    protected String sort; // Сорт (Арабіка, Робуста)
    protected double quality; // Якість (напр., за шкалою 1-10)
    protected double netWeightKg; // Вага нетто (самої кави)
    protected double totalVolumeM3; // Обсяг з упаковкою (м^3)
    protected double priceUah; // Ціна за одиницю
    protected String packaging; // Тип упаковки

    /**
     * Конструктор для базового класу кави.
     *
     * @param name Назва бренду або продукту
     * @param sort Сорт кави (Арабіка, Робуста тощо)
     * @param quality Рейтинг якості (напр., 1.0 - 10.0)
     * @param netWeightKg Вага нетто кави в кг
     * @param totalVolumeM3 Загальний обсяг з упаковкою в м^3
     * @param priceUah Ціна за цю одиницю в грн
     * @param packaging Опис упаковки
     * @throws IllegalArgumentException якщо будь-який числовий параметр <= 0
     * або рядкові параметри (name, sort) є null чи порожніми.
     */
    public Coffee(String name, String sort, double quality, double netWeightKg, double totalVolumeM3, double priceUah, String packaging) {
        if (quality <= 0 || netWeightKg <= 0 || totalVolumeM3 <= 0 || priceUah <= 0) {
            throw new IllegalArgumentException("Числові параметри (якість, вага, обсяг, ціна) повинні бути додатними.");
        }
        if (name == null || name.trim().isEmpty() || sort == null || sort.trim().isEmpty()) {
            throw new IllegalArgumentException("Назва та сорт не можуть бути порожніми.");
        }
        
        this.name = name;
        this.sort = sort;
        this.quality = quality;
        this.netWeightKg = netWeightKg;
        this.totalVolumeM3 = totalVolumeM3;
        this.priceUah = priceUah;
        this.packaging = Objects.requireNonNull(packaging, "Упаковка не може бути null");
    }

    // Getters
    public String getName() { return name; }
    public String getSort() { return sort; }
    public double getQuality() { return quality; }
    public double getNetWeightKg() { return netWeightKg; }
    public double getTotalVolumeM3() { return totalVolumeM3; }
    public double getPriceUah() { return priceUah; }
    public String getPackaging() { return packaging; }

    /**
     * Розраховує співвідношення ціни до ваги (грн/кг).
     * Використовується для сортування.
     *
     * @return Співвідношення ціна/вага.
     */
    public double getPricePerWeightRatio() {
        // Конструктор вже перевірив, що netWeightKg > 0,
        // тому перевірка на ділення на нуль тут не потрібна.
        return priceUah / netWeightKg;
    }

    @Override
    public String toString() {
        // Використовуємо getClass().getSimpleName() для автоматичного виведення типу (CoffeeBeans, GroundCoffee тощо)
        return String.format("%s (%s) - %.1f/10, %.2f кг, %.4f м^3, %.2f грн, (Ціна/вага: %.2f грн/кг)",
                name, this.getClass().getSimpleName(), quality, netWeightKg, totalVolumeM3, priceUah, getPricePerWeightRatio());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Coffee coffee = (Coffee) o;
        return Double.compare(coffee.quality, quality) == 0 &&
                Double.compare(coffee.netWeightKg, netWeightKg) == 0 &&
                Double.compare(coffee.totalVolumeM3, totalVolumeM3) == 0 &&
                Double.compare(coffee.priceUah, priceUah) == 0 &&
                name.equals(coffee.name) &&
                sort.equals(coffee.sort) &&
                packaging.equals(coffee.packaging);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, sort, quality, netWeightKg, totalVolumeM3, priceUah, packaging);
    }
}