import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.List;

/**
 * Головний клас для демонстрації роботи програми.
 *
 * Демонструє використання власної типізованої колекції {@link VanList}.
 * Виконує створення, заповнення та маніпуляції зі списком.
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("--- Демонстрація конструкторів VanList ---");

        // 1. Порожній конструктор
        VanList<Coffee> emptyList = new VanList<>();
        System.out.println("1. Порожній список: " + emptyList);

        // 2. Конструктор з 1 елементом
        CoffeeBeans lavazza = new CoffeeBeans("Lavazza", "Арабіка", 8.5, 1.0, 0.0030, 800, "Середня");
        VanList<Coffee> singleList = new VanList<>(lavazza);
        System.out.println("2. Список з 1 елементом: " + singleList);

        // 3. Конструктор з колекції (створимо стандартну колекцію)
        List<Coffee> standardCollection = createStock();
        VanList<Coffee> mainCoffeeList = new VanList<>(standardCollection);
        System.out.println("3. Створено список з " + mainCoffeeList.size() + " елементів.");
        System.out.println("Початкова ємність масиву (внутрішня): " + mainCoffeeList.getInternalCapacity()); 

        System.out.println("\n--- Демонстрація методів ---");

        // add(T e)
        GraundCoffee illy = new GraundCoffee("Illy", "Арабіка", 9.2, 0.25, 0.0014, 450, "Середній");
        mainCoffeeList.add(illy);
        System.out.println("Додано 'Illy'. Новий розмір: " + mainCoffeeList.size());

        // get(int index)
        System.out.println("Елемент з індексом 1: " + mainCoffeeList.get(1).getName());

        // remove(int index)
        Coffee removedCoffee = mainCoffeeList.remove(0);
        System.out.println("Видалено елемент з індексом 0: " + removedCoffee.getName());

        // contains(Object o)
        System.out.println("Чи містить список 'Illy'? " + mainCoffeeList.contains(illy));

        // remove(Object o)
        mainCoffeeList.remove(illy);
        System.out.println("Чи містить список 'Illy' після видалення? " + mainCoffeeList.contains(illy));

        // Демонстрація ітератора та removeIf (який використовує ітератор)
        System.out.println("\n--- Демонстрація ітератора (видалення кави з якістю < 7) ---");
        System.out.println("Розмір до видалення: " + mainCoffeeList.size());
        
        // Використовуємо метод removeIf, який реалізовано в List
        // (він використовує наш iterator() та його метод remove())
        mainCoffeeList.removeIf(coffee -> coffee.getQuality() < 7.0);

        System.out.println("Розмір після видалення: " + mainCoffeeList.size());
        System.out.println("Список після очищення:");
        // Демонстрація for-each (також використовує iterator())
        for (Coffee coffee : mainCoffeeList) {
            System.out.println("  - " + coffee);
        }

        // Демонстрація ListIterator (рух у зворотному напрямку)
        System.out.println("\n--- Демонстрація ListIterator (зворотний прохід) ---");
        var listIterator = mainCoffeeList.listIterator(mainCoffeeList.size());
        while(listIterator.hasPrevious()) {
            System.out.println("  <- " + listIterator.previous().getName());
        }

        // Демонстрація винятку ConcurrentModificationException
        try {
            System.out.println("\n--- Демонстрація ConcurrentModificationException ---");
            for (Coffee c : mainCoffeeList) {
                System.out.println("Ітеруємо: " + c.getName());
                if (c.getName().equals("Jacobs")) {
                    // Не можна змінювати список під час ітерації for-each
                    mainCoffeeList.remove(c); 
                }
            }
        } catch (ConcurrentModificationException e) {
            System.err.println(">>> Спіймано очікуваний виняток: " + e.getMessage());
        }

        // Демонстрація retainAll
        System.out.println("\n--- Демонстрація retainAll (залишити тільки 'Starbucks') ---");
        List<Coffee> retainList = new ArrayList<>();
        retainList.add(new CoffeeBeans("Starbucks", "Арабіка", 8.8, 1.0, 0.0030, 900, "Темна"));
        
        mainCoffeeList.retainAll(retainList);
        System.out.println("Фінальний список: " + mainCoffeeList);

    }

    /**
     * Створює початковий список товарів (стандартна колекція).
     * @return Список об'єктів кави (ArrayList).
     */
    private static List<Coffee> createStock() {
        // Використовуємо стандартний ArrayList для передачі в конструктор
        List<Coffee> stock = new ArrayList<>();

        stock.add(new CoffeeBeans("Lavazza", "Арабіка", 8.5, 1.0, 0.0030, 800, "Середня"));
        stock.add(new GraundCoffee("Jacobs", "Робуста", 6.0, 0.5, 0.0018, 350, "Дрібний"));
        stock.add(new InstantCoffeeJar("Nespresso", "Бленд", 9.0, 0.2, 0.0015, 500, "Скло"));
        stock.add(new InstantCoffeeSachet("3в1", "Суміш", 3.0, 0.5, 0.0010, 150, 50));
        stock.add(new CoffeeBeans("Starbucks", "Арабіка", 8.8, 1.0, 0.0030, 900, "Темна"));
        stock.add(new InstantCoffeeJar("Tchibo", "Голд", 7.0, 0.2, 0.0015, 300, "Скло"));

        return stock;
    }
}