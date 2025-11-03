import java.util.Arrays;
import java.util.Collection;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * Власна реалізація типізованої (generic) колекції, що імплементує
 * інтерфейс {@link java.util.List}.
 *
 * <p>Внутрішня структура - масив ({@code Object[]}).
 * <ul>
 * <li>Початкова кількість елементів: 15 ({@code DEFAULT_CAPACITY})</li>
 * <li>Стратегія збільшення: +30% від поточного розміру ({@code RESIZE_FACTOR})</li>
 * </ul>
 *
 * @param <T> тип елементів, що зберігаються у цьому списку
 */
public class VanList<T> implements List<T> {

    /**
     * Початкова ємність масиву за замовчуванням.
     */
    private static final int DEFAULT_CAPACITY = 15;

    /**
     * Множник для збільшення розміру. (1.3f = 30% збільшення).
     */
    private static final float RESIZE_FACTOR = 1.3f;

    /**
     * Максимальний розмір масиву, що підтримується VM.
     * (Деякі VM резервують 8 байт заголовка).
     */
    private static final int MAX_ARRAY_SIZE = Integer.MAX_VALUE - 8;

    /**
     * Внутрішній масив для зберігання елементів.
     * Використовуємо {@code Object[]} для зберігання будь-якого типу T.
     */
    private transient Object[] elementData;

    /**
     * Кількість елементів, що фактично зберігаються у списку.
     */
    private int size;

    /**
     * Лічильник модифікацій. Використовується ітераторами для
     * виявлення одночасних змін (fail-fast).
     */
    protected transient int modCount = 0;


    // --- Конструктори ---

    /**
     * 1. Конструктор за замовчуванням (порожній).
     * Створює список з початковою ємністю 15.
     */
    public VanList() {
        this.elementData = new Object[DEFAULT_CAPACITY];
        this.size = 0;
    }

    /**
     * 2. Конструктор, що приймає один об'єкт.
     * Створює список з початковою ємністю 15 та додає до нього
     * вказаний елемент.
     *
     * @param element елемент, який буде додано до списку
     * @throws NullPointerException якщо element є null
     */
    public VanList(T element) {
        this(); // Викликаємо порожній конструктор
        Objects.requireNonNull(element, "Елемент не може бути null для цього конструктора");
        this.add(element); // Використовуємо власний метод add
    }

    /**
     * Повертає поточну внутрішню ємність масиву.
     * (Використовується для демонстрації/налагодження).
     *
     * @return довжина внутрішнього масиву
     */
    public int getInternalCapacity() {
        return elementData.length;
    }

    /**
     * 3. Конструктор, що приймає стандартну колекцію.
     * Створює список та копіює до нього всі елементи з наданої колекції.
     *
     * @param c колекція, елементи якої будуть скопійовані
     * @throws NullPointerException якщо колекція c є null
     */
    public VanList(Collection<? extends T> c) {
        Objects.requireNonNull(c, "Колекція не може бути null");
        Object[] a = c.toArray();
        size = a.length;
        if (size == 0) {
            // Якщо колекція порожня, використовуємо ємність за замовчуванням
            this.elementData = new Object[DEFAULT_CAPACITY];
        } else {
            // Розраховуємо ємність на основі розміру колекції + 30%
            int initialCapacity = Math.max(DEFAULT_CAPACITY, (int) (size * RESIZE_FACTOR));
            this.elementData = Arrays.copyOf(a, initialCapacity, Object[].class);
        }
        // modCount залишається 0, оскільки це початкове створення
    }


    // --- Основні методи List ---

