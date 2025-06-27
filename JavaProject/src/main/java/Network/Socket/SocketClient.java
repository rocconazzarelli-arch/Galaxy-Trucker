package Network.Socket;

import Message.Message;
import Network.ClientConnection;
import Network.GameClientHandler;
import Message.PingMessage;
import Network.Rmi.GameServerImpl;


import java.io.*;
import java.net.Socket;

/**
 * SocketClient gestisce la comunicazione lato client verso il server socket.
 * Implementa ClientConnection per permettere alla TUI di inviare messaggi in modo uniforme (come con RMI).
 */
public class SocketClient implements ClientConnection, Runnable, Serializable {
    private Socket socket;
    private final ObjectOutputStream out;
    private final ObjectInputStream in;
    private final GameClientHandler handler;
    private String nickname;

    /**
     * Costruttore del client socket.
     * Si connette al server, apre i flussi di input/output e avvia il thread di ascolto.
     */
//
    public SocketClient(String address, int port, GameClientHandler handler, String nickname, String roomName) throws IOException {
        this.nickname = nickname;
        this.handler = handler;
        this.socket = new Socket(address, port);
        this.out = new ObjectOutputStream(socket.getOutputStream());
        this.out.flush();
        this.out.reset();
        this.in = new ObjectInputStream(socket.getInputStream());
        new Thread(this).start();

        System.out.println(" DEBUG [SocketClient] Connesso al server " + socket.getRemoteSocketAddress());

    }



    /**
     Invia un messaggio serializzato al server.
     **/
    //@Override
    public void sendMessageToServer(Message message) {
        try {
            out.writeObject(message);
            out.flush();
            out.reset();
        } catch (IOException e) {
            System.out.println("[SocketClient] Error sending message: " + e.getMessage());
        }
    }

    /**
     * Riceve un messaggio dal server e lo inoltra all'handler (GameClientHandlerImpl).
     */
    @Override
    public void notifyClient(Message message) {

        handler.handleMessage(message);

    }

    /**
     * Restituisce il nickname del client.
     */
    @Override
    public String getNickname() {
        return nickname;
    }

    @Override
    public void setNickname(String nickname) {
        this.nickname = nickname;
    }



    /**
     * Thread che ascolta continuamente i messaggi dal server.
     * Ogni messaggio ricevuto viene gestito dall'handler.
     */
    @Override
    public void run() {
        try {
            while (true) {
                Message msg = (Message) in.readObject();
                // (ping silenzioso che non va in handle message
                if (msg instanceof PingMessage) {
                    continue;
                }
                //gestione dei messaggi
                handler.handleMessage(msg);
            }
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("[SocketClient] Disconnected: " + e.getMessage());
        }
    }



    ////
    @Override
    public boolean ping() {
        try {
            out.writeObject(new PingMessage());
            out.flush();
            out.reset();
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    @Override
    public String getRoomName() {
        return "";
    }

}