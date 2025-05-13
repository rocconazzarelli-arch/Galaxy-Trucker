package Network.rmi;
//Interfaccia usata dai client per interagire con il server

import Controller.Controller;
import Message.Message;

import java.rmi.Remote;
import java.rmi.RemoteException;
//
public interface GameServerInterface extends Remote {

    //List<String> getConnectedClientsNicknames() throws RemoteException;

    //metodo che il client chiama per registrarsi al server RMI
    void registerClient(String nickname, RmiClientConnection connection) throws RemoteException;
    //metodo per ricevere messaggi a specifico client
    void sendMessageToController(Message message) throws RemoteException;

    //metodo per inviare messaggi a tutti i client
    void broadcast(Message message) throws RemoteException;

    Controller getController() throws RemoteException;



}
