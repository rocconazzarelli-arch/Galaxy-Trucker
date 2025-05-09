package Network.rmi;

import Message.Message;
import Network.ClientConnection;

import java.rmi.RemoteException;


/**
 * Tiene riferimento allo stub RMI del client e tiene il nickname del client
 * implementa e chiama clientStub.notify(message) per inviare messaggio remoto
 * implementa geetNickname() per recuperare il nome del client
 */
public class RmiClientConnection implements ClientConnection {
    private GameClientInterface clientStub;
    private String nickname;

    public RmiClientConnection(GameClientInterface clientStub, String nickname) {
        this.clientStub = clientStub;
        this.nickname = nickname;
    }

    @Override
    public String getNickname() {
        return nickname;
    }

    @Override
    public void sendMessage(Message message){
        try{
            clientStub.notify(message); //chiamo metodo remoto sul client

        } catch (RemoteException e) {
            System.out.println("Errore nell'invio del messaggio via RMI al client " + nickname);
            e.printStackTrace();
        }

    }
}
