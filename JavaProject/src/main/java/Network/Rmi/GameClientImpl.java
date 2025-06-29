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

    /**
     * Constructs a remote RMI client object that can receive messages from the server.
     *
     * @param handler   the local handler that processes incoming messages
     * @param nickname  the player's nickname associated with this client
     * @param view      the user interface used by the client (TUI or GUI)
     * @param roomName  the name of the room the client belongs to
     * @throws RemoteException if RMI object export fails
     */
    public GameClientImpl (GameClientHandler handler, String nickname, View view, String roomName) throws RemoteException {

        super();
        this.nickname = nickname;
        this.handler = (Network.GameClientHandlerImpl) handler;
        this.myView = view;
        this.roomName = roomName;

    }

    @Override
    public void setNickname(String nickname)
    {
        this.nickname = nickname;
    }

    /**
     * Called by the server to deliver a message to this client.
     * The message is delegated to the local handler, which then updates the interface accordingly.
     *
     * @param message the message to be processed in the handler
     * @throws RemoteException if RMI communication fails
     */

    @Override
    public void notify(Message message) throws RemoteException {
        //System.out.println("Messaggio ricevuto da server:  " + message.getType());
        handler.handleMessage(message); //Entrano in gioco gli handler
    }



    /**
     * Returns the TUI interface associated with this client, if any.
     *
     * @return the TUI instance
     */

    public TUI getTUI()
    {
        return this.myTUI;
    }


}
