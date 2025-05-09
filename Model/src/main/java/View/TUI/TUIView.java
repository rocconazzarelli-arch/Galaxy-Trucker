import java.util.List;
import java.util.Map;


import View.View;


import Model.Tile;
import Message.*;
import Network.ClientConnection;

import java.util.Scanner;

public class TUIView implements View {
    private final Scanner scanner;
    private final ClientConnection connection;

    public TUIView(ClientConnection connection) {
        this.scanner = new Scanner(System.in);
        this.connection = connection;
    }

    @Override
    public String askNickname() {
        System.out.print("Inserisci il tuo nickname: ");
        return scanner.nextLine();
    }

    @Override
    public void showLobby(String[] players) {
        System.out.println("Lobby attuale:");
        for (String player : players) {
            System.out.println("- " + player);
        }
    }

    @Override
    public void askPlayersNumber() {
        System.out.print("Inserisci il numero di giocatori: ");
        int numPlayers = scanner.nextInt();
        scanner.nextLine();
        sendMessageTUI(new MaxPlayersMessage(this.connection.getNickname(), numPlayers));
    }

    @Override
    public void askTileDecision(String sender, Tile tile) {
        System.out.println("Hai pescato la tile: " + tile);
        System.out.println("Cosa vuoi fare? (1 = piazzare, 2 = riservare, 3 = scartare)");
        int choice = scanner.nextInt();
        scanner.nextLine();

        TileDecisionType choice_enum;
        switch (choice) {
            case 1 -> choice_enum = TileDecisionType.PLACE;
            case 2 -> choice_enum = TileDecisionType.RESERVE;
            case 3 -> choice_enum = TileDecisionType.DISCARD;
            default -> {
                System.out.println("Scelta non valida, uso PLACE di default.");
                choice_enum = TileDecisionType.PLACE;
            }
        }

        scanner.nextLine();
        sendMessageTUI(new TileDecisionResponseMessage(sender, choice_enum, tile));
    }

    @Override
    public void askTilePlacement(String sender, Tile tile) {
        System.out.println("Dove vuoi piazzare la tile " + tile + "?");
        System.out.print("Inserisci riga: ");
        int row = scanner.nextInt();
        System.out.print("Inserisci colonna: ");
        int col = scanner.nextInt();
        scanner.nextLine();
        sendMessageTUI(new TilePlacementResponseMessage(sender, row, col));
    }

    @Override
    public void askKeepCargo(String cargoColor) {
        System.out.println("Vuoi tenere il cargo " + cargoColor + "? (s/n)");
        String response = scanner.nextLine();
        boolean keep = response.equalsIgnoreCase("s");
        sendMessageTUI(new AskKeepCargoMessage(this.connection.getNickname(),keep));
    }

    @Override
    public void askPassengerType() {
        System.out.println("Quale passeggero vuoi posizionare? (1 = astronauta, 2 = alieno marrone, 3 = alieno viola)");
        int choice = scanner.nextInt();
        scanner.nextLine();
        sendMessageTUI(new PassengerTypeStringMessage(this.connection.getNickname(), choice));
    }

    @Override
    public void askUseShield(int direction) {
        System.out.println("Vuoi usare lo scudo contro un colpo da direzione " + direction + "? (s/n)");
        String response = scanner.nextLine();
        boolean useShield = response.equalsIgnoreCase("s");
        sendMessageTUI(new BooleanResponseMessage(this.connection.getNickname(), useShield));
    }

    @Override
    public void showWinner(String winnerName) {
        System.out.println("Il vincitore è: " + winnerName);
    }

    @Override
    public void showMessage(String message) {
        System.out.println(message);
    }


    private void sendMessageTUI(Message message) {
        try {
            connection.sendMessage(message);
        } catch (Exception e) {
            System.out.println("Errore nell'invio del messaggio: " + e.getMessage());
        }
    }

    @Override
    public void showLoginResponse(boolean validNickname, boolean connectionEstablished) {
        System.out.println("Login response: validNickname=" + validNickname + ", connectionEstablished=" + connectionEstablished);
    }

    @Override
    public void showGenericMessage(String genericMessage) {
        System.out.println(genericMessage);
    }

    @Override
    public void showPlayersList(List<String> players) {
        System.out.println("Lista giocatori:");
        for (String player : players) {
            System.out.println("- " + player);
        }
    }

    @Override
    public void showScoreBoard(Map<String, Integer> scoreBoardMap) {
        System.out.println("Classifica:");
        scoreBoardMap.forEach((player, score) -> System.out.println(player + ": " + score));
    }

    @Override
    public void switchToWaitingRoom() {
        System.out.println("Sei nella sala d'attesa...");
    }

    @Override
    public void switchToGameRoom() {
        System.out.println("La partita è iniziata!");
    }

    @Override
    public void askColumnAndPositions() {
        System.out.print("Inserisci la colonna: ");
        int col = scanner.nextInt();
        System.out.print("Inserisci la riga: ");
        int row = scanner.nextInt();
        scanner.nextLine();
        sendMessageTUI(new TilePlacementResponseMessage(connection.getNickname(), row, col));
    }

