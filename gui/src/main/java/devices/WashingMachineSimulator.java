package devices;

import eventbroker.Event;
import eventbroker.EventBroker;
import eventbroker.EventListener;
import eventbroker.EventPublisher;
import network.Network;
import org.json.JSONObject;
import widgets.SolarPanelPanel;
import widgets.WashingMachinePanel;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.InetAddress;
import java.util.UUID;

import static java.lang.Math.max;
import static java.lang.Math.sin;

public class WashingMachineSimulator extends Thread implements EventListener {

    // Application fields
    static boolean programRunning = true;

    // Class fields
    private final UUID id;

    // State
    private boolean turnedOn;
    private Double getOutput() {
        if (turnedOn) {
            return -1.4;
        }
        return 0.0;
    }

    private WashingMachineSimulator(Network network, InetAddress address, int port) {
        turnedOn = false;
        EventBroker.getEventBroker().addEventListener("Action", this);

        id = UUID.randomUUID();

        // Establish self reviving connection (on a thread)
        new Thread(()->{
            try {
                network.connect(address, port, true, -1, 1000);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }).start();

    }

    @Override
    public void handleEvent(Event e) {
        JSONObject payload = new JSONObject(e.getPayload());
        String id = payload.getString("id");
        if (id.equals(this.id.toString())) {
            String action = payload.getString("action");
            if (action.equals("turnOn")) {
                turnedOn = true;
            }
            if (action.equals("turnOff")) {
                turnedOn = false;
            }
        }
    }

    @Override
    public void run() {
        while (programRunning) {
            String type = "StatusUpdate";
            JSONObject obj = new JSONObject();
            obj.put("id", id);
            obj.put("panelClass", WashingMachinePanel.class.getName());
            obj.put("stateClass", WashingMachineState.class.getName());
            obj.put("timeStamp", System.currentTimeMillis());
            obj.put("output", getOutput());
            obj.put("turnedOn", turnedOn);
            (new EventPublisher()).publishEvent(new Event(type, obj.toString()));

            try { sleep(1000); } catch (InterruptedException ex) { throw new UnsupportedOperationException("Interrupts not supported.", ex); }
        }
    }

    public static void main(String[] args) throws IOException {

        EventBroker broker = EventBroker.getEventBroker();
        broker.start();

        Network network = new Network();

        WashingMachineSimulator sim = new WashingMachineSimulator(network, InetAddress.getLocalHost(), 1024);
        sim.start();

        while (!new BufferedReader(new InputStreamReader(System.in)).readLine().equals("stop"));
        programRunning = false;
        network.terminate();
    }
}
