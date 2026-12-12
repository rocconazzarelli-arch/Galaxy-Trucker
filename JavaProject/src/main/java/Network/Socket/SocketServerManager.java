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

/**
 * Manages the socket-based server for the game.
 * Listens for incoming client connections, accepts them, and delegates each to a new SocketClientConnection.
 * Also provides access to the RoomManager, which handles game rooms and their controllers.
 */
public class SocketServerManager extends Thread implements Serializable {
//
    private int port;
    private Map<String, SocketClientConnection> clients;
    public final RoomManager roomManager;
    private ServerSocket serverSocket;

    /**
     * Constructs a new SocketServerManager listening on the given port.
     *
     * @param port        the port number to listen on
     * @param roomManager the RoomManager responsible for managing game rooms
     */
    public SocketServerManager(int port, RoomManager roomManager) {
        this.port = port;
        this.roomManager = roomManager;
        this.clients = new HashMap<>();
    }

    /**
     * Creates and registers a new game room with the given name.
     * If a room with the same name already exists, it is not modified.
     *
     * @param gameRoom the name of the game room to add
     */
    public void addNewGameRoom(String gameRoom)
    {
        this.roomManager.addGameRoom(gameRoom);
    }

    public RoomManager getRoomManager()
    {
        return this.roomManager;
    }

    /**
     * Starts the server socket, listens for incoming connections,
     * and creates a new SocketClientConnection thread for each accepted client.
     */
    @Override
    public  void run() {
        try {
            serverSocket = new ServerSocket(port);
            System.out.println("[SocketServerManager] Listening on port " + port);

            while (true) {

                Socket clientSocket = serverSocket.accept();


                System.out.println("DEBUG [SocketServerManager] Connection accepted from: " + clientSocket.getRemoteSocketAddress());

                System.out.println("[SocketServerManager] Client connected: " + clientSocket.getInetAddress());

                SocketClientConnection newClientConn = new SocketClientConnection(clientSocket, null, this);//, ((SocketClient)clientSocket).getView());


                newClientConn.start();

            }

        } catch (Exception e) {
            System.err.println("[SocketServerManager] Server socket error: " + e.getMessage());
            e.printStackTrace();
        }
    }



}