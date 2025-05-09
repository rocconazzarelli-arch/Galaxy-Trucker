package Network.socket;

import Message.Message;
import Network.ServerConnection;
import Network.rmi.GameClientHandler;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

/**
 * SocketClient si connette al server via socket, invia messaggi e riceve messaggi,
 * passando i messaggi ricevuti a un GameClientHandler (come per RMI).
 */
public class SocketClient implements ServerConnection, Runnable {
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private GameClientHandler handler; // L'handler condiviso con RMI
    private boolean running = true;

    /**
     * Costruttore del SocketClient
     *
     * @param serverAddress indirizzo del server
     * @param serverPort    porta del server
     * @param handler       handler per la gestione dei messaggi ricevuti
     * @throws IOException eccezione di connessione
     */
    public SocketClient(String serverAddress, int serverPort, GameClientHandler handler) throws IOException {
        this.handler = handler;
        this.socket = new Socket(serverAddress, serverPort);
        System.out.println("[SocketClient] Connesso al server: " + serverAddress + ":" + serverPort);

        // Creazione stream per invio e ricezione
        this.out = new ObjectOutputStream(socket.getOutputStream());
        this.in = new ObjectInputStream(socket.getInputStream());

        // Avvia il thread di ascolto per i messaggi
        new Thread(this).start();
    }

    /**
     * Metodo per inviare un messaggio al server
     *
     * @param message messaggio da inviare
     */
    @Override
    public void sendMessage(Message message) {
        try {
            out.writeObject(message);
            out.flush();
            System.out.println("[SocketClient] Messaggio inviato al server: " + message.getType());
        } catch (IOException e) {
            System.out.println("[SocketClient] Errore nell'invio del messaggio: " + e.getMessage());
            close();
        }
    }

    /**
     * Thread di ascolto: riceve messaggi dal server e li passa all'handler
     */
    @Override
    public void run() {
        try {
            while (running) {
                Message message = (Message) in.readObject();
                System.out.println("[SocketClient] Messaggio ricevuto: " + message.getType());

                // Passa il messaggio all'handler (uguale all'RMI handler)
                handler.handleMessage(message);
            }
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("[SocketClient] Connessione chiusa o errore: " + e.getMessage());
            close();
        }
    }

    /**
     * Chiude la connessione
     */
    private void close() {
        running = false;
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null) socket.close();
        } catch (IOException e) {
            System.out.println("[SocketClient] Errore durante la chiusura: " + e.getMessage());
        }
    }
}
