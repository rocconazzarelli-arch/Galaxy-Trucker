package Network.socket;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class SocketServer {
    private ServerSocket serverSocket;

    public SocketServer(int port) {
        try {
            //Crea un server che aspetta connessioni su quella porta
            serverSocket = new ServerSocket(port);
            System.out.println("Server in ascolto sulla porta " + port);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void start() {
        while (true) {
            try {

                //Il server si blocca in ascolto finchè non arriva un client
                Socket clientSocket = serverSocket.accept();
                System.out.println("Nuovo client collegato: " + clientSocket.getInetAddress());

                clientSocket.close();

                // Qui poi creeremo il ClientHandler per gestire questo client

            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
