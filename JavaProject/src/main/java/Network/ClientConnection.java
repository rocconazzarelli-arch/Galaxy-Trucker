package Network;

import Message.Message;
import Network.Rmi.*;

import java.io.Serializable;
//
//
//gestione server(controller) -> client

public interface ClientConnection extends Serializable {

    void notifyClient(Message message);
    void sendMessageToServer(Message message);

    boolean ping();
    String getRoomName();
    String getNickname();
    void setNickname(String nickname);


}
