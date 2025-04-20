package Model;

public class Tile {
    public int row;
    public int column;
    private PlayerBoard playerBoard;
    public int[] connectors; //[sx, up, dx, down]

    public Tile(int[] connectors, int row, int column, PlayerBoard playerBoard) {
        this.connectors = connectors;
        this.row = row;
        this.column = column;
        this.playerBoard = playerBoard;
    }

    public int[] getConnectors() {
        return this.connectors;
    }

    //Puts the tile in the player's stock
    //This method need to know which player wants to reserve the tile
    public void reserveTile(Player player) {
        PlayerBoard board = player.getMyBoard();
        this.playerBoard = board; //I'm assigning this tile to the player board since the player needs to use it if he wants to reserve it
        Tile[] stock = board.getStockInitialArray();
        for (int i = 0; i < stock.length; i++) {
            if (stock[i] == null) {
                stock[i] = this; // Inserisce la Tile nello stock
                return;
            }
        }
        //If the array is full
        System.out.println("Error: the stock is full");
    }

    //This rotates the tile towards the right
    //[sx, up, dx, down] → [down, sx, up, dx]
    public void rotate() {
        int[] connectors = getConnectors();
        int last = connectors[connectors.length - 1];
        for (int i = connectors.length - 1; i > 0; i--) {
            connectors[i] = connectors[i - 1];
        }
        connectors[0] = last;
    }


    public PlayerBoard getPlayerBoard() {
        return playerBoard;
    }

    public void setPlayerBoard(PlayerBoard playerBoard) {
        this.playerBoard = playerBoard;
    }

    public int getRow() {
        return row;
    }

    public void setRow(int row) {
        this.row = row;
    }

    public int getCol() {
        return column;
    }

    public void setCol(int column) {
        this.column = column;
    }

}
