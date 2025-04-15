package RMI;
//interfaccia usare dal server per parlare con il client

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface GameClientInterface extends Remote {
    //manda messaggio testuale a client
    void notify(String message) throws RemoteException;


}
