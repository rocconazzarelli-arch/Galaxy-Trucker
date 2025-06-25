package Network.Rmi;
//Interfaccia usata dai client per interagire con il server

import Controller.Controller;
import Message.Message;
import Network.ClientConnection;
import Network.RoomManager;

import java.io.Serializable;
import java.rmi.Remote;
import java.rmi.RemoteException;
//
public interface GameServerInterface extends Remote, Serializable {

    //List<String> getConnectedClientsNicknames() throws RemoteException;
    RoomManager roomManager = null;
//
    //metodo che il client chiama per registrarsi al server RMI
    void registerClient(String nickname, ClientConnection connection) throws Exception;
    //metodo per ricevere messaggi a specifico client
    void sendMessageToController(Message message, ClientConnection clientConnection) throws Exception;

    //metodo per inviare messaggi a tutti i client
    //void broadcast(Message message) throws RemoteException;

    Controller getController() throws RemoteException;



}
