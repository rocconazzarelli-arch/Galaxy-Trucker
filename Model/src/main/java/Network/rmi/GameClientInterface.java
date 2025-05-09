package Network.rmi;
//interfaccia usata dal server per interagire con il client

import Message.Message;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface GameClientInterface extends Remote {

   //chiamato dal server(controller) quando vuole inviare un messaggio al client
    void notify(Message message) throws RemoteException;

    void registerClient(GameClientInterface client, String nickname) throws RemoteException;


}
