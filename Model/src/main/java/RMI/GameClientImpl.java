package RMI;

import java.rmi.server.UnicastRemoteObject;

public class GameClientImpl extends UnicastRemoteObject implements GameClientInterface {

    private String nickname;

}
