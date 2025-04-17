package RMI;
//Interfaccia usata dai client per interagire con il server

import Message.Message;

import java.rmi.RemoteException;
import java.util.Map;

public interface GameServerInterface {

    //registrazione al game
    Map<String, GameClientInterface> registerClient(GameClientInterface client, String nickname) throws RemoteException;

    //per inviare messaggio generico(es. picktileMessage)
    void sendMessage(Message message) throws RemoteException;

    //metodo per comunicare con i giocatori connessi
    Map<String, GameClientInterface> getConnectedClients() throws RemoteException;


}
