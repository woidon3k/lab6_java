import java.util.Objects;

/**
 * Клас, що описує мелену каву.
 * Додає унікальну властивість - розмір помолу.
 */
public class GraundCoffee extends Coffee {
    
    private String grindSize; // Розмір помолу (напр., "Дрібний", "Середній", "Грубий")

    public GraundCoffee(String name, String sort, double quality, double netWeightKg, double totalVolumeM3, double priceUah, String grindSize) {
        super(name, "Мелена: " + sort, quality, netWeightKg, totalVolumeM3, priceUah, "Вакуумний пакет");
        this.grindSize = Objects.requireNonNull(grindSize, "Розмір помолу не може бути null");
    }

    public String getGrindSize() { 
        return grindSize; 
    }

    @Override
    public String toString() {
        return super.toString() + " [Помол: " + grindSize + "]";
    }
}