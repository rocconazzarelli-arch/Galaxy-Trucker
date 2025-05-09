package Network.rmi;

import Message.Message;

//gestisce i messaggi destinati al client, è l'interfaccia logica client
public interface GameClientHandler {

    void handleMessage(Message message);

}
