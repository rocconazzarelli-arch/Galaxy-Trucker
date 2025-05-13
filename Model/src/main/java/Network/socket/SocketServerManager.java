package Network.socket;

import Controller.Controller;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 *accetta connessioni e crea e avvia un handler
 *
 *
 */
public class SocketServerManager extends Thread {
    private ServerSocket serverSocket;
    private Controller controller;

    public SocketServerManager(int port, Controller controller) {
        this.controller = controller;
        try {
            this.serverSocket = new ServerSocket(port);
            System.out.println("[SocketServerManager] Listening on port " + port);
        } catch (IOException e) {
            System.out.println("[SocketServerManager] Error: " + e.getMessage());
        }
    }

    @Override
    public void run() {
        while (true) {
            try {
                Socket clientSocket = serverSocket.accept();
                System.out.println("[SocketServerManager] Client connected: " + clientSocket.getInetAddress());

                SocketClientConnection handler = new SocketClientConnection(clientSocket, controller);
                handler.start(); // si registra autonomamente quando riceve il primo messaggio
            } catch (IOException e) {
                System.out.println("[SocketServerManager] Error accepting connection: " + e.getMessage());
            }
        }
    }
}
