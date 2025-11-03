import java.util.Objects;

/**
 * Клас, що описує розчинну каву в банках.
 * Додає унікальну властивість - матеріал банки.
 */
public class InstantCoffeeJar extends Coffee {

    private String jarMaterial; // Матеріал банки (напр., "Скло", "Метал")

    public InstantCoffeeJar(String name, String sort, double quality, double netWeightKg, double totalVolumeM3, double priceUah, String jarMaterial) {
        super(name, "Розчинна: " + sort, quality, netWeightKg, totalVolumeM3, priceUah, "Банка");
        this.jarMaterial = Objects.requireNonNull(jarMaterial, "Матеріал банки не може бути null");
    }

    public String getJarMaterial() { 
        return jarMaterial; 
    }

    @Override
    public String toString() {
        return super.toString() + " [Матеріал: " + jarMaterial + "]";
    }
}