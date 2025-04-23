package RMI;
//interfaccia usata dal server per interagire con il client

import Message.Message;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface GameClientInterface extends Remote {

   //chiamato dal server(contorller) quando vuole inviare un messaggio al client
    void notify(Message message) throws RemoteException;

}
