package devices;

import eventbroker.EventBroker;
import eventbroker.EventPublisher;
import logger.LogMessage;
import network.Network;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.InetAddress;

public class EventGenerator {
    public static void main(String[] args) throws IOException {

        EventBroker broker = EventBroker.getEventBroker();
        broker.start();

        Network network = new Network();
        network.connect(InetAddress.getLocalHost(), 1024);

        BufferedReader consoleInput;
        String log = "";
        do {
				// read in a name
				System.out.println("Enter a log: ");
				consoleInput = new BufferedReader(new InputStreamReader(System.in));
				log = consoleInput.readLine();

				if (!(log.equals("stop"))) {
                    (new EventPublisher()).publishEvent(new LogMessage("INFO", log));
				}
			} while (!(log.equals("stop")));
        network.terminate();
    }
}
