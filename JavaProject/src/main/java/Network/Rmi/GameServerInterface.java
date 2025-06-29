package Network.Rmi;


import Controller.Controller;
import Message.Message;
import Network.ClientConnection;
import Network.RoomManager;

import java.io.Serializable;
import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 *  Remote interface for the RMI-based game server.
 *  This interface is implemented by {@link GameServerImpl} and is used by clients to interact with the server
 *  in a distributed architecture. It defines methods for sending messages from the client to the server-side
 *  controller, enabling gameplay communication over RMI.
 */

public interface GameServerInterface extends Remote, Serializable {
//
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

}
