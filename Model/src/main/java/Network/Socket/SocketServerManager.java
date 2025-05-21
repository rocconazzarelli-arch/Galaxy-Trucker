package Network.Socket;

import Controller.Controller;
import Message.Message;
import Network.Socket.SocketClientConnection;

import java.io.ObjectInputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;

public class SocketServerManager extends Thread {

    private int port;
    private Controller controller;
    private Map<String, SocketClientConnection> clients;

    private ServerSocket serverSocket;

    public SocketServerManager(int port, Controller controller) {
        this.port = port;
        this.controller = controller;
        this.clients = new HashMap<>();
    }

    @Override
    public void run() {
        try {
            serverSocket = new ServerSocket(port);
            System.out.println("[SocketServerManager] Listening on port " + port);

            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("DEBUG [SocketServerManager] Connessione accettata da: " + clientSocket.getRemoteSocketAddress());

                System.out.println("[SocketServerManager] Client connected: " + clientSocket.getInetAddress());

                SocketClientConnection newClientConn = new SocketClientConnection(clientSocket, controller);

                newClientConn.start(); //avvia il thread di ascolto




            }

        } catch (Exception e) {
            System.err.println("[SocketServerManager] Server socket error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void listenClient(SocketClientConnection clientConn) {
        new Thread(() -> {
            try {
                ObjectInputStream in = new ObjectInputStream(clientConn.getSocket().getInputStream());

                while (true) {
                    Message msg = (Message) in.readObject();
                    System.out.println("DEBUG [SocketServerManager] Messaggio ricevuto da " + clientConn.getNickname() + ": " + msg.getType());

                    controller.onMessageReceived(msg, clientConn);
                }
            } catch (Exception e) {
                System.out.println("[SocketServerManager] Client " + clientConn.getNickname() + " disconnected or error: " + e.getMessage());
                clients.remove(clientConn.getNickname());
                try {
                    clientConn.getSocket().close();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        }).start();
    }
}
