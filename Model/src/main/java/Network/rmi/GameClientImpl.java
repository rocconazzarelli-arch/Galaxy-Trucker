package Network.rmi;

import Message.Message;
import Network.ClientConnection;

import java.io.Serializable;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class GameClientImpl extends UnicastRemoteObject implements GameClientInterface, Serializable {

    private String nickname;
    private GameClientHandler handler;

    public GameClientImpl (GameClientHandler handler, String nickname) throws RemoteException {

        super();
        this.nickname = nickname;
        this.handler = handler;

    }

    /**
     * Metodo che server chiama quando vuole inviare qualcosa al client
     */
    @Override
    public void notify(Message message) throws RemoteException {
        System.out.println("Messaggio ricevuto da server:  " + message.getType());
        handler.handleMessage(message); //Entrano in gioco gli handler
    }

    @Override
    public void registerClient(GameClientInterface client, String nickname) throws RemoteException {

    }

}
