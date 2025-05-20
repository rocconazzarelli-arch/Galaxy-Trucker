package Network.Socket;

import Controller.Controller;
import Message.*;
//import Message.JoinGameMessage;
import Network.ClientConnection;
import Message.PingMessage;
import View.TUI.TUI;


import java.io.*;
import java.net.Socket;

/**
 *Riceve i messaggi dal controller con notifyClient e li manda al client
 */
//
public class SocketClientConnection extends Thread implements ClientConnection {
    private Socket socket;
    private ObjectInputStream in;
    private ObjectOutputStream out;
    private Controller controller;
    private String nickname;
    private TUI tui;

    public SocketClientConnection(Socket socket, Controller controller) throws IOException {
        this.socket = socket;
        this.controller = controller;
        this.in = new ObjectInputStream(socket.getInputStream());
        this.out = new ObjectOutputStream(socket.getOutputStream());
    }

//
    @Override
    public void run() {
        try {
            while (true) {
                Message message = (Message) in.readObject();
                System.out.println("[SocketClientConnection] Received: " + message.getType());

                if (nickname == null && message instanceof JoinGameMessage join) {
                    this.nickname = join.getNickname();
                    controller.registerClient(nickname, this);
                    System.out.println("[SocketClientConnection] Registered client: " + nickname);
                }

                controller.onMessageReceived(message, this);
            }
        } catch (Exception e) {
            System.out.println("[SocketClientConnection] Disconnected: " + e.getMessage());
        }
    }

    @Override
    public void sendMessageToServer(Message message) {
        // not used for server-side connection
    }

    @Override
    public void notifyClient(Message message) {
        try {
            out.writeObject(message);
            out.flush();
        } catch (IOException e) {
            System.out.println("[SocketClientConnection] Error sending message: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public String getNickname() {
        return nickname;
    }

    @Override
    public boolean ping() {
        try {
            out.writeObject(new PingMessage());
            out.flush();
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public Socket getSocket() {
        return this.socket;
    }


}
