package Network.Rmi;


import Controller.Controller;
import Message.Message;
import Network.ClientConnection;
import Network.GameRoom;
import Network.RoomManager;

import java.io.Serializable;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 *  Remote interface for the RMI-based game server.
 *  This interface is implemented by {@link GameServerImpl} and is used by clients to interact with the server
 *  in a distributed architecture. It defines methods for sending messages from the client to the server-side
 *  controller, enabling gameplay communication over RMI.
 */

public interface GameServerInterface extends Remote, Serializable {

    /**
     * Sends a message from a client to the appropriate game controller on the server.
     * The implementation uses the {@link RoomManager} to determine the correct room and controller
     * associated with the client connection.
     *
     * @param message the message to be handled by the server
     * @param clientConnection the client connection that sent the message
     * @throws Exception if the message cannot be delivered or processed
     */

    void sendMessageToController(Message message, ClientConnection clientConnection) throws Exception;

    /**
     * Retrieves a map of all active game rooms currently managed by the server.
     * Each entry maps a room name (as a String) to its corresponding {@link GameRoom} instance,
     * which contains information about the players and state of the game in that room.
     *
     * This method is primarily intended for administrative or debug purposes,
     * and may be used to monitor or list existing game rooms.
     *
     * @return a map where the keys are room names and the values are GameRoom objects
     */
    public Map<String, GameRoom> getRooms() throws RemoteException;;

}
