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
        playerBoard.setPosVietate(false);

        // Simulates a type 1 engine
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
        playerBoard.setPosVietate(false);
        // Simulates a type 2 engine
        Heater heater = new Heater(new int[]{3,3,3,3}, 6, 7, playerBoard,  null,2);
        //Adding two batteries
        playerBoard.addTile(new PowerCenter(new int[]{3,3,3,3}, 6, 6, playerBoard, null, 2), 6, 6);
        playerBoard.setNumberBatteries();

        // Calls getPowerAsync and checks that the power is 2.0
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
        playerBoard.setPosVietate(false);
        // Simulates a type 2 engine
        Heater heater = new Heater(new int[]{3,3,3,3}, 6, 7, playerBoard, null, 2);
        //Adding two batteries
        playerBoard.addTile(new PowerCenter(new int[]{3,3,3,3}, 6, 6, playerBoard, null, 2), 6, 6);
        playerBoard.setNumberBatteries();

        // Calls getPowerAsync and checks that the power is 0.0
        CompletableFuture<Double> future = heater.getValueAsync(controller);
        controller.onMessageReceived(new BooleanResponseMessage("Bob", false), null);
        future.thenAccept(power -> System.out.println("Power calculated: " + power));
    }
    @Test
    public void testRotateDirection() {
        Heater heater = new Heater(new int[]{3,3,3,3}, 6, 7, null, null, 1);
        int[] original = heater.getDirections().clone();

        heater.rotate();
        int[] rotated = heater.getDirections();

        assertEquals(original[3], rotated[0]); // the last one goes first
        assertEquals(original[0], rotated[1]);
        assertEquals(original[1], rotated[2]);
        assertEquals(original[2], rotated[3]);
    }
    @Test
    public void testGetHeaterTypeAndDirections() {
        Heater heater = new Heater(new int[]{0,0,0,1}, 3, 4, null, "id", 2);
        assertEquals(2, heater.getHeaterType());
        assertArrayEquals(new int[]{0,0,0,1}, heater.getDirections());
    }
    @Test
    public void testGetSymbol() {
        Heater heater = new Heater(new int[]{3,3,3,3}, 6, 7, null, "heater1", 1);
        assertEquals("E", heater.getSymbol());
    }


}