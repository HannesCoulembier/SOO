package network;

import eventbroker.Event;
import eventbroker.EventBroker;
import eventbroker.EventListener;
import eventbroker.EventPublisher;

import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Iterator;

import static java.lang.Thread.sleep;

public class Network extends EventPublisher implements EventListener {
    private ConnectionListener conListener = null;
    private final ArrayList<Connection> connections = new ArrayList<>();
    private final Object connections_lock = new Object();

    private boolean running;

    public Network() {
        EventBroker e = EventBroker.getEventBroker();
        e.addEventListener(this);
        running = true;
        System.out.println("Opened Network as a client");
    }
    public Network(int serverPort) throws IOException, IllegalArgumentException {
        EventBroker e = EventBroker.getEventBroker();
        e.addEventListener(this);

        conListener = new ConnectionListener(this, serverPort);
        conListener.start();
        running = true;
        System.out.println("Opened Network as a server");
    }
    public void connect(InetAddress address, int port) throws IOException, IllegalArgumentException, NullPointerException {
        connect(address, port, false, 1, 1000);
    }
    public void connect(InetAddress address, int port, boolean stayAlive, int attempts, int intervalMs) throws IOException, IllegalArgumentException, NullPointerException {
        IOException lastException = null;
        for (int i = 0; (i < attempts || attempts < 0) && running; i++) {
            Socket socket;
            try {
                socket = new Socket(address, port);
            } catch (IOException e) {
                System.out.println("Failed opening socket, retrying in "+intervalMs+" ms. Attempt " + (i+1));
                lastException = e;
                try { sleep(intervalMs); } catch (InterruptedException ex) { throw new UnsupportedOperationException("Interrupts not supported.", ex); }
                if (!running) return;
                continue;
            }
            Connection con = new Connection(socket, this);
            if (stayAlive) {
                con.setAfterClose(()->{
                    if (!running) return;
                    System.out.println("Reconnecting...");
                    try {
                        connect(address, port, stayAlive, attempts, intervalMs);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                });
            }
            synchronized (connections_lock) {
                connections.add(con);
            }
            con.receive();
            System.out.println("Successfully connected");
            return;
        }
        if (running)
            throw lastException;
    }

    public void connect(Socket socket) throws IOException {
        Connection con = new Connection(socket, this);
        synchronized (connections_lock) {
            connections.add(con);
        }
        con.receive();
        System.out.println("Successfully connected");
    }

    public void terminate() {
        running = false;
        if (conListener != null)
            conListener.terminate();
        synchronized (connections_lock) {
            for (Connection con : connections) {
                if (!con.isClosed) {
                    con.close();
                }
            }
        }
        System.out.println("Terminated Network");
    }

    public void receiveConnectionEvent(Event e, Connection c) {
        this.publishEvent(e);
        synchronized (connections_lock) {
            connections.removeIf(cons -> cons.isClosed);
            for (Connection cons : connections) {
                if (cons != c) {
                    try {
                        cons.send(e);
                    } catch (IOException _) {
                        cons.close();
                    }
                }
            }
        }
    }

    @Override
    public void handleEvent(Event e) {
        synchronized (connections_lock) {
            Iterator<Connection> it = connections.iterator();
            while (it.hasNext()) {
                Connection con = it.next();
                if (con.isClosed) {
                    it.remove();
                    continue;
                }
                try {
                    con.send(e);
                } catch (IOException ex) {
                    if (con.isClosed) {
                        it.remove();
                        return;
                    }
                    throw new RuntimeException(ex);
                }
            }
        }
    }
}
