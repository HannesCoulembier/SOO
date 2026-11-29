package devices;

import eventbroker.EventBroker;
import eventbroker.EventPublisher;
import logger.LogMessage;
import network.Network;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.InetAddress;
import java.util.UUID;

import static java.lang.Math.sin;
import static java.lang.Thread.sleep;

public class SolarPanelSimulator {
    public static void main(String[] args) throws IOException {

        EventBroker broker = EventBroker.getEventBroker();
        broker.start();

        Network network = new Network();
        boolean connected = network.connect(InetAddress.getLocalHost(), 1024);
        while (!connected) {
            try {
                sleep(1000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            connected = network.connect(InetAddress.getLocalHost(), 1024);
        }

        final UUID id = UUID.randomUUID();

        final var ref = new Object() {
            boolean running = true;
        };
        Thread thread = new Thread(()->{
            while (ref.running) {
                String payload = "{id:'"+id+"', panelClass:'widgets.SolarPanelPanel', time:"+System.currentTimeMillis()+", output:"+sin((double) System.currentTimeMillis() /1000/2)+"}";
                System.out.println(payload);
                (new EventPublisher()).publishEvent(new LogMessage("INFO", payload));
                try {
                    sleep(1000);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        });
        thread.start();

        while (!new BufferedReader(new InputStreamReader(System.in)).readLine().equals("stop"));
        ref.running = false;

        network.terminate();
    }
}