    @Override
    public void askDrawCard(String sender) {
        System.out.println(sender + " ha pescato una carta.");
    }

    @Override
    public void askExplore(String sender) {
        System.out.println(sender + " sta esplorando un pianeta.");
    }

    @Override
    public void askWhichPlanet(String sender, List<String> availablePlanets) {
        System.out.println(sender + ", scegli un pianeta:");
        for (int i = 0; i < availablePlanets.size(); i++) {
            System.out.println((i + 1) + ": " + availablePlanets.get(i));
        }
        int choice = scanner.nextInt();
        scanner.nextLine();
        sendMessageTUI(new PlanetChoiceMessage(sender, availablePlanets.get(choice - 1)));
    }

    @Override
    public void askCargoPlacement(String sender, String cargoType) {
        System.out.println(sender + ", dove vuoi piazzare il cargo di tipo " + cargoType + "?");
        int row = scanner.nextInt();
        int col = scanner.nextInt();
        scanner.nextLine();
        sendMessageTUI(new CargoPlacementResponseMessage(sender, cargoType, row, col));
    }

    @Override
    public void askBatteryTile(String sender) {
        System.out.println(sender + ", vuoi usare una batteria per attivare la tile? (s/n)");
        String response = scanner.nextLine();
        boolean useBattery = response.equalsIgnoreCase("s");
        sendMessageTUI(new UseBatteryResponseMessage(sender, useBattery));
    }

    @Override
    public void askPassengerTile(String sender) {
        System.out.println(sender + ", quale passeggero vuoi posizionare?");
        String passengerType = scanner.nextLine();
        sendMessageTUI(new PassengerTypeResponseMessage(sender, passengerType));
    }

    @Override
    public void askUseBatteryShield(String sender, int direction) {
        System.out.println(sender + ", vuoi usare lo scudo a batteria contro direzione " + direction + "? (s/n)");
        String response = scanner.nextLine();
        boolean useShield = response.equalsIgnoreCase("s");
        sendMessageTUI(new UseBatteryShieldResponseMessage(sender, useShield, direction));
    }

    @Override
    public void askUseBatteryDrill(String sender) {
        System.out.println(sender + ", vuoi usare la batteria per il trapano? (s/n)");
        String response = scanner.nextLine();
        boolean useDrill = response.equalsIgnoreCase("s");
        sendMessageTUI(new UseBatteryDrillResponseMessage(sender, useDrill));
    }

    @Override
    public void askUseBatteryHeater(String sender) {
        System.out.println(sender + ", vuoi usare la batteria per il riscaldatore? (s/n)");
        String response = scanner.nextLine();
        boolean useHeater = response.equalsIgnoreCase("s");
        sendMessageTUI(new UseBatteryHeaterResponseMessage(sender, useHeater));
    }

    @Override
    public void askPassengerType(String sender) {
        System.out.println(sender + ", scegli il tipo di passeggero (1 = astronauta, 2 = alieno marrone, 3 = alieno viola):");
        int choice = scanner.nextInt();
        scanner.nextLine();

        PassengerType passengerType;
        switch (choice) {
            case 1 -> passengerType = PassengerType.ASTRONAUT;
            case 2 -> passengerType = PassengerType.BROWN_ALIEN;
            case 3 -> passengerType = PassengerType.PURPLE_ALIEN;
            default -> {
                System.out.println("Scelta non valida, selezionato astronauta di default.");
                passengerType = PassengerType.ASTRONAUT;
            }
        }

        sendMessageTUI(new PassengerTypeStringMessage(sender, passengerType));
    }

    @Override
    public void startBuildPhase(int hourglassTime, int maxFlips) {
        System.out.println("Fase di costruzione iniziata: " + hourglassTime + " secondi, massimo " + maxFlips + " giri di clessidra.");
    }

    @Override
    public void startFlightPhase() {
        System.out.println("Fase di volo iniziata!");
    }

    @Override
    public void showModelUpdate() {
        System.out.println("Modello aggiornato.");
    }

    @Override
    public void askColor(String sender, List<String> availableColors) {
        System.out.println(sender + ", scegli un colore:");
        for (int i = 0; i < availableColors.size(); i++) {
            System.out.println((i + 1) + ": " + availableColors.get(i));
        }
        int choice = scanner.nextInt();
        scanner.nextLine();
        sendMessageTUI(new ColorResponseMessage(sender, availableColors.get(choice - 1)));
    }

    @Override
    public void askReEnterGame(String nickname) {
        System.out.println(nickname + ", vuoi rientrare in partita? (s/n)");
        String input = scanner.nextLine();
        String reEnter = input.equalsIgnoreCase("s") ? "yes" : "no";
        sendMessageTUI(new ReEnterGameMessage(nickname, reEnter));
    }

    @Override
    public void showFirstPlayerMessage(String message) {
        System.out.println("Primo giocatore: " + message);
    }

    @Override
    public void showWinner(String winnerName, int score) {
        System.out.println("Il vincitore è " + winnerName + " con " + score + " punti!");
    }
}
