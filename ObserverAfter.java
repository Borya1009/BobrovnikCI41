// Код «после»: станция не знает, кто именно её слушает.
import java.util.ArrayList;
import java.util.List;

public class ObserverAfter {

    private static int failedChecks = 0;

    public static void main(String[] args) {

        Station station = new Station("Гомель");

        BoardDisplay boardDisplay = new BoardDisplay();
        JournalLog journalLog = new JournalLog();
        MailingList mailingList = new MailingList();

        station.addListener(boardDisplay);
        station.addListener(journalLog);
        station.addListener(mailingList);

        System.out.println("--- Первое событие ---");
        station.trainArrived("3022");

        System.out.println();
        System.out.println("--- Проверки ---");

        check("после одного события журнал получил ровно одну запись",
                journalLog.entries().size() == 1);

        check("все три подписчика получили одно и то же событие",
                boardDisplay.lastTrainNumber().equals("3022")
                        && journalLog.entries().get(0).contains("3022")
                        && mailingList.lastTrainNumber().equals("3022"));

        // Отписка рассылки
        station.removeListener(mailingList);
        System.out.println();
        System.out.println("--- Второе событие (рассылка отписана) ---");
        station.trainArrived("6701");

        check("после отписки рассылка больше не получает событий",
                mailingList.lastTrainNumber().equals("3022")); // осталось прежнее

        check("журнал накопил уже две записи",
                journalLog.entries().size() == 2);

        // Четвёртый наблюдатель — без правки Station
        AsuDispatcher asuDispatcher = new AsuDispatcher();
        station.addListener(asuDispatcher);
        System.out.println();
        System.out.println("--- Третье событие (подключена АСУ) ---");
        station.trainArrived("8833");

        check("четвёртый наблюдатель (АСУ) получил событие без правки Station",
                asuDispatcher.lastTrainNumber().equals("8833"));

        check("журнал теперь содержит три записи",
                journalLog.entries().size() == 3);

        System.out.println();
        System.out.println("Порядок оповещения: табло -> журнал -> рассылка -> АСУ (в порядке addListener).");

        if (failedChecks > 0) {
            throw new AssertionError("не пройдено проверок: " + failedChecks);
        }
        System.out.println();
        System.out.println("Все проверки пройдены.");
    }

    static void check(String checkName, boolean passed) {
        System.out.println((passed ? "[OK]   " : "[FAIL] ") + checkName);
        if (!passed) {
            failedChecks++;
        }
    }
}

// --- участники паттерна Observer ---

/** Наблюдатель: общий интерфейс всех подписчиков. */
interface ArrivalListener {
    void onTrainArrived(String stationName, String trainNumber);
}

/** Субъект: хранит список наблюдателей, но не знает их конкретных типов. */
class Station {

    private final String stationName;
    private final List<ArrivalListener> listeners = new ArrayList<>();

    Station(String stationName) {
        this.stationName = stationName;
    }

    void addListener(ArrivalListener listener) {
        listeners.add(listener);
    }

    void removeListener(ArrivalListener listener) {
        listeners.remove(listener);
    }

    void trainArrived(String trainNumber) {
        for (ArrivalListener listener : listeners) {
            listener.onTrainArrived(stationName, trainNumber);
        }
    }
}

// --- конкретные наблюдатели ---

class BoardDisplay implements ArrivalListener {
    private String lastTrainNumber = "";
    public void onTrainArrived(String stationName, String trainNumber) {
        lastTrainNumber = trainNumber;
        System.out.println("[табло]  Поезд " + trainNumber + " прибыл на станцию " + stationName);
    }
    String lastTrainNumber() { return lastTrainNumber; }
}

class JournalLog implements ArrivalListener {
    private final List<String> entries = new ArrayList<>();
    public void onTrainArrived(String stationName, String trainNumber) {
        String entry = stationName + ": прибытие поезда " + trainNumber;
        entries.add(entry);
        System.out.println("[журнал] " + entry);
    }
    List<String> entries() { return entries; }
}

class MailingList implements ArrivalListener {
    private String lastTrainNumber = "";
    public void onTrainArrived(String stationName, String trainNumber) {
        lastTrainNumber = trainNumber;
        System.out.println("[рассылка] Уведомление о поезде " + trainNumber + " на " + stationName);
    }
    String lastTrainNumber() { return lastTrainNumber; }
}

// Четвёртый наблюдатель — добавлен без правки Station
class AsuDispatcher implements ArrivalListener {
    private String lastTrainNumber = "";
    public void onTrainArrived(String stationName, String trainNumber) {
        lastTrainNumber = trainNumber;
        System.out.println("[АСУ]    Передано в АСУ: " + trainNumber + " / " + stationName);
    }
    String lastTrainNumber() { return lastTrainNumber; }
}
