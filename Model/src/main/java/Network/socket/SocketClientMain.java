package Network.socket;

import java.io.IOException;

public class SocketClientMain {
    public static void main(String[] args) throws IOException {
        new SocketClient("localhost", 12345, null); // Connessione a localhost porta 12345
    }
}
