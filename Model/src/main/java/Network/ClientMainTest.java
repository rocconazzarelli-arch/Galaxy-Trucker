package Network;

import Controller.Controller;
import Network.socket.SocketClient;
import Network.rmi.RmiClientConnection;
import View.TUI.TUI;
//
import java.util.Scanner;
//
/**
 * Client universale che permette di connettersi al server via RMI o Socket.
 */
public class ClientMainTest {
    public static void main(String[] args) {
        TUI tui = new TUI(new Controller(),null, null );  // devi solo aggiungere un costruttore vuoto in TUI
        tui.startView();      // avvia tutto, incluso doConnection

        try {
            Scanner scanner = new Scanner(System.in);

            System.out.println("=== Galaxy Trucker Client ===");
            System.out.print("🔗 Inserisci IP del server: ");
            String serverIp = scanner.nextLine();

            System.out.print("👤 Inserisci il tuo nickname: ");
            String nickname = scanner.nextLine();

            System.out.print("🔌 Tipo di connessione (0 = Socket, 1 = RMI): ");
            int connType = Integer.parseInt(scanner.nextLine());


            // Crea connessione tramite ConnectionFactory (già fornisce GameClientHandler e TUI)
            ClientConnection connection = ConnectionFactory.createConnection(connType, nickname, serverIp, (connType == 0 ? 2727 : 1099), tui);




        } catch (Exception e) {
            System.err.println("Errore avvio client: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
