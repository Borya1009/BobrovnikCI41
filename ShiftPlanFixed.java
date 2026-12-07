import java.io.IOException;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

// Исправленная версия ShiftPlanLegacy по замечаниям из ReviewNotes.csv
public class ShiftPlanFixed {

    // Замечание №6: магическое число 10.0 вынесено в константу
    static final double MAX_HOURS_PER_SHIFT = 10.0;
    // Замечание №10: имя файла вынесено в константу
    static final String PLAN_FILE = "наряд.txt";
    // Замечание №8: SimpleDateFormat заменён на потокобезопасный DateTimeFormatter
    static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    // Замечание №9: статический лог оставлен, но доступ к нему синхронизирован
    private static final List<String> log = new ArrayList<>();

    // Счётчики самопроверок
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        List<Brigade> brigades = new ArrayList<>();
        brigades.add(new Brigade("Иванов", 11.0, true));
        brigades.add(new Brigade("Петров", 0.0, true));
        brigades.add(new Brigade("Сидоров", 4.5, false));
        brigades.add(new Brigade("Козлов", 8.0, true));

        // --- Самопроверки ---

        // 1. Фильтр отбрасывает часы > MAX_HOURS_PER_SHIFT (Иванов, 11.0)
        try {
            String plan = make(brigades, 2);
            check("фильтр отбрасывает часы > 10", !plan.contains("Иванов"));
        } catch (IOException e) {
            check("фильтр отбрасывает часы > 10", false);
        }

        // 2. Фильтр отбрасывает admitted == false (Сидоров)
        try {
            String plan = make(brigades, 2);
            check("фильтр отбрасывает admitted == false", !plan.contains("Сидоров"));
        } catch (IOException e) {
            check("фильтр отбрасывает admitted == false", false);
        }

        // 3. Корректный состав наряда: Петров и Козлов
        try {
            String plan = make(brigades, 2);
            check("состав наряда: Петров; Козлов; ", "Петров; Козлов; ".equals(plan));
        } catch (IOException e) {
            check("состав наряда: Петров; Козлов; ", false);
        }

        // 4. need == 0 даёт пустую строку без исключения
        try {
            String plan = make(brigades, 0);
            check("need == 0 -> пустая строка", plan.isEmpty());
        } catch (IOException e) {
            check("need == 0 -> пустая строка", false);
        }

        // 5. need > размера -> IllegalArgumentException (замечание №2)
        boolean caught = false;
        try {
            make(brigades, 100);
        } catch (IllegalArgumentException e) {
            caught = true;
        } catch (IOException e) {
            // не то исключение
        }
        check("need > размера -> IllegalArgumentException", caught);

        // 6. Отрицательный need -> IllegalArgumentException (замечание №3)
        caught = false;
        try {
            make(brigades, -1);
        } catch (IllegalArgumentException e) {
            caught = true;
        } catch (IOException e) {
        }
        check("отрицательный need -> IllegalArgumentException", caught);

        // 7. null-список -> IllegalArgumentException (замечание №3)
        caught = false;
        try {
            make(null, 1);
        } catch (IllegalArgumentException e) {
            caught = true;
        } catch (IOException e) {
        }
        check("null-список -> IllegalArgumentException", caught);

        System.out.println();
        System.out.println("Пройдено: " + passed + ", провалено: " + failed);
        if (failed > 0) {
            throw new AssertionError("Провалено проверок: " + failed);
        }
    }

    static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("[OK] " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name);
        }
    }

    public static String make(List<Brigade> brigades, int need) throws IOException {
        // Замечание №3: валидация входных данных
        if (brigades == null) {
            throw new IllegalArgumentException("Список бригад не может быть null");
        }
        if (need < 0) {
            throw new IllegalArgumentException("Количество бригад не может быть отрицательным: " + need);
        }

        // Замечание №1: не удаляем из исходного списка, а собираем новый
        // Замечание №5: !brigade.admitted вместо == false
        // Замечание №6: MAX_HOURS_PER_SHIFT вместо магического 10.0
        List<Brigade> filtered = new ArrayList<>();
        for (Brigade brigade : brigades) {
            if (brigade.hoursPerShift <= MAX_HOURS_PER_SHIFT && brigade.admitted) {
                filtered.add(brigade);
            }
        }

        // Замечание №2: проверка need <= размера отфильтрованного списка
        if (need > filtered.size()) {
            throw new IllegalArgumentException(
                    "Запрошено бригад: " + need + ", доступно после фильтрации: " + filtered.size());
        }

        // Замечание №7: StringBuilder вместо конкатенации в цикле
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < need; i++) {
            result.append(filtered.get(i).lastName).append("; ");
        }
        String plan = result.toString();

        // Замечание №4: try-with-resources, IOException пробрасывается
        // Замечание №10: PLAN_FILE вместо захардкоженного "наряд.txt"
        try (Writer writer = Files.newBufferedWriter(Path.of(PLAN_FILE))) {
            writer.write(plan);
        }

        // Замечание №8: DateTimeFormatter вместо SimpleDateFormat
        // Замечание №9: синхронизированный доступ к общему логу
        synchronized (log) {
            log.add(DATE_FORMAT.format(LocalDate.now()) + " наряд сформирован");
        }
        return plan;
    }
}

class Brigade {
    String lastName;
    double hoursPerShift;
    boolean admitted;

    Brigade(String lastName, double hoursPerShift, boolean admitted) {
        this.lastName = lastName;
        this.hoursPerShift = hoursPerShift;
        this.admitted = admitted;
    }
}
