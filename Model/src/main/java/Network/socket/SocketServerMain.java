package Network.socket;

public class SocketServerMain {
    public static void main(String[] args) {
        SocketServer server = new SocketServer(12345);
        server.start();
    }
}
