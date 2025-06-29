package Network.Rmi;

import Network.*;
import Controller.Controller;
import Message.*;
import Network.ClientConnection;
import Network.RoomManager;

import java.io.Serializable;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class GameServerImpl extends UnicastRemoteObject implements GameServerInterface, Serializable {

    public final RoomManager roomManager;

    public GameServerImpl(RoomManager roomManager) throws RemoteException {
        super();
        this.roomManager = roomManager;
    }


    public void addNewGameRoom(String gameRoom)
    {
        this.roomManager.addGameRoom(gameRoom);
    }

    /**
     * Non più utilizzato in modalità multi-partita.
     */
    @Override
    public void registerClient(String nickname, ClientConnection connection) throws Exception {
        throw new UnsupportedOperationException("Use joinRoom instead of registerClient for multi-game support.");
    }

    public RoomManager getRoomManager()
    {
        return this.roomManager;
    }

    /**
     * Permette al client di entrare in una stanza (game room).
     */
    public void joinRoom(ClientConnection client, String username, String roomName) throws Exception {

        GameRoom room = this.roomManager.getRoom(roomName);

        Controller controller = room.getController();

        // Registrazione del client all'interno della stanza
        controller.registerClient(((RmiClientConnection) client).getNickname(), (RmiClientConnection) client);

        System.out.println("[Server] " + username + " joined room '" + roomName + "'");
    }

    /**
     * Invia il messaggio al controller corretto in base alla stanza.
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

    /**
     * Invia un messaggio a tutti i client della stanza specificata.
     */

    /**
     * Metodo non più valido in modalità multi-stanza.
     */
    @Override
    public Controller getController() {
        throw new UnsupportedOperationException("Not available in multi-game mode. Use RoomManager to access controllers.");
    }
}
