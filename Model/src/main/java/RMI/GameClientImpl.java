package RMI;

import Message.Message;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class GameClientImpl extends UnicastRemoteObject implements GameClientInterface {

    private String nickname;

    public GameClientImpl (String nickname) throws RemoteException {
        super();
        this.nickname = nickname;
    }

    public void update(Message message) throws RemoteException
    {
        int a = 1;
    };

}
