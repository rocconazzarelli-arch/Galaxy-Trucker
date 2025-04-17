package RMI;

import Message.Message;

//gestisce i messaggi destinati al client
public interface GameClientHandler {
    void handleMessage(Message message);


}
