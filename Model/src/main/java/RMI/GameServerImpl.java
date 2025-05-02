package RMI;

import Controller.Controller;
import Message.Message;
import Model.Game;

import java.io.Serializable;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;

//implemento i metodi delle interfacce
public class GameServerImpl extends UnicastRemoteObject implements GameServerInterface, Serializable {

    private Controller controller;


    public GameServerImpl(Game game, Controller controller) throws RemoteException {
        super();
        this.controller = controller;
    }

    /**
    @Override
    public List<String> getConnectedClientsNicknames() throws RemoteException {

        return new ArrayList<>(this.controller.getConnectedClients().keySet());
    }
     **/

    @Override

    public Controller getController()
    {
        return this.controller;
    }


    @Override
    /**
     * Salva il client nella mappa cosi puo essere usato per inviare messaggi in futuro
     * Informa il controller che ora sa a chi inviare i messaggi
     */
    public void registerClient(String nickname, GameClientInterface client) throws RemoteException {
       controller.registerClient(nickname, client); //metodo del controller
       System.out.println("[server] Client registered on the server: " + nickname);

        // Stampa la mappa subito dopo la registrazione
        System.out.println("[Server] Lista dei client nel controller:");
        for (String key : controller.getConnectedClients().keySet()) {
            System.out.println(" - " + key);
        }
    }

    @Override
    /**
     * Metodo chiamato dal client per inviare azione al server
     * il controller riceve il messaggio e decide cosa fare
     */
    public void sendMessage(Message message) throws RemoteException {
        try {
            this.controller.onMessageReceived(message); //giro il messaggio al controller

        } catch (Exception e) {
            System.out.println("Errore nella gestione del messaggio: " + e.getMessage());
            e.printStackTrace(); // utile in debug
        }
    }
        @Override
        public void broadcast (Message message) throws RemoteException {
            for (GameClientInterface client : this.controller.getConnectedClients().values()) {
                client.notify(message);
            }
        }
    }
