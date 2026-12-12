package Model;

import Controller.Controller;
import Message.BooleanResponseMessage;
import Message.TileToDeleteFromResponse;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EpidemicTest {
    @Test
    void playCardTest_2Connected_Astronauts() throws Exception {
        Game game = new Game(2, null, null);
        Controller controller = new Controller(game);
        game.setController(controller);
        game.newPlayer("Bob");
        game.initializeGameBoard();
        game.initializeDeck();
        game.getBoard().setController(controller);
        PlayerBoard board = game.getPlayers().get(0).getRocketPlayer().getMyBoard();
        //ship
        board.addTile(new CentralHousingUnit(new int[]{3,3,3,3}, 7, 7, board,null), 7, 7);
        board.addTile(new HousingUnit(new int[]{3,3,3,3}, 8, 7, board,null), 8, 7);
        ((HousingUnit)board.getMatrixBoard()[8][7]).addAstronauts();

        controller.preparePlayerForGame(game.getPlayers().get(0).getRocketPlayer());
        System.out.println("Current passengers: "+ board.checkPassengersPower()); //4

        Card card= new Epidemic(null, 0, 0,2,0);
        card.accept(controller, game.getBoard(), controller);
        System.out.println("New number of passengers: "+ board.checkPassengersPower()); //2

    }
    @Test
    void playCardTest_2Connected_Alien() throws Exception {
        Game game = new Game(2, null, null);
        Controller controller = new Controller(game);
        game.setController(controller);
        game.newPlayer("Bob");
        game.initializeGameBoard();
        game.initializeDeck();
        game.getBoard().setController(controller);
        PlayerBoard board = game.getPlayers().get(0).getRocketPlayer().getMyBoard();
        //ship
        board.addTile(new CentralHousingUnit(new int[]{3,3,3,3}, 7, 7, board,null), 7, 7);
        board.addTile(new HousingUnit(new int[]{3,3,3,3}, 7, 8, board,null), 7, 8);
        board.addTile(new AlienAddOn(new int[]{3,3,3,3}, 7, 9, board,null, AlienColor.PURPLE), 7, 9);
        ((HousingUnit)board.getMatrixBoard()[7][8]).setAlienAddOnTrue();
        ((HousingUnit)board.getMatrixBoard()[7][8]).addAlien(AlienColor.PURPLE, new Controller());

        controller.preparePlayerForGame(game.getPlayers().get(0).getRocketPlayer());
        System.out.println("Current passengers: "+ board.checkPassengersPower()); //4

        Card card= new Epidemic(null, 0, 0,2,0);
        card.accept(controller, game.getBoard(), controller);
        System.out.println("New number of passengers: "+ board.checkPassengersPower()); //1
    }
    @Test
    void playCardTest_2PairsConnected() throws Exception {
        Game game = new Game(2, null, null);
        Controller controller = new Controller(game);
        game.setController(controller);
        game.newPlayer("Bob");
        game.initializeGameBoard();
        game.initializeDeck();
        game.getBoard().setController(controller);
        PlayerBoard board = game.getPlayers().get(0).getRocketPlayer().getMyBoard();
        //ship
        board.addTile(new CentralHousingUnit(new int[]{3,3,3,3}, 7, 7, board,null), 7, 7);
        board.addTile(new HousingUnit(new int[]{3,3,3,3}, 7, 8, board,null), 7, 8);
        board.addTile(new AlienAddOn(new int[]{3,3,3,3}, 7, 9, board,null, AlienColor.PURPLE), 7, 9);
        ((HousingUnit)board.getMatrixBoard()[7][8]).setAlienAddOnTrue();
        ((HousingUnit)board.getMatrixBoard()[7][8]).addAlien(AlienColor.PURPLE, new Controller());
        board.addTile(new Pipe(new int[]{3,3,3,3}, 7, 6, board,null), 7, 6);
        board.addTile(new HousingUnit(new int[]{3,3,3,3}, 7, 5, board,null), 7, 5);
        ((HousingUnit)board.getMatrixBoard()[7][5]).addAstronauts();
        board.addTile(new HousingUnit(new int[]{3,3,3,3}, 8, 5, board,null), 8, 5);
        ((HousingUnit)board.getMatrixBoard()[8][5]).addAstronauts();

        controller.preparePlayerForGame(game.getPlayers().get(0).getRocketPlayer());
        System.out.println("Current passengers: "+ board.checkPassengersPower()); //8

        Card card= new Epidemic(null, 0, 0,2,0);
        card.accept(controller, game.getBoard(), controller);
        System.out.println("New number of passengers: "+ board.checkPassengersPower()); //3
    }
    @Test
    void playCardTest_4ConnectedToCHU() throws Exception {
        Game game = new Game(2, null, null);
        Controller controller = new Controller(game);
        game.setController(controller);
        game.newPlayer("Bob");
        game.initializeGameBoard();
        game.initializeDeck();
        game.getBoard().setController(controller);
        PlayerBoard board = game.getPlayers().get(0).getRocketPlayer().getMyBoard();
        //ship
        board.addTile(new CentralHousingUnit(new int[]{3,3,3,3}, 7, 7, board,null), 7, 7);
        board.addTile(new HousingUnit(new int[]{3,3,3,3}, 7, 8, board,null), 7, 8);
        board.addTile(new AlienAddOn(new int[]{3,3,3,3}, 7, 9, board,null, AlienColor.PURPLE), 7, 9);
        ((HousingUnit)board.getMatrixBoard()[7][8]).setAlienAddOnTrue();
        ((HousingUnit)board.getMatrixBoard()[7][8]).addAlien(AlienColor.PURPLE, new Controller());
        board.addTile(new HousingUnit(new int[]{3,3,3,3}, 7, 6, board,null), 7, 6);
        ((HousingUnit)board.getMatrixBoard()[7][6]).addAstronauts();
        board.addTile(new HousingUnit(new int[]{3,3,3,3}, 6, 7, board,null), 6, 7);
        ((HousingUnit)board.getMatrixBoard()[6][7]).addAstronauts();

        controller.preparePlayerForGame(game.getPlayers().get(0).getRocketPlayer());
        System.out.println("Current passengers: "+ board.checkPassengersPower()); //8

        Card card= new Epidemic(null, 0, 0,2,0);
        card.accept(controller, game.getBoard(), controller);
        System.out.println("New number of passengers: "+ board.checkPassengersPower()); //3
    }
}