package Network;

import Message.Message;
import Network.rmi.GameClientImpl;
//
//gestione server(controller) -> client
public interface ClientConnection {

    void notifyClient(Message message);
    String getNickname();
    void sendMessageToServer(Message message);
    boolean ping();
}
