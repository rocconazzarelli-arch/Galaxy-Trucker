package Network;

import Message.Message;
import Network.Rmi.*;

import java.io.Serializable;

//
//gestione server(controller) -> client

public interface ClientConnection extends Serializable {

    void notifyClient(Message message);
    String getNickname();
    void sendMessageToServer(Message message);
    boolean ping();
    GameServerImpl getServer();
    String getRoomName();

}