    /**
     * {@inheritDoc}
     */
    @Override
    public int size() {
        return size;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean contains(Object o) {
        // Використовуємо власний indexOf, він вже обробляє null
        return indexOf(o) >= 0;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int indexOf(Object o) {
        if (o == null) {
            // Пошук null
            for (int i = 0; i < size; i++) {
                if (elementData[i] == null) {
                    return i;
                }
            }
        } else {
            // Пошук через .equals()
            for (int i = 0; i < size; i++) {
                if (o.equals(elementData[i])) {
                    return i;
                }
            }
        }
        return -1; // Не знайдено
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int lastIndexOf(Object o) {
        if (o == null) {
            // Пошук null у зворотному напрямку
            for (int i = size - 1; i >= 0; i--) {
                if (elementData[i] == null) {
                    return i;
                }
            }
        } else {
            // Пошук через .equals() у зворотному напрямку
            for (int i = size - 1; i >= 0; i--) {
                if (o.equals(elementData[i])) {
                    return i;
                }
            }
        }
        return -1; // Не знайдено
    }


    // --- Методи модифікації ---

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean add(T e) {
        modCount++; // Збільшуємо лічильник модифікацій
        ensureCapacity(size + 1); // Перевіряємо, чи є місце
        elementData[size++] = e; // Додаємо елемент і збільшуємо size
        return true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void add(int index, T element) {
        checkIndexForAdd(index); // Перевірка індексу для додавання
        modCount++;
        ensureCapacity(size + 1);

        // Зсуваємо елементи праворуч
        // System.arraycopy(src, srcPos, dest, destPos, length)
        int numToMove = size - index;
        if (numToMove > 0) {
            System.arraycopy(elementData, index, elementData, index + 1, numToMove);
        }

        elementData[index] = element; // Вставляємо новий елемент
        size++;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @SuppressWarnings("unchecked")
    public T get(int index) {
        checkIndex(index); // Перевірка індексу для доступу
        return (T) elementData[index];
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @SuppressWarnings("unchecked")
    public T set(int index, T element) {
        checkIndex(index); // Перевірка індексу
        modCount++;
        T oldValue = (T) elementData[index];
        elementData[index] = element;
        return oldValue; // Повертаємо старе значення
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @SuppressWarnings("unchecked")
    public T remove(int index) {
        checkIndex(index); // Перевірка індексу
        modCount++;

        T oldValue = (T) elementData[index];

        int numToMove = size - index - 1;
        if (numToMove > 0) {
            // Зсуваємо елементи ліворуч
            System.arraycopy(elementData, index + 1, elementData, index, numToMove);
        }

        // Очищуємо останній елемент, щоб GC міг його прибрати
        elementData[--size] = null;

        return oldValue;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean remove(Object o) {
        int index = indexOf(o);
        if (index >= 0) {
            remove(index); // Використовуємо власний метод remove(int)
            return true;
        }
        return false;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void clear() {
        modCount++;
        // Допомагаємо GC, "затираючи" посилання
        for (int i = 0; i < size; i++) {
            elementData[i] = null;
        }
        size = 0;
        // Можна також зменшити масив до DEFAULT_CAPACITY,
        // але зазвичай List цього не робить при clear().
    }


    // --- Масові операції ---

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean addAll(Collection<? extends T> c) {
        Objects.requireNonNull(c);
        Object[] a = c.toArray();
        int numNew = a.length;
        if (numNew == 0) {
            return false; // Нічого не додали
        }
        modCount++;
        ensureCapacity(size + numNew);
        // Копіюємо нові елементи в кінець нашого масиву
        System.arraycopy(a, 0, elementData, size, numNew);
        size += numNew;
        return true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean addAll(int index, Collection<? extends T> c) {
        checkIndexForAdd(index);
        Objects.requireNonNull(c);

        Object[] a = c.toArray();
        int numNew = a.length;
        if (numNew == 0) {
            return false;
        }
        modCount++;
        ensureCapacity(size + numNew);

        // Зсуваємо елементи праворуч, щоб звільнити місце
        int numToMove = size - index;
        if (numToMove > 0) {
            System.arraycopy(elementData, index, elementData, index + numNew, numToMove);
        }

        // Вставляємо нову колекцію
        System.arraycopy(a, 0, elementData, index, numNew);
        size += numNew;
        return true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean containsAll(Collection<?> c) {
        Objects.requireNonNull(c);
        // Перевіряємо, чи кожен елемент 'c' є в нашому списку
        for (Object e : c) {
            if (!contains(e)) {
                return false;
            }
        }
        return true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean removeAll(Collection<?> c) {
        Objects.requireNonNull(c);
        // Використовуємо 'batchRemove' з логікою (complement = false)
        return batchRemove(c, false);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean retainAll(Collection<?> c) {
        Objects.requireNonNull(c);
        // Використовуємо 'batchRemove' з логікою (complement = true)
        return batchRemove(c, true);
    }

    /**
     * Допоміжний метод для removeAll та retainAll.
     * Ефективно видаляє/зберігає елементи за один прохід.
     *
     * @param c колекція для перевірки
     * @param complement логіка:
     * false (removeAll): зберігаємо елементи, яких НЕМАЄ в 'c'.
     * true (retainAll): зберігаємо елементи, які Є в 'c'.
     * @return true, якщо список був змінений
     */
    private boolean batchRemove(Collection<?> c, boolean complement) {
        final Object[] es = elementData;
        int r = 0; // індекс читання (read)
        int w = 0; // індекс запису (write)
        boolean modified = false;

        try {
            // Проходимо по всіх елементах
            for (; r < size; r++) {
                Object element = es[r];
                // Перевіряємо умову (complement)
                if (c.contains(element) == complement) {
                    // Зберігаємо елемент
                    es[w++] = element;
                }
            }
        } finally {
            // Обробка, якщо c.contains() кинув виняток
            // Копіюємо решту елементів, які ми не встигли обробити
            if (r != size) {
                System.arraycopy(es, r, es, w, size - r);
                w += (size - r);
            }
        }

        // Якщо індекс запису 'w' не дорівнює 'size',
        // це означає, що деякі елементи були видалені
        if (w != size) {
            modCount++;
            // Очищуємо "хвіст" масиву
            for (int i = w; i < size; i++) {
                es[i] = null;
            }
            size = w; // Оновлюємо реальний розмір
            modified = true;
        }

        return modified;
    }


    // --- Методи перетворення на масив ---

    /**
     * {@inheritDoc}
     */
    @Override
    public Object[] toArray() {
        // Повертаємо копію масиву з реальним розміром 'size'
        return Arrays.copyOf(elementData, size);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @SuppressWarnings("unchecked")
    public <A> A[] toArray(A[] a) {
        if (a.length < size) {
            // Якщо переданий масив замалий, створюємо новий потрібного типу
            return (A[]) Arrays.copyOf(elementData, size, a.getClass());
        }

        // Якщо масив достатнього розміру, копіюємо в нього
        System.arraycopy(elementData, 0, a, 0, size);

        // Якщо переданий масив більший за 'size',
        // встановлюємо елемент після кінця списку в null (згідно контракту)
        if (a.length > size) {
            a[size] = null;
        }
        return a;
    }


    // --- Ітератори ---

    /**
     * {@inheritDoc}
     */
    @Override
    public Iterator<T> iterator() {
        return new Itr();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ListIterator<T> listIterator() {
        return new ListItr(0); // Починаємо з індексу 0
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ListIterator<T> listIterator(int index) {
        checkIndexForAdd(index); // Перевіряємо, що індекс валідний для ітератора
        return new ListItr(index);
    }

    /**
     * Внутрішній клас, що реалізує {@link Iterator}.
     */
    private class Itr implements Iterator<T> {
        int cursor = 0;       // індекс наступного елемента, що буде повернуто
        int lastRet = -1;     // індекс останнього повернутого елемента (-1, якщо не було)
        int expectedModCount = modCount; // для перевірки fail-fast

        @Override
        public boolean hasNext() {
            return cursor != size;
        }

        @Override
        @SuppressWarnings("unchecked")
        public T next() {
            checkForComodification();
            int i = cursor;
            if (i >= size) {
                throw new NoSuchElementException();
            }
            Object[] data = VanList.this.elementData;
            cursor = i + 1;
            lastRet = i;
            return (T) data[lastRet];
        }

        @Override
        public void remove() {
            if (lastRet < 0) {
                // remove() викликано до next() або двічі поспіль
                throw new IllegalStateException();
            }
            checkForComodification();

            try {
                // Використовуємо метод зовнішнього класу
                VanList.this.remove(lastRet);
                cursor = lastRet; // Зсуваємо курсор назад
                lastRet = -1;     // Скидаємо
                // Оновлюємо очікуваний modCount, оскільки ми самі змінили список
                expectedModCount = modCount;
            } catch (IndexOutOfBoundsException ex) {
                throw new ConcurrentModificationException();
            }
        }

        /**
         * Перевіряє, чи не був список змінений ззовні під час ітерації.
         * @throws ConcurrentModificationException якщо список був змінений
         */
        final void checkForComodification() {
            if (modCount != expectedModCount) {
                throw new ConcurrentModificationException();
            }
        }
    }

    /**
     * Внутрішній клас, що реалізує {@link ListIterator}.
     * Наслідується від {@link Itr}.
     */
    private class ListItr extends Itr implements ListIterator<T> {

        ListItr(int index) {
            super();
            cursor = index; // Встановлюємо початкову позицію
        }

        @Override
        public boolean hasPrevious() {
            return cursor != 0;
        }

        @Override
        @SuppressWarnings("unchecked")
        public T previous() {
            checkForComodification();
            int i = cursor - 1;
            if (i < 0) {
                throw new NoSuchElementException();
            }
            Object[] data = VanList.this.elementData;
            cursor = i;
            lastRet = i;
            return (T) data[lastRet];
        }

        @Override
        public int nextIndex() {
            return cursor;
        }

        @Override
        public int previousIndex() {
            return cursor - 1;
        }

        @Override
        public void set(T e) {
            if (lastRet < 0) {
                // set() викликано до next() або previous()
                throw new IllegalStateException();
            }
            checkForComodification();

            try {
                VanList.this.set(lastRet, e);
                // expectedModCount оновлювати не треба,
                // бо set() оновлює modCount, а ми це фіксуємо
                expectedModCount = modCount;
            } catch (IndexOutOfBoundsException ex) {
                throw new ConcurrentModificationException();
            }
        }

        @Override
        public void add(T e) {
            checkForComodification();

            try {
                int i = cursor;
                VanList.this.add(i, e);
                cursor = i + 1; // Зсуваємо курсор
                lastRet = -1;   // add() скасовує останній виклик next/previous
                expectedModCount = modCount; // Синхронізуємо
            } catch (IndexOutOfBoundsException ex) {
                throw new ConcurrentModificationException();
            }
        }
    }


    // --- Метод SubList (не реалізовано) ---

    /**
     * {@inheritDoc}
     *
     * <p><b>Примітка:</b> Цей метод не реалізовано.
     * Реалізація "view" (вигляду), що вимагається контрактом {@code List},
     * є дуже складною. Цей метод кидає {@link UnsupportedOperationException}.
     *
     * @throws UnsupportedOperationException завжди
     */
    @Override
    public List<T> subList(int fromIndex, int toIndex) {
        throw new UnsupportedOperationException("Метод subList не реалізовано.");
    }


    // --- Допоміжні методи (helpers) ---

    /**
     * Перевіряє, чи достатньо ємності у внутрішньому масиві.
     * Якщо ні, викликає {@code grow()}.
     *
     * @param minCapacity мінімальна необхідна ємність
     */
    private void ensureCapacity(int minCapacity) {
        if (minCapacity > elementData.length) {
            grow(minCapacity);
        }
    }

    /**
     * Збільшує ємність внутрішнього масиву.
     * Новий розмір = (старий * 1.3), або {@code minCapacity},
     * якщо цього недостатньо.
     *
     * @param minCapacity мінімальна необхідна ємність
     */
    private void grow(int minCapacity) {
        int oldCapacity = elementData.length;
        int newCapacity;

        if (oldCapacity == 0) {
            // Якщо масив ще не ініціалізовано (напр., через конструктор з 0-колекції)
            newCapacity = Math.max(DEFAULT_CAPACITY, minCapacity);
        } else {
            // Розрахунок +30%
            newCapacity = (int) (oldCapacity * RESIZE_FACTOR);
            
            // Захист від стагнації (якщо oldCapacity = 1, 1 * 1.3 = 1)
            if (newCapacity <= oldCapacity) {
                newCapacity = oldCapacity + 1;
            }
        }

        // Якщо 30% недостатньо, беремо minCapacity
        if (newCapacity < minCapacity) {
            newCapacity = minCapacity;
        }

        // Перевірка на максимальний розмір
        if (newCapacity > MAX_ARRAY_SIZE) {
            newCapacity = hugeCapacity(minCapacity);
        }

        // Створюємо новий масив і копіюємо дані
        elementData = Arrays.copyOf(elementData, newCapacity);
    }

    /**
     * Обробка ситуації, коли потрібна ємність > MAX_ARRAY_SIZE.
     */
    private static int hugeCapacity(int minCapacity) {
        if (minCapacity < 0) { // переповнення
            throw new OutOfMemoryError();
        }
        return (minCapacity > MAX_ARRAY_SIZE) ? Integer.MAX_VALUE : MAX_ARRAY_SIZE;
    }

    /**
     * Перевіряє, чи індекс знаходиться в межах [0, size-1].
     * @throws IndexOutOfBoundsException якщо індекс не валідний
     */
    private void checkIndex(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Індекс: " + index + ", Розмір: " + size);
        }
    }

    /**
     * Перевіряє, чи індекс знаходиться в межах [0, size].
     * Використовується для {@code add()} та {@code listIterator()}.
     * @throws IndexOutOfBoundsException якщо індекс не валідний
     */
    private void checkIndexForAdd(int index) {
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException("Індекс: " + index + ", Розмір: " + size);
        }
    }

    // --- Перевизначення Object методів ---

    /**
     * Повертає рядкове представлення списку.
     * @return рядок у форматі [elem1, elem2, ...]
     */
    @Override
    public String toString() {
        if (size == 0) {
            return "[]";
        }
        StringBuilder sb = new StringBuilder();
        sb.append('[');
        for (int i = 0; i < size; i++) {
            sb.append(elementData[i]);
            if (i == size - 1) {
                return sb.append(']').toString();
            }
            sb.append(", ");
        }
        // Ця частина ніколи не повинна виконуватись,
        // але компілятор вимагає return
        return "[]";
    }

    /**
     * Порівнює цей список з іншим об'єктом.
     * @return true, якщо об'єкт є списком (List) з
     * тими ж елементами у тому ж порядку.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        // Ми повинні порівнювати з будь-якою реалізацією List,
        // а не лише з VanList
        if (!(o instanceof List)) {
            return false;
        }

        List<?> other = (List<?>) o;
        if (size != other.size()) {
            return false;
        }

        // Порівнюємо елементи попарно
        Iterator<T> e1 = iterator();
        Iterator<?> e2 = other.iterator();
        while (e1.hasNext() && e2.hasNext()) {
            T o1 = e1.next();
            Object o2 = e2.next();
            if (!Objects.equals(o1, o2)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Розраховує хеш-код для списку.
     * Контракт {@code List} вимагає специфічного розрахунку.
     */
    @Override
    public int hashCode() {
        int hashCode = 1;
        for (T e : this) {
            hashCode = 31 * hashCode + (e == null ? 0 : e.hashCode());
        }
        return hashCode;
    }
}