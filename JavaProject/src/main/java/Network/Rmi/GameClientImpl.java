package Network.Rmi;

import Message.Message;
import Network.GameClientHandler;
import View.TUI.*;
import View.View;

import java.io.Serializable;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class GameClientImpl extends UnicastRemoteObject implements GameClientInterface, Serializable {

    private String nickname;
    private Network.GameClientHandlerImpl handler;
    private TUI myTUI;
    private View myView;
    private String roomName;
//
    public GameClientImpl (GameClientHandler handler, String nickname, View view, String roomName) throws RemoteException {

        super();
        this.nickname = nickname;
        this.handler = (Network.GameClientHandlerImpl) handler;
        this.myView = view; //modifica per GUI
        this.roomName = roomName;

    }

    @Override
    public void setNickname(String nickname)
    {
        this.nickname = nickname;
    }

    /**
     * Metodo che server chiama quando vuole inviare qualcosa al client
     */

    @Override
    public void notify(Message message) throws RemoteException {
        //System.out.println("Messaggio ricevuto da server:  " + message.getType());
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
