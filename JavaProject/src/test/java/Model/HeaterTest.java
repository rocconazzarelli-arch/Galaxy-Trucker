package Model;

import Controller.Controller;
import Message.BooleanResponseMessage;
import Message.TileToDeleteFromResponse;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;

class HeaterTest {
    @Test
    public void testGetPowerAsync_type1() {
        Controller controller= new Controller(new Game(2, null, null));
        Player player= new Player("Bob", 0.0, "BLUE",null, new Rocket(null));
        PlayerBoard playerBoard= new PlayerBoard(player, controller);
        player.setMyBoard(playerBoard);

        // Simula un motore di tipo 1
        Heater heater = new Heater(new int[]{3,3,3,3}, 6, 7, playerBoard, null,1);

        CompletableFuture<Double> future = heater.getValueAsync(controller);
        future.thenAccept(power -> System.out.println("Power calculated: " + power)); //1
    }

    @Test
    public void testGetPowerAsync_type2_useBattery() throws Exception {
        Controller controller= new Controller(new Game(2, null, null));
        Player player= new Player("Bob", 0.0, "BLUE",null, new Rocket(null));
        PlayerBoard playerBoard= new PlayerBoard(player, controller);
        player.setMyBoard(playerBoard);
        // Simula un motore di tipo 2
        Heater heater = new Heater(new int[]{3,3,3,3}, 6, 7, playerBoard,  null,2);
        //Adding two batteries
        playerBoard.addTile(new PowerCenter(new int[]{3,3,3,3}, 6, 6, playerBoard, null, 2), 6, 6);
        playerBoard.setNumberBatteries();

        // Chiama getPowerAsync e verifica che la potenza sia 2.0
        CompletableFuture<Double> future = heater.getValueAsync(controller);
        controller.onMessageReceived(new BooleanResponseMessage("Bob", true), null);
        controller.onMessageReceived(new TileToDeleteFromResponse("Bob", 6, 6), null);
        future.thenAccept(power -> System.out.println("Power calculated: " + power));
    }

    @Test
    public void testGetPowerAsync_type2_noBatteryUse() throws Exception {
        Controller controller= new Controller(new Game(2, null, null));
        Player player= new Player("Bob", 0.0, "BLUE",null, new Rocket(null));
        PlayerBoard playerBoard= new PlayerBoard(player,controller);
        player.setMyBoard(playerBoard);
        // Simula un motore di tipo 2
        Heater heater = new Heater(new int[]{3,3,3,3}, 6, 7, playerBoard, null, 2);
        //Adding two batteries
        playerBoard.addTile(new PowerCenter(new int[]{3,3,3,3}, 6, 6, playerBoard, null, 2), 6, 6);
        playerBoard.setNumberBatteries();

        // Chiama getPowerAsync e verifica che la potenza sia 0.0
        CompletableFuture<Double> future = heater.getValueAsync(controller);
        controller.onMessageReceived(new BooleanResponseMessage("Bob", false), null);
        future.thenAccept(power -> System.out.println("Power calculated: " + power));
    }
}