package logger;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

import java.awt.*;
import java.util.LinkedList;
import java.util.List;

public class LogModel {

    private final List<LogMessage> history = new LinkedList<>();
    private final StringProperty logTextProperty = new SimpleStringProperty("");

    public void addMessage(LogMessage message) {
        history.add(message);
        Platform.runLater(() -> {
            logTextProperty.set(logTextProperty.get() + message.getPayload() + "\n");
        });
    }
    public List<LogMessage> getMessages() {
        return history;
    }
    public StringProperty logTextProperty() { return logTextProperty; }
}