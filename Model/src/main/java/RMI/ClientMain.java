package RMI;

import Message.ReEnterGameMessage;
import Message.UserInfoForLoginMessage;
import RMI.GameClientImpl;
import RMI.GameServerInterface;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class ClientMain {
    public static void main(String[] args) {
        try {
            Registry registry = LocateRegistry.getRegistry("localhost", 1099);
            GameServerInterface server = (GameServerInterface) registry.lookup("GameServer");

            GameClientHandler handler = new GameClientHandlerImpl();

            GameClientImpl client = new GameClientImpl(handler, "TestPlayer1");

            //registrazione client nel server nella mappa, permette al server di inviare messaggi RMI al client
            server.registerClient(client, "TestPlayer1");  // chiamata al metodo RMI

            UserInfoForLoginMessage msg = new UserInfoForLoginMessage("TestPlayer1", "TestPlayer1");
            server.sendMessage(msg);


            System.out.println("[CLIENT] Registered successfully.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
