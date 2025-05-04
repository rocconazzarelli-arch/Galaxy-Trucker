package RMI;

import Controller.Controller;
import Model.Deck;
import Model.Game;
import Model.GameState;
import Model.Gameboard;
import RMI.GameServerImpl;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.ArrayList;

public class ServerMain {
    public static void main(String[] args) {
        try {
            // Imposta l'hostname della macchina server (necessario se ci si collega da altre macchine nella rete)
            System.setProperty("java.rmi.server.hostname", "172.20.10.3");

            // Crea il registry RMI sulla porta predefinita 1099
            LocateRegistry.createRegistry(1099);

            // Inizializza oggetti del tuo Model
            Deck deck = new Deck();
            Gameboard board = new Gameboard(new ArrayList<>(), deck);
            Game game = new Game(0, deck, board);

            game.setGameState(GameState.LOGIN);

            // Inizializza il Controller che gestirà la logica del gioco
            Controller controller = new Controller(game);

            // Implementa GameServerInterface, esponendo metodi remoti che i client chiameranno
            GameServerImpl server = new GameServerImpl(game, controller);

            // Ottiene il riferimento al registry appena creato
            Registry registry = LocateRegistry.getRegistry();

            // Registra nel registry il server RMI con il nome "GameServer"
            registry.rebind("GameServer", server);

            // Messaggio di debug
            System.out.println("[SERVER] RMI server ready.");

    /**
            try {
                Thread.sleep(5000);  // 5000 millisecondi = 5 secondi
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
**/


          /**  while(true)
            {
                try {
                    Thread.sleep(5000);  // 5000 millisecondi = 5 secondi
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }

                System.out.println(server.getController().getConnectedClients());
            }**/


        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
