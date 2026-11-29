package logger;

import grabber.Grabber;

public class LogManager {
    private final Grabber grabber = new Grabber();
    private final LogPanel logPanel = new LogPanel();
    public LogManager() {
        grabber.currentEventProperty().addListener((_,_,newEvent) -> {
            logPanel.getModel().addMessage(LogMessage.createLogMessageFromEvent(newEvent));
        });
    }
    public LogPanel getLogPanel() { return logPanel; }
}
