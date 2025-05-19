package Network;

import Controller.Controller;
import Model.*;


import Network.Rmi.GameClientImpl;
import Network.Rmi.GameServerImpl;
import Network.Rmi.RmiClientConnection;

import View.TUI.TUI;
//
import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;
//

/**
 * Client universale che permette di connettersi al server via RMI o Socket.
 */
/**

public class ClientMainTest2 {
    public static void main(String[] args) {


        TUI myTUI = new TUI(null, null);  // devi solo aggiungere un costruttore vuoto in TUI

        try {
            myTUI.startViewAndConnection();      // avvia tutto, incluso doConnection
        } catch (Exception e) {
            System.err.println("Errore avvio client: " + e.getMessage());
            e.printStackTrace();
        }

        // Initialization of the Model's Objects
        Player player = new Player(myTUI.askNickname(), 0.0, "red", null, null);
        Rocket myRocket = new Rocket(player);
        player.setMyRocket(myRocket);
        PlayerBoard myPlayerBoard = new PlayerBoard(player);
        player.setMyBoard(myPlayerBoard);
        myTUI.setCurrentShipGrid(myPlayerBoard.getMatrixBoard());

        try
        {
            String serverIp = "localhost";
            System.setProperty("java.rmi.server.hostname", serverIp);


            // Avvia server RMI
            GameServerImpl rmiServer = new GameServerImpl(game, controller);
            Naming.rebind("//" + serverIp + ":1099/GameServer", rmiServer);
            System.out.println("[RMI] Server attivo su: " + serverIp + ":1099/GameServer");

            rmiServer.registerClient("Rocky", new RmiClientConnection(new GameClientImpl(new GameClientHandlerImpl(myTUI), "Rocky", myTUI),"Rocky", rmiServer));

            controller.preparePlayerForGame(player);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }


    }
}**/
