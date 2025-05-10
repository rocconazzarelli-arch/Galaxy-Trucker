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

    public void setRmiClient(GameClientImpl client)
    {
        this.clientStub = client;
    }

    @Override
    public String getNickname() {
        return nickname;
    }

    public void

    @Override
    public void sendMessage(Message message){
        try{
            clientStub.notify(message); //chiamo metodo remoto sul client

        } catch (RemoteException e) {
            System.out.println("Errore nell'invio del messaggio via RMI al client " + nickname);
            e.printStackTrace();
        }

    }


    public void createConnectionClient(GameServerImpl server, RmiClientConnection connection, int connectionType, String username, String address, int port)
    {
        try{
            server.createConnectionServer(connection, connectionType, username, address, port);
        }
        catch (RemoteException remoteException) {
            System.out.println("Errore nell'invio del messaggio via RMI al client " + nickname);
            remoteException.printStackTrace();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
