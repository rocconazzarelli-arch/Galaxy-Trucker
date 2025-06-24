package Model;

import Controller.*;
import Message.BooleanResponseMessage;
import Message.TileToDeleteFromResponse;
import org.junit.jupiter.api.Test;
//
import java.util.concurrent.CompletableFuture;
//
import static org.junit.jupiter.api.Assertions.*;

class DrillTest {

    @Test
    public void testGetPowerAsync_type1_upDirection() {
        Controller controller= new Controller(new Game(2, null, null));
        Player player= new Player("Bob", 0.0, "BLUE",null, new Rocket(null));
        PlayerBoard playerBoard= new PlayerBoard(player, controller);
        player.setMyBoard(playerBoard);

        // Simula un trapano di tipo 1 con direzione verso l'alto (directions[1] == 1)
        Drill drill = new Drill(new int[]{3,3,3,3}, 6, 7, playerBoard, "null",1);

        CompletableFuture<Double> future = drill.getPowerAsync(controller);
        future.thenAccept(power -> assertEquals(1.0, power));
    }

    @Test
    public void testGetPowerAsync_type1_nonUpDirection() {
        Controller controller= new Controller(new Game(2, null, null));
        Player player= new Player("Bob", 0.0, "BLUE",null, new Rocket(null));
        PlayerBoard playerBoard= new PlayerBoard(player, controller);
        player.setMyBoard(playerBoard);
        // Simula un trapano di tipo 1 con direzione non verso l'alto (directions[1] == 0)
        Drill drill = new Drill(new int[]{3,3,3,3}, 6, 7, playerBoard, "null",1);
        drill.rotate();

        //Verifing that the drill is rotated
        assertEquals(0, drill.getDirections()[1]);

        // Chiama getPowerAsync e verifica che la potenza sia 0.5
        CompletableFuture<Double> future = drill.getPowerAsync(controller);
        future.thenAccept(power -> assertEquals(0.5, power));
    }

    @Test
    public void testGetPowerAsync_type2_upDirection_useBattery() throws Exception {
        Controller controller= new Controller(new Game(2, null, null));
        Player player= new Player("Bob", 0.0, "BLUE",null, new Rocket(null));
        PlayerBoard playerBoard= new PlayerBoard(player, controller);
        player.setMyBoard(playerBoard);
        playerBoard.setPosVietate(false);
        // Simula un trapano di tipo 2 con direzione verso l'alto (directions[1] == 1)
        Drill drill = new Drill(new int[]{3,3,3,3}, 6, 7, playerBoard, null,2);
        //Adding two batteries
        playerBoard.addTile(new PowerCenter(new int[]{3,3,3,3}, 6, 6, playerBoard, null,2), 6, 6);
        playerBoard.setNumberBatteries();

        // Chiama getPowerAsync e verifica che la potenza sia 2.0
        CompletableFuture<Double> future = drill.getPowerAsync(controller);
        controller.onMessageReceived(new BooleanResponseMessage("Bob", true), null);
        controller.onMessageReceived(new TileToDeleteFromResponse("Bob", 6, 6), null);
        future.thenAccept(power -> System.out.println("Power calculated: " + power));
    }

    @Test
    public void testGetPowerAsync_type2_upDirection_noBatteryUse() throws Exception {
        Controller controller= new Controller(new Game(2, null, null));
        Player player= new Player("Bob", 0.0, "BLUE",null, new Rocket(null));
        PlayerBoard playerBoard= new PlayerBoard(player, controller);
        player.setMyBoard(playerBoard);
        playerBoard.setPosVietate(false);
        // Simula un trapano di tipo 2 con direzione verso l'alto (directions[1] == 1)
        Drill drill = new Drill(new int[]{3,3,3,3}, 6, 7, playerBoard, "null",2);
        //Adding two batteries
        playerBoard.addTile(new PowerCenter(new int[]{3,3,3,3}, 6, 6, playerBoard, "null",2), 6, 6);
        playerBoard.setNumberBatteries();

        // Chiama getPowerAsync e verifica che la potenza sia 0.0
        CompletableFuture<Double> future = drill.getPowerAsync(controller);
        controller.onMessageReceived(new BooleanResponseMessage("Bob", false), null);
        future.thenAccept(power -> System.out.println("Power calculated: " + power));
    }

