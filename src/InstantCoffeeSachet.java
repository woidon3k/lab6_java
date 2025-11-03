/**
 * Клас, що описує розчинну каву в пакетиках (стіках).
 * Додає унікальну властивість - кількість пакетиків в упаковці.
 */
public class InstantCoffeeSachet extends Coffee {

    private int sachetsPerBox; // Кількість пакетиків в упаковці

    public InstantCoffeeSachet(String name, String sort, double quality, double netWeightKg, double totalVolumeM3, double priceUah, int sachetsPerBox) {
        super(name, "Розчинна (стіки): " + sort, quality, netWeightKg, totalVolumeM3, priceUah, "Коробка зі стіками");
        if (sachetsPerBox <= 0) {
            throw new IllegalArgumentException("Кількість пакетиків має бути > 0");
        }
        this.sachetsPerBox = sachetsPerBox;
    }

    public int getSachetsPerBox() { 
        return sachetsPerBox; 
    }

    @Override
    public String toString() {
        return super.toString() + " [К-ть: " + sachetsPerBox + " стіків]";
    }
}