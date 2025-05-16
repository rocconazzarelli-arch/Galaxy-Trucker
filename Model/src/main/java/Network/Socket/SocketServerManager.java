package Network.Socket;

import Controller.Controller;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * SocketServerManager gestisce il ciclo di ascolto del server socket.
 * Per ogni nuova connessione, crea e avvia un SocketClientConnection.
 */
//
public class SocketServerManager extends Thread {
    private ServerSocket serverSocket;
    private final Controller controller;

    /**
     * Costruttore. Inizializza il server socket e stampa che la porta è in ascolto.
     */
    public SocketServerManager(int port, Controller controller) {
        this.controller = controller;
        try {
            this.serverSocket = new ServerSocket(port);
            System.out.println("[SocketServerManager] Listening on port " + port);
        } catch (IOException e) {
            System.out.println("[SocketServerManager] Error: " + e.getMessage());
        }
    }

    /**
     * Ciclo principale che accetta nuove connessioni e avvia un handler per ciascun client.
     */
    @Override
    public void run() {
        while (true) {
            try {
                Socket clientSocket = serverSocket.accept();
                System.out.println("[SocketServerManager] Client connected: " + clientSocket.getInetAddress());

                SocketClientConnection handler = new SocketClientConnection(clientSocket, controller);
                handler.start(); // Il client verrà registrato al primo JoinGameMessage
            } catch (IOException e) {
                System.out.println("[SocketServerManager] Error accepting connection: " + e.getMessage());
            }
        }
    }
}
