package logger;

import smartmeter.Grabber;

public class LogManager {
    private final LogPanel logPanel = new LogPanel();
    public LogManager(Grabber grabber) {
        grabber.currentEventProperty().addListener((_,_,newEvent) -> {
            logPanel.getModel().addMessage(LogMessage.createLogMessageFromEvent(newEvent));
        });
    }
    public LogPanel getLogPanel() { return logPanel; }
}
