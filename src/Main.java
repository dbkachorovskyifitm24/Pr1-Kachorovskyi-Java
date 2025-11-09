import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Завдання 1: Власний функціональний інтерфейс
 * * Створено інтерфейс MyProcessor<T, R> з одним абстрактним методом process,
 * одним статичним (info) та одним дефолтним (display) методом.
 */
@FunctionalInterface
interface MyProcessor<T, R> {
    // 1. Єдиний абстрактний метод
    R process(T t);

    // 2. Статичний метод
    static void info() {
        System.out.println("Це статичний метод у MyProcessor.");
    }

    // 3. Метод за замовчуванням (default)
    default void display(T t) {
        System.out.println("Default метод відображає: " + t);
    }
}

public class Main {

    public static void main(String[] args) {
        System.out.println("--- Завдання 1 і 2: Інтерфейс, лямбди та посилання на методи ---");
        runTask1And2();

        System.out.println("\n--- Завдання 3: Конвеєр обробки (filter, map, consume) ---");
        runTask3();

        System.out.println("\n--- Завдання 4: Композиція функцій (andThen, compose) ---");
        runTask4();

        System.out.println("\n--- Завдання 5: Модульні тести (імітація) ---");
        runTask5();

        System.out.println("\n--- Завдання 6: Порівняння продуктивності ---");
        runTask6();
    }

    /**
     * Завдання 2: Демонстрація використання інтерфейсу
     */
    public static void runTask1And2() {
        // Виклик статичного методу
        MyProcessor.info();

        // 1. Використання через лямбда-вираз
        MyProcessor<String, Integer> fromLambda = s -> s.length();
        System.out.println("Лямбда (довжина 'hello'): " + fromLambda.process("hello"));

        // 2. Використання через посилання на статичний метод
        MyProcessor<String, Integer> staticRef = Integer::parseInt;
        System.out.println("Статичне посилання (parseInt '123'): " + staticRef.process("123"));

        // 3. Використання через посилання на екземплярний метод (довільного об'єкта)
        MyProcessor<String, Integer> instanceRef = String::length;
        System.out.println("Посилання на метод екземпляра (length 'world'): " + instanceRef.process("world"));

        // Виклик дефолтного методу
        fromLambda.display("тест дефолтного методу");
    }

    /**
     * Завдання 3: Побудова конвеєра обробки.
     * * Цей метод є обгорткою для pipelineProcessor, який тестується в Завданні 5.
     */
    public static void runTask3() {
        List<Integer> numbers = Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);

        // 1. Фільтрація (Predicate): залишаємо тільки парні
        Predicate<Integer> isEven = n -> n % 2 == 0;

        // 2. Перетворення (Function): множимо на 10 і перетворюємо на рядок
        Function<Integer, String> toStringAndMultiply = n -> "Value: " + (n * 10);

        // 3. Агрегування/Споживання (Consumer): друкуємо в консоль
        Consumer<String> printer = System.out::println;

