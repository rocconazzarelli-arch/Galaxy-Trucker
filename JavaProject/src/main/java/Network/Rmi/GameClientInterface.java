package Network.Rmi;
//interfaccia usata dal server per interagire con il client

import Message.Message;

import java.io.Serializable;
import java.rmi.Remote;
import java.rmi.RemoteException;

public interface GameClientInterface extends Remote, Serializable {

   //chiamato dal server(controller) quando vuole inviare un messaggio al client
    void notify(Message message) throws RemoteException;
    void setNickname(String nickname) throws RemoteException;
//
    boolean ping() throws RemoteException;





}
