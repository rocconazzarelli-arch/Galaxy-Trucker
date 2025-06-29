package Network;

import Message.Message;
import Network.Rmi.*;
import java.io.Serializable;

/**
 * A unified interface that represents a connection between the server (controller) and a client.
 * This interface abstracts away whether the client is connected via RMI or sockets,
 * allowing the server-side logic to communicate with all clients in the same way.
 */

public interface ClientConnection extends Serializable {

    /**
     * Sends a message from the server (controller) to the client.
     * @param message the message to send to the client
     */
    void notifyClient(Message message);

    /**
     * Sends a message from the client to the server.
     *
     * @param message the message to send to the server
     */
    void sendMessageToServer(Message message);
    /**
     * Returns the name of the room this client belongs to.
     *
     * @return the room name
     */
    String getRoomName();
    /**
     * Returns the nickname of the client.
     *
     * @return the nickname
     */
    String getNickname();

    /**
     * Sets the nickname of the client.
     *
     * @param nickname the nickname to set
     */
    void setNickname(String nickname);

/**
 *
 */
}
