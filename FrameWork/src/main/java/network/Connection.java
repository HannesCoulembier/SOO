package network;

import eventbroker.Event;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class Connection {
    private Thread receiverThread = null;
    private volatile boolean receiverThreadRunning;

    private final Socket s;
    private final ObjectInputStream socketIn;
    private final ObjectOutputStream socketOut;
    private final Network network;

    private Runnable callbackAfterClose = new Thread(()->{});

    public Connection(Socket socket, Network net) throws IOException {
        s = socket;
        socketOut = new ObjectOutputStream(s.getOutputStream());
        socketOut.flush();
        socketIn = new ObjectInputStream(s.getInputStream());
        isClosed = false;
        network = net;
    }
    public synchronized void send(Event e) throws IOException {
        socketOut.writeObject(e);
        socketOut.flush();
    }
    public void receive() {
        if (receiverThread == null) {
            receiverThread = new Thread(() -> {
                while (receiverThreadRunning) {
                    Event e = null;
                    try {
                        e = (Event) socketIn.readObject();
                    } catch (IOException | ClassNotFoundException ex) {
                        close();
                        break;
                    }
                    network.receiveConnectionEvent(e, this);
                }
            });
            receiverThreadRunning = true;
            receiverThread.start();
        }
    }
    public boolean isClosed = true;
    public synchronized void close() {
        if (isClosed) return;
        if (receiverThread != null)
            receiverThreadRunning = false;
        try {
            s.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        isClosed = true;
        System.out.println("Connection closed");
        this.callbackAfterClose.run();
    }

    public void setAfterClose(Runnable callback) {
        this.callbackAfterClose = callback;
    }
}
