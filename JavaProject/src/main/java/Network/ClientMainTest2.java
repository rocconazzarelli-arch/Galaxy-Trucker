package Network;

import View.GuiRunner.GUI.JavaFXGUI;
import View.TUI.TUI;
import View.GuiRunner.GUI.JavaFXGUI;

import java.rmi.RemoteException;
import java.util.Scanner;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class ClientMainTest2 {
    public static void main(String[] args) throws RemoteException {
        // ✅ Scanner globale per tutta la JVM (mai più Scanner(System.in) altrove)
        Scanner globalScanner = new Scanner(System.in);
        String choice;

        System.out.println("Benvenuto su Galaxy Truckers!!");
        String galaxyTruckerLogo =
                "  ____      __      _           __      __     __  __   __       \n" +
                        " / ___|    /  \\    | |         /  \\     \\ \\   / /  \\ \\_/ /   \n" +
                        "| |  _    / /\\\\    | |        / /\\ \\     \\ \\ / /    \\   /   \n" +
                        "| |_| |  / ____ \\  | |____   / ____\\ \\   / / \\ \\     | | \n" +
                        " \\____| /_/    \\_\\ | _____| /_/     \\_\\ /_/   \\_\\    |_| \n" +
                        "  _______   _____    _     _     ___   __    __   ______   _____       \n" +
                        " |__   __| |  __ \\  | |   | |  / ___|  | |  / /  | _____| |  __ \\     \n" +
                        "    | |    | |__) | | |   | | | |      | / /     | |___|  | |__) |    \n" +
                        "    | |    | | \\    | |___| | | | __   | | \\ \\   | |____  | | \\         \n" +
                        "    |_|    |_|  \\_\\ |_______|  \\____|  |_|  \\_\\  | _____| |_|  \\_\\      \n";
        System.out.println(galaxyTruckerLogo);

        while (true) {
            System.out.print("Vuoi usare l'interfaccia grafica (GUI) o testuale (TUI)? Scrivi 'GUI' o 'TUI': ");
            choice = globalScanner.nextLine().trim().toUpperCase();

            if (choice.equals("GUI")) {
                launchGUI();
                break;
            } else if (choice.equals("TUI")) {
                launchTUI(globalScanner);  // ✅ passa Scanner condiviso
                break;
            } else {
                System.out.println("❌ Scelta non valida. Riprova.");
            }
        }
    }

    private static void launchGUI() {
        System.out.println("✅ Avvio della GUI...");
        JavaFXGUI.main(new String[]{});  // Assicurati che JavaFXGUI estenda Application
    }

    private static void launchTUI(Scanner globalScanner) throws RemoteException {
        System.out.println("✅ Avvio della TUI...");

        // Coda condivisa per leggere input asincrono
        BlockingQueue<String> inputQueue = new LinkedBlockingQueue<>();

        // Thread che legge da Scanner globale e riempie la queue
        new Thread(() -> {
            try {
                while (true) {
                    if (!globalScanner.hasNextLine()) break;
                    String line = globalScanner.nextLine();
                    inputQueue.put(line);
                }
            } catch (Exception e) {
                System.err.println("Errore lettura input: " + e.getMessage());
            }
        }, "InputReaderThread").start();

        // Avvia la TUI con la queue
        ConnectionFactory connectionFactory = new ConnectionFactory();
        TUI tui = new TUI(null, null, inputQueue);
        tui.doConnection(connectionFactory);
    }
}