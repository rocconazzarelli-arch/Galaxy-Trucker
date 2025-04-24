package Model;

import Controller.Controller;

public class Player {

    private String nickname;
    private double score;
    private String color;
    private PlayerBoard myBoard;
    private Rocket myRocket;
    private Tile tileInHand;
    private Card pickedCard;
    private boolean hasCompletedAssembly;
    private Controller controller;


    public Player(String nickname, Double score, String color, PlayerBoard myBoard, Rocket myRocket) {
        this.nickname = nickname;
        this.score = 0;
        this.color = color;
        this.myBoard = myBoard;
        this.myRocket = myRocket;
        this.hasCompletedAssembly = false;
        this.pickedCard = null;
        this.tileInHand = null;

    }

    public String getNickname() {
        return nickname;
    }

    public double getScore() {
        return score;
    }

    public void addScore(int score) {
        this.score += score;
    }

    public String getColor() {
        return color;
    }

    public PlayerBoard getMyBoard() {
        return myBoard;
    }

    public Rocket getMyRocket() {
        return myRocket;
    }
    public void setMyRocket(Rocket myRocket) {
        this.myRocket = myRocket;
    }

    public void setMyBoard(PlayerBoard myBoard) {
        this.myBoard = myBoard;
    }

    public Tile getTileInHand() {
        return tileInHand;
    }
    public void setTileInHand(Tile tile) {
        this.tileInHand = tile;
    }


    public boolean hasCompletedAssembly() {
        return hasCompletedAssembly;
    }



    public void setHasCompletedAssembly(boolean hasCompletedAssembly) {
        this.hasCompletedAssembly = hasCompletedAssembly;
    }

    public Card getPickedCard() {
        return pickedCard;
    }

    public void setPickedCard(Card pickedCard) {
        this.pickedCard = pickedCard;
    }

    public void applyCardEffect(Gameboard gameboard, Controller controller) {
        if (pickedCard != null) {
            pickedCard.accept(new CardEffectVisitor(), gameboard, controller);
        } else {
            System.out.println("No card picked, cannot apply effect.");
        }
    }



}
