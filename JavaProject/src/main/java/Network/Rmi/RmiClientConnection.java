package Network.Rmi;

import Message.Message;
import Network.ClientConnection;

import java.io.Serializable;
import java.rmi.RemoteException;

import View.TUI.TUI;


/**
 * Tiene riferimento allo stub RMI del client e tiene il nickname del client
 * implementa e chiama clientStub.notify(message) per inviare messaggio remoto
 * implementa geetNickname() per recuperare il nome del client
 */
public class RmiClientConnection implements ClientConnection, Serializable {
    private GameServerInterface myserver;
    private GameClientInterface clientStub;
    private String nickname;
    private TUI myTUI;


    public RmiClientConnection(GameClientInterface clientStub, String nickname, GameServerInterface myserver) {
        this.clientStub = clientStub;
        this.nickname = nickname;
        this.myserver = myserver;
    }



    public void setMyServer(GameServerInterface myserver)
    {
        this.myserver = myserver;
    }


    public void sendMessageToServer(Message message){
        try{
            this.myserver.sendMessageToController(message); //chiamo metodo remoto sul client

        } catch (RemoteException e) {
            System.out.println("Errore nell'invio del messaggio via RMI al server " + myserver);
            e.printStackTrace();
        }

    }
//
    @Override
    public boolean ping() {
        try {
            return clientStub.ping();
        } catch (RemoteException e) {
            return false;
        }

    }


    public void setRmiClient(GameClientImpl client)
    {
        this.clientStub = client;
    }

    @Override
    public String getNickname() {
        return nickname;
    }


    public void notifyClient(Message message){
        try{
            clientStub.notify(message); //chiamo metodo remoto sul client

        } catch (RemoteException e) {
            System.out.println("Errore nell'invio del messaggio via RMI al client " + nickname);
            e.printStackTrace();
        }

    }


}
