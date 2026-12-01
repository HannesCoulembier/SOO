package smartmeter;

import eventbroker.Event;
import eventbroker.EventBroker;
import eventbroker.EventPublisher;
import network.Network;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class SmartMeter extends EventPublisher {

    private Network smartNetwork;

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
        smartNetwork = new Network(port);

        grabber.currentEventProperty().addListener((_,_,e)->{
            String payload = getTotalStateAsJSON().toString();
            if (!e.getType().equals("Show"))
                publishEvent(new Event("Show", payload));
        });
    }

    public void terminate() {
        smartNetwork.terminate();
    }

    static void main(String[] args) throws IOException, InterruptedException {

        EventBroker.getEventBroker().start();
        SmartMeter smartMeter = new SmartMeter(1024);

        while (!new BufferedReader(new InputStreamReader(System.in)).readLine().equals("stop"));
        smartMeter.terminate();
        EventBroker.getEventBroker().stop();
    }
}
