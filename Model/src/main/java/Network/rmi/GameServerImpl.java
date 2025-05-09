package Network.rmi;

import Controller.Controller;
import Message.*;
import Model.Game;
import Network.ClientConnection;
import Network.socket.SocketClient;
import View.TUI.TUI;

import java.io.Serializable;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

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
        // Salvo direttamente un RmiClientConnection nella mappa
        controller.registerClient(nickname, new RmiClientConnection(client, nickname));
       System.out.println("[server] Client registered on the server: " + nickname);

        // Stampa la mappa subito dopo la registrazione
        System.out.println("[Server] Lista dei client nel controller:");
        for (String key : controller.getConnectedClients().keySet()) {
            System.out.println(" - " + key);
        }
    }


    public void createConnectionServer(ClientConnection connection, int connectionType, String username, String address, int port) throws Exception {

        ConnectionResponse response;
        try {
            if (connectionType == 0) {
                // Socket connection
                SocketClient client = new SocketClient(address, port, username, view);
                connection.setClient(client); // store reference in connection
                client.start(); // start listening for messages

                response = new ConnectionResponse("Connection Message","Connected via Socket.", MessageStatus.OK);
                this.controller.onMessageReceived(response, connection);

            } else {
                // RMI connection
                String serverURL = "//" + address + ":" + port + "/GalaxyTruckerServer";
                GameServerInterface server = (GameServerInterface) Naming.lookup(serverURL);
                GameClientHandlerImpl handler = new GameClientHandlerImpl();
                GameClientImpl clientStub = new GameClientImpl(handler, connection.getNickname());

                connection.setRmiClient(clientStub);

                // Register the client with the server
                server.registerClient(username, clientStub);

                response = new ConnectionResponse("Connection Message","Connected via RMI.", MessageStatus.OK);
                this.controller.onMessageReceived(response, connection);

            }
        } catch (Exception e) {
            // If any exception happens, return an error response
            response = new ConnectionResponse("Connection Message", "Connection failed: " + e.getMessage(), MessageStatus.ERROR);
            this.controller.onMessageReceived(response, connection);

        }
    }

    @Override
    /**
     * Metodo chiamato dal client per inviare azione al server
     * il controller riceve il messaggio e decide cosa fare
     */
    public void sendMessageToController(Message message) throws RemoteException {
        try {

            this.controller.onMessageReceived(message, this  ); //giro il messaggio al controller

        } catch (Exception e) {
            System.out.println("Errore nella gestione del messaggio: " + e.getMessage());
            e.printStackTrace(); // utile in debug
        }
    }
        @Override
        public void broadcast (Message message) throws RemoteException {
            for (ClientConnection client : this.controller.getConnectedClients().values()) {
                client.sendMessage(message);
            }
        }
    }
