package Network.Rmi;

import Network.*;
import Controller.Controller;
import Message.*;
import Network.ClientConnection;
import Network.RoomManager;

import java.io.Serializable;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.HashMap;
import java.util.Map;

/**
 * RMI-based implementation of the game server.
 * <p>
 * This class is bound to the RMI registry and exposed to clients, allowing them to send messages to the server
 * and register their remote client interface (for receiving messages).
 * <p>
 **/

public class GameServerImpl extends UnicastRemoteObject implements GameServerInterface, Serializable {

    public final RoomManager roomManager;

    /**
     * Constructs the RMI game server with the given RoomManager
     * @param roomManager the room manager that handles game rooms and controllers
     * @throws RemoteException if the export of the remote object fails
     */

    public GameServerImpl(RoomManager roomManager) throws RemoteException {
        super();
        this.roomManager = roomManager;
    }

    /**
     * Adds the given client to an existing room and registers it with the room's controller.
     *
     * @param client   the RMI client connection
     * @param username the nickname of the client
     * @param roomName the name of the room to join
     * @throws Exception if registration fails
     */
    public void joinRoom(ClientConnection client, String username, String roomName) throws Exception {

        GameRoom room = this.roomManager.getRoom(roomName);

        Controller controller = room.getController();

        controller.registerClient(((RmiClientConnection) client).getNickname(), (RmiClientConnection) client);

        System.out.println("[Server] " + username + " joined room '" + roomName + "'");
    }

    /**
     * Receives a message from the client and forwards it to the appropriate controller based on the room.
     * If the room doesn't exist and the message is a {@link JoinGameMessage}, a new room is created.
     *
     * @param message the message sent by the client
     * @param clientConnection the connection from which the message originates
     * @throws Exception if message delivery fails
     */

    @Override
    public void sendMessageToController(Message message, ClientConnection clientConnection) throws Exception {

            String roomName = ((RmiClientConnection)clientConnection).getRoomName();

            if (roomManager.roomExists(roomName))
            {
                     if (message instanceof JoinGameMessage)
                     {
                         if (roomManager.getGameRoom(roomName).checkMember(message.getSender()))
                         {
                             String new_username = message.getSender() + "_" + java.util.UUID.randomUUID().toString().replace("-", "").substring(0, 8);

                             System.out.println(new_username);

                             message.setUsername(new_username);
                             ((RmiClientConnection)clientConnection).setNickname(new_username);
                             GameClientInterface stub = ((RmiClientConnection) clientConnection).getConnectionClientStub();
                             stub.setNickname(new_username);
                             ((JoinGameMessage) message).setChanged(true);


                             this.roomManager.getRoom(roomName).addMember(((RmiClientConnection) clientConnection).getNickname());
                             this.joinRoom((RmiClientConnection) clientConnection, clientConnection.getNickname(), roomName);
                         }
                         else
                         {

                             this.roomManager.getRoom(roomName).addMember(((RmiClientConnection) clientConnection).getNickname());
                             this.joinRoom((RmiClientConnection) clientConnection, clientConnection.getNickname(), roomName);
                         }
                     }
            }
            else
            {
                if (message instanceof JoinGameMessage)
                {

                    this.roomManager.addGameRoom(roomName);
                    this.roomManager.getRoom(roomName).addMember(((RmiClientConnection) clientConnection).getNickname());
                    this.joinRoom((RmiClientConnection) clientConnection, clientConnection.getNickname(), roomName);
                }
            }

            Controller controller = this.roomManager.getRoom(roomName).getController();

            try {
                controller.onMessageReceived(message, clientConnection);
            } catch (Exception e) {
                System.out.println("[Server] Errore nella gestione del messaggio in room " + roomName + ": " + e.getMessage());
                e.printStackTrace();
            }
    }

    @Override
    public Map<String, GameRoom> getRooms() {
        return RoomManager.getRooms();
    }

}
