package Network.rmi;

import Message.Message;
import Network.ClientConnection;
import Network.GameClientHandler;
import View.TUI.*;

import java.io.Serializable;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class GameClientImpl extends UnicastRemoteObject implements GameClientInterface, Serializable {

    private String nickname;
    private Network.GameClientHandlerImpl handler;
    private TUI myTUI;

    public GameClientImpl (GameClientHandler handler, String nickname, TUI myTUI) throws RemoteException {

        super();
        this.nickname = nickname;
        this.handler = (Network.GameClientHandlerImpl) handler;
        this.myTUI = myTUI;

    }



    /**
     * Metodo che server chiama quando vuole inviare qualcosa al client
     */
    @Override
    public void notify(Message message) throws RemoteException {
        System.out.println("Messaggio ricevuto da server:  " + message.getType());
        handler.handleMessage(message); //Entrano in gioco gli handler
    }
    //
    @Override
    public boolean ping() throws RemoteException {
        return true;
    }



    public TUI getTUI()
    {
        return this.myTUI;
    }


}
