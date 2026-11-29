package dashboard;

import gui.WidgetPanel;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class DashboardModel {

    private final ObservableList<WidgetPanel> widgets = FXCollections.observableArrayList();
    public ObservableList<WidgetPanel> getWidgets() {
        return widgets;
    }
}
