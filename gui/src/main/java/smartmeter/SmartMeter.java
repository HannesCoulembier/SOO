package smartmeter;

import eventbroker.Event;
import eventbroker.EventBroker;
import eventbroker.EventPublisher;
import network.Network;
import org.json.JSONObject;

import java.io.IOException;

public class SmartMeter extends EventPublisher {

    private JSONObject getTotalStateAsJSON() {
        JSONObject obj = new JSONObject();
        Inventory.getInstance().getDetectedDevices().forEach(device -> {
            JSONObject deviceState = device.getStateAsJSON(20);
            obj.append("devices", deviceState);
        });
        return obj;
    }

    public SmartMeter(int port) throws IOException {
        Grabber grabber = new Grabber();
        EventBroker.getEventBroker().start();
        Network smartNetwork = new Network(port);

        grabber.currentEventProperty().addListener((_,_,e)->{
            String payload = getTotalStateAsJSON().toString();
            if (!e.getType().equals("Show"))
                publishEvent(new Event("Show", payload));
        });
    }

    static void main(String[] args) throws IOException, InterruptedException {

        SmartMeter smartMeter = new SmartMeter(1024);
    }
}
