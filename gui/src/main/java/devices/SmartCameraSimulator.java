package devices;

import eventbroker.Event;
import eventbroker.EventBroker;
import eventbroker.EventListener;
import eventbroker.EventPublisher;
import network.Network;
import org.json.JSONArray;
import org.json.JSONObject;
import smartmeter.SmartCameraState;
import widgets.SmartCameraPanel;

import java.io.*;
import java.net.InetAddress;
import java.net.URISyntaxException;
import java.util.List;
import java.util.UUID;

public class SmartCameraSimulator extends Thread implements EventListener {
    static private String whiteURI = "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAIAAACQd1PeAAAADElEQVR4nGP4//8/AAX+Av4N70a4AAAAAElFTkSuQmCC";

    // Application fields
    static boolean programRunning = true;

    // Class fields
    private final UUID id;

    // State
    private boolean turnedOn;

    private final List<String> frames;
    private int frameIndex = 0;
    private String getOutput() {
        if (!turnedOn) {
            frameIndex = 0; // Wouldn't happen in a real camera ofc, but resets the video
            return whiteURI;
        }
        String currentFrame = frames.get(frameIndex);
        frameIndex++;
        frameIndex %= frames.size();
        return currentFrame;
    }

    private SmartCameraSimulator(Network network, InetAddress address, int port) {
        turnedOn = false;
        EventBroker.getEventBroker().addEventListener("Action", this);

        id = UUID.randomUUID();
        try {
            File file = new File(getClass().getResource("bad_apple_frames.json").toURI());
            FileReader fileReader = new FileReader(file);
            List<String> lines = fileReader.readAllLines();
            JSONArray jsonFrames = new JSONArray(lines.getFirst());
            frames = jsonFrames.toList().stream().map(e->{return (String)e;}).toList();
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (URISyntaxException e) {
            throw new RuntimeException(e);
        }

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
            String type = "VisualUpdate";
            JSONObject obj = new JSONObject();
            obj.put("id", id);
            obj.put("panelClass", SmartCameraPanel.class.getName());
            obj.put("stateClass", SmartCameraState.class.getName());
            obj.put("timeStamp", System.currentTimeMillis());
            obj.put("output", getOutput());
            obj.put("turnedOn", turnedOn);
            (new EventPublisher()).publishEvent(new Event(type, obj.toString()));

            int FPS = 1000/30;
            try { sleep(FPS); } catch (InterruptedException ex) { throw new UnsupportedOperationException("Interrupts not supported.", ex); }
        }
    }

    public static void main(String[] args) throws IOException {

        EventBroker broker = EventBroker.getEventBroker();
        broker.start();

        Network network = new Network();

        SmartCameraSimulator sim = new SmartCameraSimulator(network, InetAddress.getLocalHost(), 1024);
        sim.start();

        while (!new BufferedReader(new InputStreamReader(System.in)).readLine().equals("stop"));
        programRunning = false;
        network.terminate();
    }
}
