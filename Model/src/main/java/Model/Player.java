package Model;

public class Player {

    private String nickname;
    private double score;
    private String color;
    private PlayerBoard myBoard;
    private Rocket myRocket;
    private Tile tileInHand;
    private Card pickedCard;


    public Player(String nickname, Double score, String color, PlayerBoard myBoard, Rocket myRocket) {
        this.nickname = nickname;
        this.score = 0;
        this.color = color;
        this.myBoard = myBoard;
        this.myRocket = myRocket;
        this.pickedCard = null;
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

    public void setMyBoard(PlayerBoard myBoard) {
        this.myBoard = myBoard;
    }

    public Tile getTileInHand() {
        return tileInHand;
    }
    public void setTileInHand(Tile tile) {
        this.tileInHand = tile;
    }

    // Method to set the picked card
    public void pickCard(Card card) {
        this.pickedCard = card;  // Store the picked card
    }

    // Getter method to retrieve the picked card
    public Card getPickedCard() {
        return this.pickedCard;
    }

    public boolean hasCompletedAssembly() {
    }

    public void setHasCompletedAssembly(boolean b) {
    }
}
