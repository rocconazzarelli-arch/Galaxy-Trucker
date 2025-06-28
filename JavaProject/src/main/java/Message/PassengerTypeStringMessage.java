package Message;

public class PassengerTypeStringMessage extends Message {
    private final String choice;  // "ASTRONAUTS", "BROWN", "PURPLE"
    private final int row;
    private final int col;

    public PassengerTypeStringMessage(String sender, String choice, int row, int col) {
        super(sender, MessageType.PASSENGER_TYPE_RESPONSE); // aggiungi l'enum se serve
        this.choice = choice;
        this.row = row;
        this.col = col;
    }

    public String getChoice() {
        return this.choice;
    }
    public int getRow() {return this.row;}
    public int getCol() {return this.col;}

}
