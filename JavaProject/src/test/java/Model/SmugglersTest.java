package Model;

import Controller.Controller;
import Message.TileToDeleteFromResponse;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SmugglersTest {

    @Test
    void playCard_winningTest() throws Exception {
        Game game = new Game(2, null, null);
        Controller controller = new Controller(game);
        game.setController(controller);
        game.newPlayer("Alice");
        game.newPlayer("Bob");
        game.initializeGameBoard();
        game.initializeDeck();
        game.getBoard().setController(controller);
        setShip(game, 0);
        setShip_loser(game, 1);
        controller.preparePlayerForGame(game.getPlayers().get(0).getRocketPlayer());
        controller.preparePlayerForGame(game.getPlayers().get(1).getRocketPlayer());
        Card card= new Smugglers(null, 0, 1,1, 1, 0,new ArrayList<>(List.of(3,2,1)) , 2);
        card.accept(controller, game.getBoard(), controller);
    }
    @Test
    void playCard_loserAndWinnerTest() throws Exception {
        Game game = new Game(2, null, null);
        Controller controller = new Controller(game);
        game.setController(controller);
        game.newPlayer("Alice");
        game.newPlayer("Bob");
        game.initializeGameBoard();
        game.initializeDeck();
        game.getBoard().setController(controller);
        setShip_loser(game, 0);
        setShip(game, 1);
        controller.preparePlayerForGame(game.getPlayers().get(0).getRocketPlayer());
        controller.preparePlayerForGame(game.getPlayers().get(1).getRocketPlayer());
        Card card= new Smugglers(null, 0, 1,1, 5, 0,new ArrayList<>(List.of(3,2,1)) , 2);
        card.accept(controller, game.getBoard(), controller);
        controller.onMessageReceived(new TileToDeleteFromResponse("Alice",7,9 ), null);
        controller.onMessageReceived(new TileToDeleteFromResponse("Alice",8,7 ), null);
    }
    public void setShip(Game game, int index){
        // Takes Bob's PlayerBoard
        PlayerBoard board = game.getPlayers().get(index).getRocketPlayer().getMyBoard();

        // Adds two SHIELDs (they cover all 4 sides)
        board.addTile(new Shield(new int[]{3,3,3,3}, 6, 8, board,null), 6, 8); // above
        board.addTile(new Shield(new int[]{3,3,3,3}, 8, 5, board,null), 8, 5); // below
        board.getMatrixBoard()[8][5].rotate();
        board.getMatrixBoard()[8][5].rotate();
        // Heater
        board.addTile(new Heater(new int[]{0,3,3,0}, 9, 4, board,null, 1), 9, 4);
        board.addTile(new Heater(new int[]{3,3,3,0}, 9, 5, board,null, 1), 9, 5);
        board.addTile(new Heater(new int[]{3,3,0,0}, 9, 6, board,null, 1), 9, 6);
        board.addTile(new Heater(new int[]{0,3,3,0}, 9, 8, board,null, 1), 9, 8);
        board.addTile(new Heater(new int[]{3,3,3,0}, 9, 9, board,null, 1), 9, 9);
        board.addTile(new Heater(new int[]{3,3,0,0}, 9, 10, board,null, 1), 9, 10);

        // Drill
        board.addTile(new Drill(new int[]{0,0,3,3}, 7, 4, board,null, 1), 7, 4);
        board.addTile(new Drill(new int[]{0,0,3,3}, 6, 5, board,null, 1), 6, 5);
        board.addTile(new Drill(new int[]{0,0,0,3}, 5, 6, board,null, 1), 5, 6);
        //board.addTile(new Drill(new int[]{3,0,3,3}, 6, 7, board, 2), 6, 7);
        board.addTile(new Drill(new int[]{0,0,0,3}, 5, 8, board,null, 1), 5, 8);
        board.addTile(new Drill(new int[]{3,0,0,3}, 6, 9, board,null, 1), 6, 9);
        board.addTile(new Drill(new int[]{3,0,0,3}, 7, 10, board,null, 1), 7, 10);

        // General storage units
        board.addTile(new Storage(new int[]{3,3,3,3}, 8, 9, board,null, 3, false), 8, 9);
        // Storage for the red ones
        board.addTile(new Storage(new int[]{3,3,3,3}, 8, 8, board,null, 1, true), 8, 8);
        board.addTile(new Storage(new int[]{3,3,3,3}, 7, 5, board,null, 1, true), 7, 5);

        // HousingUnit with 2 astronauts
        board.addTile(new HousingUnit(new int[]{3,3,3,3}, 8, 7, board,null), 8, 7);
        ((HousingUnit)board.getMatrixBoard()[8][7]).addAstronauts();

        // Purple alien add-on next to the housing unit
        board.addTile(new HousingUnit(new int[]{3,3,3,3}, 7, 9, board,null), 7, 9);
        board.addTile(new AlienAddOn(new int[]{3,3,3,3}, 7, 8, board,null, AlienColor.PURPLE), 7, 8);
        ((HousingUnit)board.getMatrixBoard()[7][9]).setAlienAddOnTrue();
        ((HousingUnit)board.getMatrixBoard()[7][9]).addAlien(AlienColor.PURPLE, new Controller());
        // Brown alien add-on next to the other housing unit
        board.addTile(new HousingUnit(new int[]{3,3,3,3}, 6, 6, board,null), 6, 6);
        board.addTile(new AlienAddOn(new int[]{3,3,3,3}, 7, 6, board,null, AlienColor.BROWN), 7, 6);
        ((HousingUnit)board.getMatrixBoard()[6][6]).setAlienAddOnTrue();
        ((HousingUnit)board.getMatrixBoard()[6][6]).addAlien(AlienColor.BROWN, new Controller());

        // PowerCenter
        board.addTile(new PowerCenter(new int[]{3,3,3,3}, 8, 4, board,null, 2), 8, 4);
        board.addTile(new PowerCenter(new int[]{3,3,3,3}, 8, 6, board,null, 3), 8, 6);
        board.addTile(new PowerCenter(new int[]{3,3,3,3}, 8, 10, board,null, 2), 8, 10);

        System.out.println(game.getPlayers().get(index).getRocketPlayer().getNickname() + ": 🚀 Ship completed!");
    }
    public void setShip_loser(Game game, int index){
        // Takes Bob's PlayerBoard
        PlayerBoard board = game.getPlayers().get(index).getRocketPlayer().getMyBoard();

        // Adds two SHIELDs (they cover all 4 sides)
        board.addTile(new Shield(new int[]{3,3,3,3}, 6, 8, board,null), 6, 8); // above
        board.addTile(new Shield(new int[]{3,3,3,3}, 8, 5, board,null), 8, 5); // below
        board.getMatrixBoard()[8][5].rotate();
        board.getMatrixBoard()[8][5].rotate();
        // Heater
        board.addTile(new Heater(new int[]{0,3,3,0}, 9, 4, board,null, 1), 9, 4);
        board.addTile(new Heater(new int[]{3,3,3,0}, 9, 5, board,null, 1), 9, 5);
        board.addTile(new Heater(new int[]{3,3,0,0}, 9, 6, board,null, 1), 9, 6);
        board.addTile(new Heater(new int[]{0,3,3,0}, 9, 8, board,null, 1), 9, 8);
        board.addTile(new Heater(new int[]{3,3,3,0}, 9, 9, board,null, 1), 9, 9);
        board.addTile(new Heater(new int[]{3,3,0,0}, 9, 10, board,null, 1), 9, 10);

        // Drill
        board.addTile(new Drill(new int[]{0,0,3,3}, 7, 4, board,null, 1), 7, 4);
//        board.addTile(new Drill(new int[]{0,0,3,3}, 6, 5, board, 1), 6, 5);
//        board.addTile(new Drill(new int[]{0,0,0,3}, 5, 6, board, 1), 5, 6);
//        board.addTile(new Drill(new int[]{3,0,3,3}, 6, 7, board, 2), 6, 7);
//        board.addTile(new Drill(new int[]{0,0,0,3}, 5, 8, board, 1), 5, 8);
//        board.addTile(new Drill(new int[]{3,0,0,3}, 6, 9, board, 1), 6, 9);
//        board.addTile(new Drill(new int[]{3,0,0,3}, 7, 10, board, 1), 7, 10);

        // General storage units
        board.addTile(new Storage(new int[]{3,3,3,3}, 8, 9, board,null, 3, false), 8, 9);
        // Storage for the red ones
        board.addTile(new Storage(new int[]{3,3,3,3}, 8, 8, board,null, 1, true), 8, 8);
        board.addTile(new Storage(new int[]{3,3,3,3}, 7, 5, board,null, 1, true), 7, 5);

        // HousingUnit with 2 astronauts
        board.addTile(new HousingUnit(new int[]{3,3,3,3}, 8, 7, board,null), 8, 7);
        ((HousingUnit)board.getMatrixBoard()[8][7]).addAstronauts();

        // Purple alien add-on next to the housing unit
        board.addTile(new HousingUnit(new int[]{3,3,3,3}, 7, 9, board,null), 7, 9);
        board.addTile(new AlienAddOn(new int[]{3,3,3,3}, 7, 8, board,null, AlienColor.PURPLE), 7, 8);
        ((HousingUnit)board.getMatrixBoard()[7][9]).setAlienAddOnTrue();
        ((HousingUnit)board.getMatrixBoard()[7][9]).addAlien(AlienColor.PURPLE, new Controller());
        // Brown alien add-on next to the other housing unit
        board.addTile(new HousingUnit(new int[]{3,3,3,3}, 6, 6, board,null), 6, 6);
        board.addTile(new AlienAddOn(new int[]{3,3,3,3}, 7, 6, board,null, AlienColor.BROWN), 7, 6);
        ((HousingUnit)board.getMatrixBoard()[6][6]).setAlienAddOnTrue();
        ((HousingUnit)board.getMatrixBoard()[6][6]).addAlien(AlienColor.BROWN, new Controller());

        // PowerCenter
        board.addTile(new PowerCenter(new int[]{3,3,3,3}, 8, 4, board,null, 2), 8, 4);
        board.addTile(new PowerCenter(new int[]{3,3,3,3}, 8, 6, board,null, 3), 8, 6);
        board.addTile(new PowerCenter(new int[]{3,3,3,3}, 8, 10, board,null, 2), 8, 10);

        System.out.println(game.getPlayers().get(index).getRocketPlayer().getNickname() + ": 🚀 Ship completed!");
    }
}