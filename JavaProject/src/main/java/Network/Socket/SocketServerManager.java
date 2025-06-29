package Network.Socket;

import Controller.Controller;
import Message.*;
import Network.RoomManager;
import Network.Socket.SocketClientConnection;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;

public class SocketServerManager extends Thread implements Serializable {

    private int port;
    private Map<String, SocketClientConnection> clients;
    public final RoomManager roomManager;

    private ServerSocket serverSocket;

    public SocketServerManager(int port, RoomManager roomManager) {
        this.port = port;
        this.roomManager = roomManager;
        this.clients = new HashMap<>();
    }
//
    public void addNewGameRoom(String gameRoom)
    {
        this.roomManager.addGameRoom(gameRoom);
    }

    public RoomManager getRoomManager()
    {
        return this.roomManager;
    }

    @Override
    public  void run() {
        try {
            serverSocket = new ServerSocket(port);
            System.out.println("[SocketServerManager] Listening on port " + port);

            while (true) {

                Socket clientSocket = serverSocket.accept();


                System.out.println("DEBUG [SocketServerManager] Connessione accettata da: " + clientSocket.getRemoteSocketAddress());

                System.out.println("[SocketServerManager] Client connected: " + clientSocket.getInetAddress());

                SocketClientConnection newClientConn = new SocketClientConnection(clientSocket, null, this);//, ((SocketClient)clientSocket).getView());

                // Avvia il thread di ascolto messaggi
                newClientConn.start();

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

                    Controller controller = roomManager.getControllerByPlayer(clientConn.getNickname());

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