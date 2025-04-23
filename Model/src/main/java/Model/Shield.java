package Model;

public class Shield extends Tile {


    private int[] defence; // 1 = scudo attivo su quel lato, 0 = nessuno scudo

    // Costruttore
    public Shield(int[] connectors, int row, int column, PlayerBoard playerBoard, int[] defence) {
        super(connectors, row, column, playerBoard);
        this.defence = defence;
    }

    // Metodo per ottenere i lati protetti dallo scudo
    public int[] getDefence() {
        return defence;
    }
    @Override
    public void rotate() {
        super.rotate(); // ruota i connectors

        //rotates the direction of the shield
        int[] defence = getDefence();
        int last = defence[defence.length - 1];
        for (int i = defence.length - 1; i > 0; i--) {
            defence[i] = defence[i - 1];
        }
        defence[0] = last;
    }
}

