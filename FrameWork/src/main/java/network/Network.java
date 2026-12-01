package network;

import eventbroker.Event;
import eventbroker.EventBroker;
import eventbroker.EventListener;
import eventbroker.EventPublisher;

import java.io.EOFException;
import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Iterator;

public class Network extends EventPublisher implements EventListener {
    private ConnectionListener conListener = null;
    private final ArrayList<Connection> connections = new ArrayList<>();
    private final Object connections_lock = new Object();

    public Network() {
        System.out.println("Opening Network as a client");
        EventBroker e = EventBroker.getEventBroker();
        e.addEventListener(this);
    }
    public Network(int serverPort) throws IOException, IllegalArgumentException {
        System.out.println("Opening Network as a server");
        EventBroker e = EventBroker.getEventBroker();
        e.addEventListener(this);

        conListener = new ConnectionListener(this, serverPort);
        conListener.start();
    }

    public boolean connect(InetAddress address, int port) {
        Socket socket;
        try {
            socket = new Socket(address, port);
        } catch (IOException e) {
            System.out.println("Couldn't connect to "+address+" at port: "+port);
            return false;
        }
        return connect(socket);
    }

    public boolean connect(Socket socket) {
        Connection con;
        try {
            con = new Connection(socket, this);
        } catch (EOFException e) { // Socket closed other side right after accepting, causing EOF exception when getting the streams
            System.out.println("Failed to connect: Socket closed");
            return false;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        synchronized (connections_lock) {
            connections.add(con);
        }
        con.receive();
        return true;
    }

    public void terminate() {
        if (conListener != null)
            conListener.terminate();
        synchronized (connections_lock) {
            for (Connection con : connections) {
                if (!con.isClosed) {
                    con.close();
                    continue;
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
                    } catch (IOException ex) {
                        throw new RuntimeException(ex);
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
                    throw new RuntimeException(ex);
                }
            }
        }
    }
}
