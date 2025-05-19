package Network.Rmi;

import Controller.Controller;
import Message.*;
import Model.Game;
import Network.ClientConnection;

import java.io.Serializable;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class GameServerImpl extends UnicastRemoteObject implements GameServerInterface, Serializable {

    private Controller controller;

    public GameServerImpl(Game game, Controller controller) throws RemoteException {
        super();
        this.controller = controller;
    }

    @Override
    public void registerClient(String nickname, GameClientInterface remoteClient) throws Exception {
        ClientConnection connection = new RmiClientConnection(remoteClient);
        controller.registerClient(nickname, connection);
        controller.onMessageReceived(new JoinGameMessage(nickname, nickname), connection);
        System.out.println("[server] Client registered on the server: " + nickname);

        System.out.println("[Server] Lista dei client nel controller:");
        for (String key : controller.getConnectedClients().keySet()) {
            System.out.println(" - " + key);
        }
    }

    @Override
    public void sendMessageToController(Message message) throws RemoteException {
        try {
            // Qui sarebbe meglio passare la connessione, se disponibile
            this.controller.onMessageReceived(message, null);
        } catch (Exception e) {
            System.out.println("Errore nella gestione del messaggio: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void broadcast(Message message) throws RemoteException {
        for (ClientConnection client : this.controller.getConnectedClients().values()) {
            client.notifyClient(message);
        }
    }
}
