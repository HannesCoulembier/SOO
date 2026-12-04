package logger;

import eventbroker.Event;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

import java.awt.*;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

import static java.lang.Math.max;

public class LogModel {

    private int shownLogsCount;
    public void setShownLogsCount(int count) { shownLogsCount = count; }

    private final List<LogMessage> history = new LinkedList<>();
    private final StringProperty logTextProperty = new SimpleStringProperty("");

    public void addMessage(LogMessage message) {
        String latestLogs;
        synchronized (history) {
            history.add(message);
            latestLogs = history
                    .subList(max(history.size() - shownLogsCount, 0), history.size())
                    .stream()
                    .map(Event::getPayload)
                    .collect(Collectors.joining("\n"));
        }
        Platform.runLater(() -> {
            logTextProperty.set(latestLogs);
        });
    }
    public List<LogMessage> getMessages() {
        return history;
    }
    public StringProperty logTextProperty() { return logTextProperty; }
}