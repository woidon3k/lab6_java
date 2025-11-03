import java.util.Objects;

/**
 * Клас, що описує каву в зернах.
 * Додає унікальну властивість - ступінь обсмажки.
 */
public class CoffeeBeans extends Coffee {
    
    private String roastLevel; // Ступінь обсмажки (напр., "Легка", "Середня", "Темна")

    public CoffeeBeans(String name, String sort, double quality, double netWeightKg, double totalVolumeM3, double priceUah, String roastLevel) {
        super(name, "Зерно: " + sort, quality, netWeightKg, totalVolumeM3, priceUah, "Пакет");
        this.roastLevel = Objects.requireNonNull(roastLevel, "Ступінь обсмажки не може бути null");
    }

    public String getRoastLevel() { 
        return roastLevel; 
    }

    @Override
    public String toString() {
        return super.toString() + " [Обсмажка: " + roastLevel + "]";
    }
}