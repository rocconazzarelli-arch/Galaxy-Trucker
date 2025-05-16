package Network;

import Message.Message;

import java.io.Serializable;

//gestisce i messaggi destinati al client, è l'interfaccia logica client
public interface GameClientHandler extends Serializable {

    void handleMessage(Message message);

}
