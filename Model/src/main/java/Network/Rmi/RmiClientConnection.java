package Network.Rmi;

import Message.Message;
import Network.ClientConnection;

import java.io.Serializable;
import java.rmi.RemoteException;

import View.TUI.TUI;

/**
 * Gestisce la comunicazione RMI lato client e lato server.
 * - Lato server: tiene il riferimento al client remoto (remoteClient).
 * - Lato client: tiene il riferimento al server remoto (myserver).
 */
public class RmiClientConnection implements ClientConnection, Serializable {

    private GameClientInterface remoteClient;  // lato server -> per contattare il client remoto
    private GameServerInterface myserver;      // lato client -> per contattare il server remoto

    private String nickname;

    public RmiClientConnection(GameClientInterface remoteClient) {
        this.remoteClient = remoteClient;
    }

    public RmiClientConnection(GameServerInterface remoteServer) {
        this.myserver = remoteServer;
    }

    // Lato server: manda un messaggio al client remoto
    public void notifyClient(Message message) {
        try {
            remoteClient.notify(message);
        } catch (RemoteException e) {
            System.out.println("Errore nell'invio del messaggio via RMI al client " + nickname);
            e.printStackTrace();
        }
    }

    // Lato client: manda un messaggio al server remoto
    public void sendMessageToServer(Message message) {
        try {
            myserver.sendMessageToController(message);
        } catch (RemoteException e) {
            System.out.println("Errore nell'invio del messaggio via RMI al server");
            e.printStackTrace();
        }
    }

    @Override
    public boolean ping() {
        try {
            if (remoteClient != null) {
                return remoteClient.ping();
            }
            return true;  // se è lato client, consideriamo il ping sempre true
        } catch (RemoteException e) {
            return false;
        }
    }

    @Override
    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }
}
