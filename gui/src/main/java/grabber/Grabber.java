package grabber;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import org.json.JSONObject;
import eventbroker.Event;
import eventbroker.EventBroker;
import eventbroker.EventListener;
import network.Network;

import java.io.IOException;
import java.net.InetAddress;


public class Grabber implements EventListener {

    private final ObjectProperty<Event> currentEvent = new SimpleObjectProperty<>();
    public Event getCurrentEvent() {
        return currentEvent.get();
    }
    public void setCurrentEvent(Event event) {
        currentEvent.set(event);
    }
    public ObjectProperty<Event> currentEventProperty() {
        return currentEvent;
    }
    public Grabber() {
		// Create your PropertyChangeSupport
		// Register with the EventBroker
        EventBroker.getEventBroker().addEventListener(this);
    }

    public void handleEvent(Event e){
        System.out.println("GRABBER through call of handleEvent: " + e.getType() + " " + e.getPayload() + "");
		analyseEvent(e);
        setCurrentEvent(e);
    }

    public static void main(String[] args) throws IOException {
        Grabber grabber = new Grabber();
        EventBroker.getEventBroker().start();
        Network network = new Network(2024);
        network.connect(InetAddress.getLocalHost(), 1024);
    }

	// This method analyses an incoming event and registers its content in an inventory to keep track of the devices
	// (entitiez) that have been detected in the energy platform.
    private void analyseEvent(Event e) {
        JSONObject obj = new JSONObject(e.getPayload());
        String id = (String)obj.get("id");
        Entity entity = new Entity();
        entity.setId(id);
        Inventory.getInstance().addEntity(entity);
    }
}
