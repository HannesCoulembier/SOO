package devices;

import eventbroker.Event;
import eventbroker.EventBroker;
import eventbroker.EventListener;
import eventbroker.EventPublisher;
import logger.LogMessage;
import network.Network;
import org.json.JSONObject;
import widgets.SolarPanelPanel;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.InetAddress;
import java.util.UUID;

import static java.lang.Math.sin;

public class SolarPanelSimulator extends Thread implements EventListener {

    // Application fields
    static boolean programRunning = true;

    // Class fields
    private final UUID id;
    private final Network network;

    // State
    private boolean turnedOn;
    private Double getOutput() {
        if (turnedOn) {
            return sin((double) System.currentTimeMillis() /1000/2);
        }
        return 0.0;
    }

    private SolarPanelSimulator(InetAddress address, int port) {
        turnedOn = true;
        EventBroker.getEventBroker().addEventListener("Action", this);

        network = new Network();

        // Establish connection
        boolean connected;
        do {
            connected = network.connect(address, port);
            if (!connected) {
                try {
                    sleep(1000);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        } while (!connected);
        // We now have a connection on the network

        id = UUID.randomUUID();
    }

    @Override
    public void handleEvent(Event e) {
        System.out.println("Received event from eventbroker" + e);
    }

    @Override
    public void run() {
        while (programRunning) {
            String type = "StatusUpdate";
            JSONObject obj = new JSONObject();
            obj.put("id", id);
            obj.put("panelClass", SolarPanelPanel.class.getName());
            obj.put("stateClass", SolarPanelState.class.getName());
            obj.put("timeStamp", System.currentTimeMillis());
            obj.put("output", getOutput());
            obj.put("turnedOn", turnedOn);
            (new EventPublisher()).publishEvent(new Event(type, obj.toString()));

            try {
                sleep(1000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
        network.terminate();
    }

    public static void main(String[] args) throws IOException {

        EventBroker broker = EventBroker.getEventBroker();
        broker.start();

        SolarPanelSimulator sim1 = new SolarPanelSimulator(InetAddress.getLocalHost(), 1024);
        sim1.start();
//        SolarPanelSimulator sim2 = new SolarPanelSimulator(InetAddress.getLocalHost(), 1024);
//        sim2.start();

        while (!new BufferedReader(new InputStreamReader(System.in)).readLine().equals("stop"));
        programRunning = false;
    }
}
