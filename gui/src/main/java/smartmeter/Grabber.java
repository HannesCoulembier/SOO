package smartmeter;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import org.json.JSONObject;
import eventbroker.Event;
import eventbroker.EventBroker;
import eventbroker.EventListener;

import java.lang.reflect.Constructor;

public class Grabber implements EventListener {

    private final ObjectProperty<Event> currentEvent = new SimpleObjectProperty<>();
    public Event getCurrentEvent() {
        return currentEvent.get();
    }
    public ObjectProperty<Event> currentEventProperty() {
        return currentEvent;
    }
    public Grabber() {
        EventBroker.getEventBroker().addEventListener(this);
    }

    public void handleEvent(Event e){
	    addEventToInventory(e);
        currentEvent.set(e);
    }

	// This method registers an incoming event in an inventory to keep track of the devices that have been detected
    private void addEventToInventory(Event e) {
        if (e.getType().equals("StatusUpdate") || e.getType().equals("VisualUpdate")) {
            JSONObject obj = new JSONObject(e.getPayload());
            String id = (String)obj.get("id");
            String stateClass = (String)obj.get("stateClass");
            String panelClass = (String)obj.get("panelClass");

            final Constructor<?> constructor;
            try {
                constructor = Class.forName(stateClass).getDeclaredConstructor(String.class, String.class);
            } catch (NoSuchMethodException | ClassNotFoundException ex) {
                throw new RuntimeException(ex);
            }

            SmartDeviceState ent;
            try {
                ent = Inventory.getInstance().getOrCreateDevice(id, ()->{
                    return (SmartDeviceState)constructor.newInstance(id, panelClass);
                });
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
            ent.appendStateFromJSON(obj);
        }
    }
}
