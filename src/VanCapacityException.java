/**
 * Виняток, що виникає при спробі перевантажити фургон
 * (за обсягом або вартістю).
 * Це checked exception, оскільки ми хочемо обробляти його примусово.
 */
public class VanCapacityException extends Exception {
    
    /**
     * Конструктор винятку.
     * @param message Повідомлення про причину помилки.
     */
    public VanCapacityException(String message) {
        super(message);
    }
}