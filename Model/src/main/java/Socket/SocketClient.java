package Socket;
import java.net.Socket;
import java.io.IOException;

public class SocketClient {
    private Socket socket;

    public SocketClient(String serverAddress, int serverPort) {
        try {
            socket = new Socket(serverAddress, serverPort);
            System.out.println("Connesso al server: " + serverAddress + ":" + serverPort);

            // Per ora non facciamo niente, solo testiamo la connessione

            socket.close(); // Chiudiamo subito per testare
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

