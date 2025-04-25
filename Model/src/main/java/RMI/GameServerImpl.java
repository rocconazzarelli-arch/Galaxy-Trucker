package RMI;

import Controller.Controller;
import Message.Message;
import Model.Game;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.HashMap;
import java.util.Map;

//implemento i metodi delle interfacce
public class GameServerImpl extends UnicastRemoteObject implements GameServerInterface {

    private Controller controller;
    private Map<String, GameClientInterface> connectedClients;

    public GameServerImpl(Game game) throws RemoteException {
        super();
        this.controller = new Controller(game);
        this.connectedClients = new HashMap<>();
    }

    @Override
    /**
     * Salva il client nella mappa cosi puo essere usato per inviare messaggi in futuro
     * Informa il controller che ora sa a chi inviare i messaggi
     */
    public Map<String, GameClientInterface> registerClient(GameClientInterface client, String nickname) throws RemoteException {

        if (connectedClients.containsKey(nickname)) {
            System.out.println("Client is already connected: " + nickname);
        } else {
            connectedClients.put(nickname, client);
            controller.registerClient(nickname, client); //passo client al controller
            System.out.println("Client registered: " + nickname);
        }
        return connectedClients;

    }

    @Override
    /**
     * Metodo chiamato dal client per inviare azione al server
     * il controller riceve il messaggio e decide cosa fare
     */
    public void sendMessage(Message message) throws RemoteException {
        try {
            controller.onMessageReceived(message); //giro il messaggio al controller

        } catch (Exception e) {
            System.out.println("Errore nella gestione del messaggio: " + e.getMessage());
            e.printStackTrace(); // utile in debug


        }
    }
        @Override
        public void broadcast (Message message) throws RemoteException {
            for (GameClientInterface client : connectedClients.values()) {
                client.notify(message);
            }
        }
    }
