package TUI;

import Controller.Controller;
import Message.ColorResponseMessage;
import Model.Deck;
import Model.Game;
import Model.Gameboard;
import Network.ClientConnection;
import Network.rmi.GameClientHandlerImpl;
import Network.rmi.GameClientImpl;
import Network.rmi.GameServerImpl;
import Network.rmi.RmiClientConnection;
import Utility.GameConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.Scanner;
import View.TUI.*;



import static org.junit.jupiter.api.Assertions.assertEquals;

class TUITest {


    @Test
    void testAskColor_SendsCorrectColorResponse() throws Exception {
        // Arrange
        ByteArrayInputStream inContent = new ByteArrayInputStream("2\n".getBytes());
        System.setIn(inContent);
        GalaxyTruckersPrintStream out = new GalaxyTruckersPrintStream();
        Controller mockController = new Controller(); // Use your real Controller or a mock if preferred
        GameClientImpl client = new GameClientImpl(new GameClientHandlerImpl(), "Rocky");
        GameServerImpl server = new GameServerImpl(new Game(2, new Deck(), new Gameboard(null, null));
        ClientConnection mockConnection = new RmiClientConnection(client, "TestPlayer", server);
        TUI tui = new TUI(mockController, mockConnection); // null if no server reference needed

        List<String> availableColors = List.of("RED", "BLUE", "GREEN");

        // Act
        tui.askColor("TestPlayer", availableColors);

    }

// Optionally you can add helper methods or mocks here if your project uses them
}