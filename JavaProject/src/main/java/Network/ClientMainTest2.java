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
        // ✅ Global Scanner for the whole JVM (no other Scanner(System.in) anywhere)
        Scanner globalScanner = new Scanner(System.in);
        String choice;

        System.out.println("Welcome to Galaxy Trucker!!");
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
            System.out.print("Do you want the graphical (GUI) or the text interface (TUI)? Type 'GUI' or 'TUI': ");
            choice = globalScanner.nextLine().trim().toUpperCase();

            if (choice.equals("GUI")) {
                launchGUI();
                break;
            } else if (choice.equals("TUI")) {
                launchTUI(globalScanner);  // ✅ passes the shared Scanner
                break;
            } else {
                System.out.println("❌ Invalid choice. Try again.");
            }
        }
    }

    private static void launchGUI() {
        System.out.println("✅ Starting the GUI...");
        JavaFXGUI.main(new String[]{});  // Make sure that JavaFXGUI extends Application
    }

    private static void launchTUI(Scanner globalScanner) throws RemoteException {
        System.out.println("✅ Starting the TUI...");

        // Shared queue to read input asynchronously
        BlockingQueue<String> inputQueue = new LinkedBlockingQueue<>();

        // Thread that reads from the global Scanner and fills the queue
        new Thread(() -> {
            try {
                while (true) {
                    if (!globalScanner.hasNextLine()) break;
                    String line = globalScanner.nextLine();
                    inputQueue.put(line);
                }
            } catch (Exception e) {
                System.err.println("Error while reading the input: " + e.getMessage());
            }
        }, "InputReaderThread").start();

        // Starts the TUI with the queue
        ConnectionFactory connectionFactory = new ConnectionFactory();
        TUI tui = new TUI(null, null, inputQueue);
        tui.doConnection(connectionFactory);
    }
}