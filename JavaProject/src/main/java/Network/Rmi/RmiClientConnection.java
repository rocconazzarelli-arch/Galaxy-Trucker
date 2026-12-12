package Network.Rmi;

import Message.Message;
import Model.Game;
import Network.ClientConnection;

import java.io.Serializable;
import java.rmi.RemoteException;

import View.*;

/**
 * Represents the RMI-based implementation of a client connection.
 * This class is used on the server side to interact with a remote RMI client via its stub.
 * It implements {@link ClientConnection} so that the {@link Controller} can interact with
 * both RMI and socket clients in a unified way.
 *
 */
public class RmiClientConnection implements ClientConnection, Serializable {

    private GameServerInterface myserver;
    private GameClientInterface clientStub;
    private String nickname;
    private String roomName;

    /**
     * Constructs a new RMI client connection.
     *
     * @param clientStub reference to the remote client stub
     * @param nickname   nickname of the client
     * @param myserver   reference to the remote game server
     * @param roomName   name of the room the client is joining
     */

    public RmiClientConnection(GameClientInterface clientStub, String nickname, GameServerInterface myserver, String roomName) {
        this.clientStub = clientStub;
        this.nickname = nickname;
        this.myserver = myserver;
        this.roomName = roomName;
    }

    /**
     * Getter for the server
     * @return server
     */


    public GameServerInterface getServer() {
        return this.myserver;
    }

    /**
     * Getter for the room name of the games choosen
     * @return roomName
     */

    public String getRoomName()
    {
        return this.roomName;
    }

    /**
     * Setter for the server communication of the RMI
     * @param myserver used for creating a connection
     */

    public void setMyServer(GameServerInterface myserver)
    {
        this.myserver = myserver;
    }

    /**
     * Setter for the room name of the game
     * @param roomName string of the name of the room to be created
     */

    public void setRoomName(String roomName)
    {
        this.roomName = roomName;
    }


    public GameClientInterface getConnectionClientStub()
    {
        return this.clientStub;
    }
    /**
     * Sends a message to the server by invoking the remote method {@code sendMessageToController}.
     * @param message the message to send
     */

    public void sendMessageToServer(Message message){

        try
        {
            this.myserver.sendMessageToController(message, this);

        } catch (RemoteException e) {
            System.out.println("Error while sending the message via RMI to the server " + myserver);
            e.printStackTrace();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    public void setRmiClient(GameClientImpl client)
    {
        this.clientStub = client;
    }

    /**
     * Getter for the nickname of the RMI player
      * @return nickname of the player
     */
    @Override
    public String getNickname() {
        return nickname;
    }

    /**
     * Setter for the nickname of the RMI player
     * @param nickname of the player
     */

    @Override
    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    /**
     *Sends a message to the client by invoking the remote method {@code notify} on the client stub.
     *@param message the message to send to the client.
     */

    public void notifyClient(Message message){
        try{
            clientStub.notify(message);

        } catch (RemoteException e) {
            System.out.println("Error while sending the message via RMI to the client " + nickname);
            e.printStackTrace();
        }

    }


}