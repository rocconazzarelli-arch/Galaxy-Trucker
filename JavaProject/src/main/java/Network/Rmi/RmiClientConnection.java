package Network.Rmi;

import Message.Message;
import Model.Game;
import Network.ClientConnection;

import java.io.Serializable;
import java.rmi.RemoteException;

import View.TUI.TUI;

//
/**
 * Tiene riferimento allo stub RMI del client e tiene il nickname del client
 * implementa e chiama clientStub.notify(message) per inviare messaggio remoto
 * implementa getNickname() per recuperare il nome del client
 */
public class RmiClientConnection implements ClientConnection, Serializable {
    private GameServerInterface myserver;
    private GameClientInterface clientStub;
    private String nickname;
    private String roomName;


    public RmiClientConnection(GameClientInterface clientStub, String nickname, GameServerInterface myserver, String roomName) {
        this.clientStub = clientStub;
        this.nickname = nickname;
        this.myserver = myserver;
        this.roomName = roomName;
    }


    public GameServerInterface getServer() {
        return this.myserver;
    }

    public String getRoomName()
   {
       return this.roomName;
   }

    public void setMyServer(GameServerInterface myserver)
    {
        this.myserver = myserver;
    }

    public void setRoomName(String roomName)
    {
        this.roomName = roomName;
    }


    public void sendMessageToServer(Message message){

        try
        {
            this.myserver.sendMessageToController(message, this); //chiamo metodo remoto sul client

        } catch (RemoteException e) {
            System.out.println("Errore nell'invio del messaggio via RMI al server " + myserver);
            e.printStackTrace();
        } catch (Exception e) {
            throw new RuntimeException(e);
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

    @Override
    public void setNickname(String nickname) {
        this.nickname = nickname;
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
