// Код «после»: создание вагона вынесено в фабричный метод.
public class FactoryAfter {

    private static int failedChecks = 0;

    public static void main(String[] args) {

        // Вызывающий код работает только с типами WagonCreator и Wagon
        WagonCreator coveredCreator  = new CoveredWagonCreator();
        WagonCreator platformCreator = new PlatformCreator();
        WagonCreator tankCreator     = new TankCreator();

        Wagon coveredWagon  = coveredCreator.createWagon(68);
        Wagon platformWagon = platformCreator.createWagon(71);
        Wagon tankWagon     = tankCreator.createWagon(66);

        System.out.println(coveredWagon.description());
        System.out.println(platformWagon.description());
        System.out.println(tankWagon.description());

        System.out.println();
        System.out.println("--- Проверки ---");

        check("крытый: описание не пустое и содержит грузоподъёмность",
                !coveredWagon.description().isEmpty()
                        && coveredWagon.description().contains("68"));

        check("платформа: описание не пустое и содержит грузоподъёмность",
                !platformWagon.description().isEmpty()
                        && platformWagon.description().contains("71"));

        check("цистерна: описание не пустое и содержит грузоподъёмность",
                !tankWagon.description().isEmpty()
                        && tankWagon.description().contains("66"));

        check("создатель платформы создаёт именно Platform",
                platformCreator.createWagon(71) instanceof Platform);

        check("создатель цистерны создаёт именно TankWagon",
                tankCreator.createWagon(66) instanceof TankWagon);

        // Четвёртый тип добавляется новым классом, старые не меняются
        WagonCreator hopperCreator = new HopperWagonCreator();
        Wagon hopperWagon = hopperCreator.createWagon(70);
        System.out.println(hopperWagon.description());
        check("зерновоз (четвёртый тип) работает наравне с остальными",
                !hopperWagon.description().isEmpty()
                        && hopperWagon.description().contains("70")
                        && hopperWagon instanceof HopperWagon);

        if (failedChecks > 0) {
            throw new AssertionError("не пройдено проверок: " + failedChecks);
        }
        System.out.println();
        System.out.println("Все проверки пройдены.");
    }

    // --- служебное ---

    static void check(String checkName, boolean passed) {
        System.out.println((passed ? "[OK]   " : "[FAIL] ") + checkName);
        if (!passed) {
            failedChecks++;
        }
    }
}

// --- участники паттерна Factory Method ---

/** Продукт: общий тип всех вагонов. */
interface Wagon {
    String description();
    double capacityTons();
}

/** Создатель: фабричный метод. */
abstract class WagonCreator {
    abstract Wagon createWagon(double capacityTons);
}

// --- конкретные продукты ---

class CoveredWagon implements Wagon {
    private final double capacityTons;
    CoveredWagon(double capacityTons) { this.capacityTons = capacityTons; }
    public String description() {
        return "Крытый вагон: грузоподъёмность " + capacityTons + " т, тарные и штучные грузы";
    }
    public double capacityTons() { return capacityTons; }
}

class Platform implements Wagon {
    private final double capacityTons;
    Platform(double capacityTons) { this.capacityTons = capacityTons; }
    public String description() {
        return "Платформа: грузоподъёмность " + capacityTons + " т, длинномерные и тяжеловесные грузы";
    }
    public double capacityTons() { return capacityTons; }
}

class TankWagon implements Wagon {
    private final double capacityTons;
    TankWagon(double capacityTons) { this.capacityTons = capacityTons; }
    public String description() {
        return "Цистерна: грузоподъёмность " + capacityTons + " т, наливные грузы";
    }
    public double capacityTons() { return capacityTons; }
}

// Четвёртый тип — добавлен новым классом, существующие не изменены
class HopperWagon implements Wagon {
    private final double capacityTons;
    HopperWagon(double capacityTons) { this.capacityTons = capacityTons; }
    public String description() {
        return "Зерновоз: грузоподъёмность " + capacityTons + " т, сыпучие грузы";
    }
    public double capacityTons() { return capacityTons; }
}

// --- конкретные создатели ---

class CoveredWagonCreator extends WagonCreator {
    Wagon createWagon(double capacityTons) { return new CoveredWagon(capacityTons); }
}

class PlatformCreator extends WagonCreator {
    Wagon createWagon(double capacityTons) { return new Platform(capacityTons); }
}

class TankCreator extends WagonCreator {
    Wagon createWagon(double capacityTons) { return new TankWagon(capacityTons); }
}

class HopperWagonCreator extends WagonCreator {
    Wagon createWagon(double capacityTons) { return new HopperWagon(capacityTons); }
}
