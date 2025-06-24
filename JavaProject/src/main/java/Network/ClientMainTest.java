package Network;

import View.TUI.TUI;
import View.GuiRunner.GUI.JavaFXGUI;

import java.util.Scanner;

/**
 * Client universale che permette di connettersi al server via RMI o Socket.
 */

//
public class ClientMainTest {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String choice;

        System.out.println("Benvenuto su Galaxy Truckers!!");

        while (true) {
            System.out.print("Vuoi usare l'interfaccia grafica (GUI) o testuale (TUI)? Scrivi 'GUI' o 'TUI': ");
            choice = scanner.nextLine().trim().toUpperCase();

            if (choice.equals("GUI")) {
                launchGUI();
                break;
            } else if (choice.equals("TUI")) {
                launchTUI();
                break;
            } else {
                System.out.println("❌ Scelta non valida. Riprova.");
            }
        }

        scanner.close();
    }

    private static void launchGUI() {
        System.out.println("✅ Avvio della GUI...");
        JavaFXGUI.main(new String[]{});  // Assicurati che questa classe estenda `Application` di JavaFX
    }

    private static void launchTUI() {
        System.out.println("✅ Avvio della TUI...");
        TUI myTUI = new TUI(null, null);
        myTUI.doConnection(); // Assicurati che questo metodo avvii la logica TUI
    }
}