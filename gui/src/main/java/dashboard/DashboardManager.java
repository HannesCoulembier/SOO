package dashboard;

import eventbroker.Event;
import grabber.Grabber;
import gui.WidgetPanel;
import javafx.collections.ObservableList;
import org.json.JSONObject;

import java.lang.reflect.InvocationTargetException;
import java.util.stream.Stream;

public class DashboardManager {
    private final DashboardPanel dashboardPanel = new DashboardPanel();
    public DashboardPanel getDashboardPanel() { return dashboardPanel; }

    public DashboardManager(Grabber grabber) {
        grabber.currentEventProperty().addListener((_,_,newEvent) -> {
            handleEvent(newEvent);
        });
    }

    private void handleEvent(Event e) {
        JSONObject obj = new JSONObject(e.getPayload());
        String id = (String)obj.get("id");

        ObservableList<WidgetPanel> widgets = dashboardPanel.getModel().getWidgets();
        Stream<String> ids = widgets.stream().map(WidgetPanel::getId);

        if (ids.noneMatch(i->{return i.equals(id); })) { // If no widget with this device-id is in the list
            String panelClass = (String)obj.get("panelClass");
            WidgetPanel panel = null;
            try {
                // See if the class specified by panelClass exists and interpret it as a WidgetPanel (needing id in constructor) then make it.
                panel = (WidgetPanel) Class.forName(panelClass).getDeclaredConstructor(String.class).newInstance(id);
            } catch (ClassNotFoundException | InvocationTargetException | InstantiationException | IllegalAccessException | NoSuchMethodException ex) {
                throw new RuntimeException(ex);
            }
            widgets.add(panel);
        }

        widgets.forEach(w-> {
            if (w.getId().equals(id)) {
                w.getModel().handleEvent(e);
            }
        });
    }
}
