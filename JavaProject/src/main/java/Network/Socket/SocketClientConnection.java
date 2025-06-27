package Network.Socket;

import Controller.Controller;
import Message.*;
//import Message.JoinGameMessage;
import Network.ClientConnection;
import Message.PingMessage;
import Network.Rmi.GameServerImpl;
import Network.Rmi.GameServerInterface;
import View.TUI.TUI;


import java.io.*;
import java.net.Socket;

/**
 *Riceve i messaggi dal controller con notifyClient e li manda al client
 */
//
public class SocketClientConnection extends Thread  implements ClientConnection, Serializable{
    private Socket socket;
    private ObjectInputStream in;
    private ObjectOutputStream out;
    private Controller controller;
    private String nickname;
    private SocketServerManager socketServer;
    private String roomName;

    public SocketClientConnection(Socket socket, Controller controller, SocketServerManager socketServer) throws IOException {
        this.socket = socket;
        this.out = new ObjectOutputStream(socket.getOutputStream());
        this.out.flush();
        this.in = new ObjectInputStream(socket.getInputStream());
        this.socketServer = socketServer;
    }
    //


    public void run() {
        try {
            while (true) {

                Message message = (Message) in.readObject();
                System.out.println("[SocketClientConnection] Received: " + message.getType());

                if (message instanceof JoinGameMessage join) {

                    this.roomName = join.getRoomName();
                    this.nickname = join.getSender();

                    Controller controller;

                    if (this.socketServer.roomManager.roomExists(roomName))
                    {
                         this.socketServer.roomManager.getGameRoom(roomName).addMember(nickname);
                         controller = this.socketServer.roomManager.getGameRoom(roomName).getController();
                    }
                    else
                    {
                        this.socketServer.addNewGameRoom(roomName);
                        this.socketServer.roomManager.getGameRoom(roomName).addMember(nickname);
                        controller = this.socketServer.roomManager.getGameRoom(roomName).getController();

                    }

                    this.controller = this.socketServer.roomManager.getControllerByPlayer(nickname);

                    controller.registerClient(nickname, this);
                    System.out.println("[SocketClientConnection] Registered client: " + nickname);
                }

                System.out.println(message);
                this.controller.onMessageReceived(message, this);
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
            synchronized (out) {
                out.writeObject(message);
                out.flush();
            }
        } catch (IOException e) {
            System.err.println("[SocketClientConnection] ❌ Errore nell'invio del messaggio al client: " + e.getMessage());
            // Puoi anche loggare o notificare il controller/server per gestire la disconnessione del client
        }
    }


    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }

    public void setController(Controller controller) {
        this.controller = controller;
    }


    public String getRoomName() {
        return roomName;
    }

    public Controller getController() {
        return controller;
    }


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

    public SocketServerManager getServer() {
        return socketServer;
    }

    public Socket getSocket() {
        return this.socket;
    }

}