        System.out.println("Результат конвеєра для " + numbers + ":");
        pipelineProcessor(numbers, isEven, toStringAndMultiply, printer);
    }

    /**
     * Метод для конвеєра (використовується в Task 3 та Task 5)
     */
    public static void pipelineProcessor(List<Integer> list,
                                         Predicate<Integer> predicate,
                                         Function<Integer, String> function,
                                         Consumer<String> consumer) {
        list.stream()
                .filter(predicate)
                .map(function)
                .forEach(consumer);
    }


    /**
     * Завдання 4: Композиція функцій
     */
    public static void runTask4() {
        Function<Integer, Integer> add5 = x -> x + 5;
        Function<Integer, Integer> multiplyBy3 = x -> x * 3;

        int input = 10;
        System.out.println("Початкове значення: " + input);

        // Приклад 1: (10 + 5) * 3 = 45
        Function<Integer, Integer> addThenMultiply = add5.andThen(multiplyBy3);
        System.out.println("add5.andThen(multiplyBy3): " + addThenMultiply.apply(input));

        // Приклад 2: (10 * 3) + 5 = 35
        Function<Integer, Integer> multiplyThenAdd = multiplyBy3.andThen(add5);
        System.out.println("multiplyBy3.andThen(add5): " + multiplyThenAdd.apply(input));

        // Демонстрація compose (зворотний до andThen)
        // compose(add5) виконується *після* multiplyBy3 -> (10 * 3) + 5 = 35
        Function<Integer, Integer> composeExample = add5.compose(multiplyBy3);
        System.out.println("add5.compose(multiplyBy3): " + composeExample.apply(input));
    }

    /**
     * Завдання 5: Мінімальний набір модульних тестів
     * (Реалізовано через прості перевірки без JUnit)
     */
    public static void runTask5() {
        System.out.println("Запускаємо 5+ тестів...");
        int testsPassed = 0;
        int testCount = 0;

        // --- Тести для Завдання 4: Композиція ---
        testCount++;
        Function<Integer, Integer> add5 = x -> x + 5;
        Function<Integer, Integer> multiplyBy3 = x -> x * 3;
        Function<Integer, Integer> addThenMultiply = add5.andThen(multiplyBy3);
        boolean test1 = addThenMultiply.apply(10) == 45; // (10 + 5) * 3
        System.out.println("  1. Тест 'add.andThen(multiply)': " + (test1 ? "ПРОЙШОВ" : "ПРОВАЛ"));
        if (test1) testsPassed++;

        testCount++;
        Function<Integer, Integer> multiplyThenAdd = multiplyBy3.andThen(add5);
        boolean test2 = multiplyThenAdd.apply(10) == 35; // (10 * 3) + 5
        System.out.println("  2. Тест 'multiply.andThen(add)': " + (test2 ? "ПРОЙШОВ" : "ПРОВАЛ"));
        if (test2) testsPassed++;

        testCount++;
        Function<Integer, Integer> composeExample = add5.compose(multiplyBy3);
        boolean test3 = composeExample.apply(10) == 35; // (10 * 3) + 5
        System.out.println("  3. Тест 'add.compose(multiply)': " + (test3 ? "ПРОЙШОВ" : "ПРОВАЛ"));
        if (test3) testsPassed++;


        // --- Тести для Завдання 3: Конвеєр ---
        List<String> testResults;

        testCount++;
        testResults = new ArrayList<>();
        pipelineProcessor(Collections.emptyList(), n -> true, Object::toString, testResults::add);
        boolean test4 = testResults.isEmpty();
        System.out.println("  4. Тест конвеєра 'порожній список': " + (test4 ? "ПРОЙШОВ" : "ПРОВАЛ"));
        if (test4) testsPassed++;

        testCount++;
        testResults = new ArrayList<>();
        pipelineProcessor(List.of(1, 3, 5), n -> n % 2 == 0, Object::toString, testResults::add);
        boolean test5 = testResults.isEmpty();
        System.out.println("  5. Тест конвеєра 'фільтр нічого не пропускає': " + (test5 ? "ПРОЙШОВ" : "ПРОВАЛ"));
        if (test5) testsPassed++;

        testCount++;
        testResults = new ArrayList<>();
        pipelineProcessor(List.of(1, 2, 3, 4, 5), n -> n % 2 != 0, n -> String.valueOf(n * n), testResults::add);
        // Очікуємо [1*1, 3*3, 5*5] -> ["1", "9", "25"]
        List<String> expected = Arrays.asList("1", "9", "25");
        boolean test6 = testResults.equals(expected);
        System.out.println("  6. Тест конвеєра 'загальний випадок': " + (test6 ? "ПРОЙШОВ" : "ПРОВАЛ"));
        if (test6) testsPassed++;

        System.out.println(String.format("Всього тестів: %d. Пройдено: %d.", testCount, testsPassed));
    }


    /**
     * Завдання 6: Порівняння продуктивності
     */
    public static void runTask6() {
        int SIZE = 10_000;
        List<Integer> data = new ArrayList<>(SIZE);
        Random random = new Random();
        for (int i = 0; i < SIZE; i++) {
            data.add(random.nextInt(SIZE));
        }

        Predicate<Integer> filter = n -> n % 2 == 0;
        Function<Integer, String> mapper = n -> "Item: " + n;

        // Варіант 1: Імперативний цикл for
        long startLoop = System.nanoTime();
        List<String> resultLoop = new ArrayList<>();
        for (Integer n : data) {
            if (filter.test(n)) {
                resultLoop.add(mapper.apply(n));
            }
        }
        long endLoop = System.nanoTime();
        System.out.println("Час (цикл for): \t\t" + (endLoop - startLoop) / 1_000_000.0 + " мс");

        // Варіант 2: Послідовний Stream
        long startStream = System.nanoTime();
        List<String> resultStream = data.stream()
                .filter(filter)
                .map(mapper)
                .collect(Collectors.toList());
        long endStream = System.nanoTime();
        System.out.println("Час (Sequential Stream): \t" + (endStream - startStream) / 1_000_000.0 + " мс");

        // Варіант 3: Паралельний Stream (для порівняння)
        long startParallel = System.nanoTime();
        List<String> resultParallel = data.parallelStream()
                .filter(filter)
                .map(mapper)
                .collect(Collectors.toList());
        long endParallel = System.nanoTime();
        System.out.println("Час (Parallel Stream): \t" + (endParallel - startParallel) / 1_000_000.0 + " мс");

        System.out.println("\nКоментар до результатів:");
        System.out.println("На відносно **малих** наборах даних (10 000 елементів), " +
                "класичний цикл 'for' часто виявляється **найшвидшим**. " +
                "Це пов'язано з тим, що 'stream()' має певні накладні витрати на своє створення та налаштування конвеєра.");
        System.out.println("'parallelStream()' на такому малому обсязі даних, " +
                "ймовірно, буде **найповільнішим**, оскільки витрати на " +
                "розподіл роботи між потоками (overhead) перевищують виграш від паралельної обробки.");
    }
}
