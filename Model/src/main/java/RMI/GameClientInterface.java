package RMI;
//interfaccia usata dal server per interagire con il client

import Message.Message;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface GameClientInterface extends Remote {

    //metodo per ricevere messaggio generico dal server che sarà collegato al controller
    void update(Message message) throws RemoteException;





}
