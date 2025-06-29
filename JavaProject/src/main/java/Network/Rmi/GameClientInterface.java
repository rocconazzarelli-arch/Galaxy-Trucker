package Network.Rmi;
//interfaccia usata dal server per interagire con il client

import Message.Message;

import java.io.Serializable;
import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * This interface is used by the server (via the Controller) to send messages to an RMI client.
 * It represents the remote object that the client exposes to receive server-side messages.
 * The server calls {@code notify(...)} when it wants to deliver a message to the client using the handler.
 * Implemented by {@link GameClientImpl}.
 */

public interface GameClientInterface extends Remote, Serializable {
//
    /**
     * Called remotely by the server (Controller) to deliver a message to the client.
     * The client delegate this to the handler (GameClientHandlerImpl)
     *
     * @param message the message sent from the server to the client
     * @throws RemoteException if the communication with the client fails
     */
    void notify(Message message) throws RemoteException;
    void setNickname(String nickname) throws RemoteException;
}
