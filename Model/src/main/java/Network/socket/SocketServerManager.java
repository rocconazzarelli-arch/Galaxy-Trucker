package Network.socket;

import Controller.Controller;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**Per non bloccare il controller che aspetta nuove connessioni, c'è un manager che per
 * ogni client, accetta la sua connessione e avvia l'handler dei suoi messaggi in un thread separato
 * il controller viene avvisato solo quando un nuovo client è collegato
**/




public class SocketServerManager extends Thread {
    private ServerSocket serverSocket;
    private Controller controller;

    public SocketServerManager(int port, Controller controller) {
        this.controller = controller;
        try {
            serverSocket = new ServerSocket(port);
            System.out.println("Server Socket avviato sulla porta " + port);
        } catch (IOException e) {
            System.out.println("Errore nella creazione del ServerSocket");
            e.printStackTrace();
        }
    }

    @Override
    public void run() {
        try {
            while (true) {
                Socket clientSocket = serverSocket.accept(); // Aspetta un client
                System.out.println("Nuovo client collegato: " + clientSocket.getInetAddress());

                SocketClientConnection handler = new SocketClientConnection(clientSocket, nickname, controller);
                controller.registerClient(nickname, handler);
                controller.addSocketClientHandler(handler); // Aggiungiamo il nuovo client nella lista

                handler.start(); // Avviamo il nuovo client su un suo thread
            }
        } catch (IOException e) {
            System.out.println("Errore durante l'accettazione di un client");
            e.printStackTrace();
        }
    }


}


