package Network.Socket;

import Controller.Controller;
import Message.*;
//import Message.JoinGameMessage;
import Network.ClientConnection;
import Message.PingMessage;
import Network.GameRoom;
import Network.Rmi.GameClientInterface;
import Network.Rmi.GameServerImpl;
import Network.Rmi.GameServerInterface;
import Network.Rmi.RmiClientConnection;
import Network.RoomManager;
import View.TUI.TUI;


import java.io.*;
import java.net.Socket;
import java.util.Map;

import View.*;


/**
 * Represents the server-side connection with a single client in a socket-based setup.
 * This class receives messages from the client, registers the player, and forwards messages to the game controller.
 * It also allows the controller to send messages back to the client using `notifyClient`.
 */
public class SocketClientConnection extends Thread  implements ClientConnection, Serializable{
    private Socket socket;
    private ObjectInputStream in;
    private ObjectOutputStream out;
    private Controller controller;
    private String nickname;
    private SocketServerManager socketServer;
    private String roomName;


    /**
     * Constructs a new SocketClientConnection and sets up input/output streams for communication.
     *
     * @param socket        the client's socket
     * @param controller    the game controller (initially may be null, assigned after join)
     * @param socketServer  the reference to the socket server manager
     * @throws IOException if stream creation fails
     */

    public SocketClientConnection(Socket socket, Controller controller, SocketServerManager socketServer) throws IOException {
        this.socket = socket;
        this.out = new ObjectOutputStream(socket.getOutputStream());
        this.out.flush();
        this.in = new ObjectInputStream(socket.getInputStream());
        this.socketServer = socketServer;
        //this.view = view;
    }

    /**
     * Main loop that listens for incoming messages from the client.
     * It handles player registration via JoinGameMessage, and delegates all messages to the controller.
     */
    @Override
    public void run() {
        try {
            while (true) {

                Message message = (Message) in.readObject();
                //System.out.println("[SocketClientConnection] Received: " + message.getType());


                if (message instanceof JoinGameMessage join) {

                    String roomName = join.getRoomName();
                    this.nickname = join.getSender();

                    if (this.socketServer.roomManager.roomExists(roomName))
                    {

                        if (this.socketServer.roomManager.getGameRoom(roomName).checkMember(message.getSender()))
                        {

                            String new_username = message.getSender() + "_" + java.util.UUID.randomUUID().toString().replace("-", "").substring(0, 8);

                            System.out.println(new_username);
                            message.setUsername(new_username);
                            this.nickname = new_username;
                            ((JoinGameMessage) message).setChanged(true);

                        }

                        this.socketServer.roomManager.getGameRoom(roomName).addMember(this.nickname);
                        this.controller = this.socketServer.roomManager.getGameRoom(roomName).getController();

                    }
                    else
                    {

                        this.socketServer.addNewGameRoom(roomName);
                        this.socketServer.roomManager.getGameRoom(roomName).addMember(this.nickname);
                        this.controller = this.socketServer.roomManager.getGameRoom(roomName).getController();

                    }



                    this.controller.registerClient(this.nickname, this);
                    System.out.println("[SocketClientConnection] Registered client: " + this.nickname);
                }

                //System.out.println(message);
                this.controller.onMessageReceived(message, this);
            }
        } catch (Exception e) {
            System.out.println("[SocketClientConnection] Disconnected: " + e.getMessage());
        }
    }

    /**
     * Not used on the server side. Clients do not send messages using this method.
     *
     * @param message ignored
     */

    @Override
    public void sendMessageToServer(Message message) {
        // not used for server-side connection
    }

    /**
     * Sends a message to the connected client.
     * Called by the controller when it needs to notify the client.
     *
     * @param message the message to send
     */
    @Override

    public void notifyClient(Message message) {
        try {
            {
                out.writeObject(message);
                out.flush();
            }
        } catch (IOException e) {
            System.err.println("[SocketClientConnection] ❌ Error while sending the message to the client: " + e.getMessage());
            // You can also log, or notify the controller/server, to handle the disconnection of the client
        }
    }

    /** Sets the player's nickname */
    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    /** Sets the room name */
    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }

    /** Sets the controller instance */
    public void setController(Controller controller) {
        this.controller = controller;
    }

    /** Returns the room name */
    public String getRoomName() {
        return roomName;
    }

    /** Returns the controller handling this client */
    public Controller getController() {
        return controller;
    }

    /** Returns the nickname of the connected client */
    public String getNickname() {
        return nickname;
    }

    /** Returns the reference to the socket server manager */
    public SocketServerManager getServer() {
        return socketServer;
    }

    /** Returns the socket used by this connection */
    public Socket getSocket() {
        return this.socket;
    }

    public Map<String, GameRoom> getRooms() {
        return RoomManager.getRooms();
    }


}
