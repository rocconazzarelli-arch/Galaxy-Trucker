package Network.Socket;

import Message.Message;
import Network.ClientConnection;
import Network.GameClientHandler;
import Message.PingMessage;
import Network.Rmi.GameServerImpl;


import java.io.*;
import java.net.Socket;
import View.*;


/**
 * SocketClient manages client-side communication over a socket connection.
 * <p>
 * It implements {@link ClientConnection} so that the TUI or GUI can send messages
 * in a unified way, regardless of whether the communication is via socket or RMI.
 */

public class SocketClient implements ClientConnection, Runnable, Serializable {
    private Socket socket;
    private final ObjectOutputStream out;
    private final ObjectInputStream in;
    private final GameClientHandler handler;
    private String nickname;
    private String roomName;
    //private View view;

    /**
     * Constructs a SocketClient that connects to the server at the given address and port.
     * It initializes the I/O streams and starts a background thread to listen for incoming messages.
     *
     **/
    public SocketClient(String address, int port, GameClientHandler handler, String nickname, String roomName) throws IOException {
        this.nickname = nickname;
        this.handler = handler;
        this.socket = new Socket(address, port);
        this.out = new ObjectOutputStream(socket.getOutputStream());
        this.out.flush();
        this.in = new ObjectInputStream(socket.getInputStream());
        new Thread(this).start();

        System.out.println(" DEBUG [SocketClient] Connesso al server " + socket.getRemoteSocketAddress());

    }

    /**
     * Sends a serialized message to the server.
     *
     * @param message the message to send
     */

    //@Override
    public void sendMessageToServer(Message message) {
        try {
            out.writeObject(message);
            out.flush();
        } catch (IOException e) {
            System.out.println("[SocketClient] Error sending message: " + e.getMessage());
        }
    }

    /**
     * This method is unused in the socket-based implementation.
     * The socket client receives messages through the `run()` method.
     *
     * @param message the message (ignored)
     */

    @Override
    public void notifyClient(Message message) {

        handler.handleMessage(message);

    }

    /**
     * Returns the nickname associated with this client.
     *
     * @return the client's nickname
     */
    @Override
    public String getNickname() {
        return nickname;
    }

    /**
     * Sets the nickname for this client.
     *
     * @param nickname the nickname to set
     */
    @Override
    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    /**
     * Continuously listens for incoming messages from the server.
     * Each message is delegated to the {@link GameClientHandler}.
     */
    @Override
    public void run() {
        try {
            while (true) {
                Message msg = (Message) in.readObject();

                //gestione dei messaggi
                handler.handleMessage(msg);
            }
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("[SocketClient] Disconnected: " + e.getMessage());
        }
    }

    /**
     * Returns the room name associated with the client.
     * Not used in the socket implementation, so returns an empty string.
     *
     * @return an empty string
     */
    @Override
    public String getRoomName() {
        return "";
    }

}