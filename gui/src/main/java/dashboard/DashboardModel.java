package dashboard;

import eventbroker.Event;
import eventbroker.EventListener;
import gui.WidgetPanel;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class DashboardModel implements EventListener {

    private final ObservableList<WidgetPanel> widgets = FXCollections.observableArrayList();
    public ObservableList<WidgetPanel> getWidgets() {
        return widgets;
    }

    @Override
    public void handleEvent(Event e) {

    }
}
