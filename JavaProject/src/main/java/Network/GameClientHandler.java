package Network;

import Message.Message;

import java.io.Serializable;

/**
 * Interface for handling messages received by the client.
 * This acts as the logical interface for processing incoming messages from the server,
 * whether they arrive via RMI or sockets.
 * It is typically implemented by classes that define how to react to different types of messages.
 */
//
public interface GameClientHandler extends Serializable {

    /**
     * Called when a new message from the server is received.
     *
     * @param message the message to handle
     */

    void handleMessage(Message message);

}
