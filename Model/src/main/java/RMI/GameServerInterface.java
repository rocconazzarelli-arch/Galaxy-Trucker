package RMI;
//Interfaccia usata dai client per interagire con il server

import Message.Message;
import Controller.Controller;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;
import java.util.Map;

public interface GameServerInterface extends Remote {

    //List<String> getConnectedClientsNicknames() throws RemoteException;

    //metodo che il client chiama per registrarsi al server RMI
    void registerClient(String nickname, GameClientInterface client) throws RemoteException;
    //metodo per ricevere messaggi a specifico client
    void sendMessage(Message message) throws RemoteException;

    //metodo per inviare messaggi a tutti i client
    void broadcast(Message message) throws RemoteException;

    Controller getController() throws RemoteException;

}