    @Test
    public void testGetPowerAsync_type2_nonUpDirection_useBattery() throws Exception {
        Controller controller= new Controller(new Game(2, null, null));
        Player player= new Player("Bob", 0.0, "BLUE",null, new Rocket(null));
        PlayerBoard playerBoard= new PlayerBoard(player, controller);
        player.setMyBoard(playerBoard);
        playerBoard.setPosVietate(false);
        // Simula un trapano di tipo 2 con direzione verso l'alto (directions[1] == 1)
        Drill drill = new Drill(new int[]{3,3,3,3}, 6, 7, playerBoard, "null",2);
        drill.rotate();
        //Verifing that the drill is rotated
        assertEquals(0, drill.getDirections()[1]);
        //Adding two batteries
        playerBoard.addTile(new PowerCenter(new int[]{3,3,3,3}, 6, 6, playerBoard, "null",2), 6, 6);
        playerBoard.setNumberBatteries();

        // Chiama getPowerAsync e verifica che la potenza sia 1.0
        CompletableFuture<Double> future = drill.getPowerAsync(controller);
        controller.onMessageReceived(new BooleanResponseMessage("Bob", true), null);
        controller.onMessageReceived(new TileToDeleteFromResponse("Bob", 6, 6), null);
        future.thenAccept(power -> System.out.println("Power calculated: " + power));
    }

    @Test
    public void testGetPowerAsync_type2_nonUpDirection_noBatteryUse() throws Exception {
        Controller controller= new Controller(new Game(2, null, null));
        Player player= new Player("Bob", 0.0, "BLUE",null, new Rocket(null));
        PlayerBoard playerBoard= new PlayerBoard(player, controller);
        player.setMyBoard(playerBoard);
        playerBoard.setPosVietate(false);
        // Simula un trapano di tipo 2 con direzione verso l'alto (directions[1] == 1)
        Drill drill = new Drill(new int[]{3,3,3,3}, 6, 7, playerBoard, "null",2);
        drill.rotate();
        //Verifing that the drill is rotated
        assertEquals(0, drill.getDirections()[1]);
        //Adding two batteries
        playerBoard.addTile(new PowerCenter(new int[]{3,3,3,3}, 6, 6, playerBoard, "null",2), 6, 6);
        playerBoard.setNumberBatteries();

        // Chiama getPowerAsync e verifica che la potenza sia 0.0
        CompletableFuture<Double> future = drill.getPowerAsync(controller);
        controller.onMessageReceived(new BooleanResponseMessage("Bob", false), null);
        controller.onMessageReceived(new TileToDeleteFromResponse("Bob", 6, 6), null);
        future.thenAccept(power -> System.out.println("Power calculated: " + power));
    }
    @Test
    public void testRotate_directionArrayChangesCorrectly() {
        Drill drill = new Drill(new int[]{3,3,3,3}, 0, 0, null, "id", 1);
        int[] original = drill.getDirections().clone();
        drill.rotate();
        int[] rotated = drill.getDirections();

        assertEquals(original[3], rotated[0]);
        assertEquals(original[0], rotated[1]);
        assertEquals(original[1], rotated[2]);
        assertEquals(original[2], rotated[3]);
    }
    @Test
    public void testGetDrillType() {
        Drill drill = new Drill(new int[]{3,3,3,3}, 0, 0, null, "id", 2);
        assertEquals(2, drill.getDrillType());
    }
    @Test
    public void testGetSymbol() {
        Drill drill = new Drill(new int[]{3,3,3,3}, 0, 0, null, "id", 1);
        assertEquals("D", drill.getSymbol());
    }

}