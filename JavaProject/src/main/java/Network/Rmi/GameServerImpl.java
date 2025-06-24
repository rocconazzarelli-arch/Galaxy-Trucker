package Network.Rmi;

import Network.*;
import Controller.Controller;
import Message.*;
import Network.ClientConnection;
import Network.RoomManager;
import Network.Socket.SocketClientConnection;

import javax.management.remote.rmi.RMIConnectionImpl;
import java.io.Serializable;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;

public class GameServerImpl extends UnicastRemoteObject implements GameServerInterface, Serializable {

    public final RoomManager roomManager;

    public GameServerImpl(Object o, Object object, RoomManager roomManager) throws RemoteException {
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

    /**
     * Permette al client di entrare in una stanza (game room).
     */
    public void joinRoom(ClientConnection client, String username, String roomName) throws Exception {

        GameRoom room = RoomManager.getOrCreateRoom(roomName);

        Controller controller = room.getController();

        // Registrazione del client all'interno della stanza
        controller.registerClient(username, (RmiClientConnection) client);

        // Notifica il controller dell'ingresso
        //controller.onMessageReceived(new JoinGameMessage(username, roomName), (ClientConnection) client);
//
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
                         this.roomManager.getRoom(roomName).addMember(((RmiClientConnection) clientConnection).getNickname());
                         this.joinRoom((RmiClientConnection) clientConnection, clientConnection.getNickname(), roomName);
                     }
            }
            else
            {
                     roomManager.addGameRoom(roomName);
                     this.roomManager.getRoom(roomName).addMember(((RmiClientConnection) clientConnection).getNickname());
                     this.joinRoom((RmiClientConnection) clientConnection, clientConnection.getNickname(), roomName);
            }

            Controller controller = RoomManager.getRoom(roomName).getController();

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
    /*
    @Override
    public void broadcast(Message message) throws RemoteException {

        String nickname = message.getSender();

        // Cerca la room che contiene il nickname del sender
        String roomName = roomManager.getRoomNameByPlayer(nickname);

        if (roomName == null) {
            System.out.println("[Server] Impossibile trovare la room per il giocatore: " + nickname);
            return;
        }

        Controller controller = RoomManager.getRoom(roomName).getController();
        for (ClientConnection client : controller.getConnectedClients().values()) {
            client.notifyClient(message);
        }
    }
    */


    /**
     * Restituisce la lista dei nomi delle stanze attive.
     */
    public List<String> listRooms() throws RemoteException {
        return RoomManager.listRooms();
    }

    /**
     * Metodo non più valido in modalità multi-stanza.
     */
    @Override
    public Controller getController() {
        throw new UnsupportedOperationException("Not available in multi-game mode. Use RoomManager to access controllers.");
    }
}
