package RMI;

import Controller.Controller;
import Message.Message;
import Model.Game;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.HashMap;
import java.util.Map;

//implemento i metodi delle interfacce
public class GameServerImpl extends UnicastRemoteObject implements GameServerInterface  {

    private Controller controller;
    private Map<String, GameClientInterface> connectedClients;

    public GameServerImpl(Game game) throws RemoteException {
        super();
        this.controller = new Controller(game);
        this.connectedClients = new HashMap<>();
    }

    @Override
    //posso registrare player nella partita
    public Map<String, GameClientInterface> registerClient(GameClientInterface client, String nickname) throws RemoteException {

        if (connectedClients.containsKey(nickname)) {
            System.out.println("Client is already connected: " + nickname);
        } else {
            connectedClients.put(nickname, client);
            System.out.println("Client registered: " + nickname);
        }
        return connectedClients;
    }
    @Override
    public void sendMessage(Message message) throws RemoteException {
        controller.onMessageReceived(message); // invia messaggio al controller
    }

    @Override
    public Map<String, GameClientInterface> getConnectedClients() throws RemoteException {
        return connectedClients;
    }


}
