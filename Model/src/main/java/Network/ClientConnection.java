package Network;

import Message.Message;
import Network.rmi.GameClientImpl;

//gestione server(controller) -> client
public interface ClientConnection {

    void notifyClient(Message message);
    String getNickname();
    void setRmiClient(GameClientImpl client);
    void sendMessageToServer(Message message);
}
