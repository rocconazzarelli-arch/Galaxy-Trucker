package Network.socket;

import Message.Message;
import Network.ClientConnection;
import Network.GameClientHandler;
import Network.rmi.GameClientImpl;

import java.io.*;
import java.net.Socket;

/**
 * Gestisce comunicazione con il server socket invia e riceve oggetti Message
 * si connette alla porta e apre un output e input stream per inviare o
 * ricevere messaggi
 * Ogni messaggio ricevuto dal server lo passa all'handler che lo inoltra
 * alla tui
 *
 */

public class SocketClient implements ClientConnection, Runnable {
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private GameClientHandler handler;
    private String nickname;

    public SocketClient(String serverAddress, int port, GameClientHandler handler, String nickname) throws IOException {
        this.handler = handler;
        this.nickname = nickname;
        this.socket = new Socket(serverAddress, port);
        this.out = new ObjectOutputStream(socket.getOutputStream());
        this.in = new ObjectInputStream(socket.getInputStream());
        new Thread(this).start();
        System.out.println("[SocketClient] Connected to server.");
    }

    @Override
    public void sendMessageToServer(Message message) {
        try {
            out.writeObject(message);
            out.flush();
        } catch (IOException e) {
            System.out.println("[SocketClient] Error sending message: " + e.getMessage());
        }
    }

    @Override
    public void notifyClient(Message message) {
        handler.handleMessage(message);
    }

    @Override
    public String getNickname() {
        return nickname;
    }

    @Override
    public void setRmiClient(GameClientImpl client) {
        // not used for socket
    }

    @Override
    public void run() {
        try {
            while (true) {
                Message message = (Message) in.readObject();
                System.out.println("[SocketClient] Message received: " + message.getType());
                handler.handleMessage(message);
            }
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("[SocketClient] Connection closed.");
        }
    }
}
