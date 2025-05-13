
package Message;

import Model.*;

public class PassengerTileResponse extends Message {

    private final int choice;
    private final int passengerChoice;
    private final Tile selectedTile;

    public PassengerTileResponse(String sender, int choice, int passengerChoice, Tile selectedTile) {
        super(sender, MessageType.RESPONSE);
        this.choice = choice;
        this.passengerChoice = passengerChoice;
        this.selectedTile = selectedTile;
    }

    public int getAnswer() {
        return this.choice;
    }

    public int getPassengerChoice() {
        return this.passengerChoice;
    }

    public Tile getSelectedTile(){
        return this.selectedTile;
    }

}
