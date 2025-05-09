package Network;

import Message.Message;

//gestione server(controller) -> client
public interface ClientConnection {

    void sendMessage(Message message);
    String getNickname();
}
