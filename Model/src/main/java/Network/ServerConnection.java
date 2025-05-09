package Network;

import Message.Message;

//gestione client (tui) -> server
public interface ServerConnection {

    void sendMessage(Message message);
}
