package logger;

import eventbroker.Event;

public class LogMessage extends Event {
    public static final String TYPE_LOG = "LOG";
    public LogMessage(String type, String payload) { super(type, payload); }
    public static LogMessage createLogMessageFromEvent(Event e) { return new LogMessage(e.getType(), e.getPayload()); }
}