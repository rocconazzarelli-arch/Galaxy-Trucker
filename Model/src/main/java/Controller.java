public class Controller {
    private Game game;
    private Player winner;

    public Game getGame(){return game;}


    public void onMessageReceived(Message receivedMessage) {
        //System.out.println("Ricevuto messaggio da: " + receivedMessage.getSender() + " Di tipo: " + receivedMessage.getType().toString());
        switch (receivedMessage.getType()) {
            case MAX_PLAYERS_FOR_GAME:
                //...
                break;
            case USER_INFO:
                //...
                break;
            case PICK_OBJECT:
                //...
                break;
            case PUT_OBJECT:
                break;
            //case CHAT:
            // ChatMessage ncm = (ChatMessage) receivedMessage;
            // if(!ncm.getDest().equals("SEE"))game.addChatMessage(ncm);
            // this.update(ncm);
            // break;
            //case CHATLOG:
            // ChatLogMessage clm = (ChatLogMessage)receivedMessage;
            // this.update(new ChatLogMessage(clm.getSender(),game.getChatLog(),clm.getTurnState()));
            // break;
            // default:
            // this.update(new GenericErrorMessage(game.getPlayerInTurn().getNickname().concat(":GENERIC"), "Message type: " + receivedMessage.getType().toString() + " is not valid."));
        }
    }




    public void calcPoints() {
        int[] arrivalPoints = {8, 6, 4, 2};
        int index = 0;

        Player bestShipPlayer = null;
        int minOpenConnectors = Integer.MAX_VALUE;

        for (Rocket rocket : game.getPlayers()) {
            Player player = rocket.getRocketPlayer();
            // Assegna punti per ordine d'arrivo
            if (index < arrivalPoints.length) {
                player.addScore(arrivalPoints[index]);
            }
            // Calcola i connettori esposti del giocatore
            int openConnectors = player.getMyBoard().countOpenConnectors();
            if (openConnectors < minOpenConnectors) {
                minOpenConnectors = openConnectors;
                bestShipPlayer = player;
            }
            // 3. Calcola i punti dei cargo presenti sulle tile di tipo Storage
            Tile[][] matrixBoard = player.getMyBoard().getMatrixBoard();
            for (int row = 0; row < matrixBoard.length; row++) {
                for (int col = 0; col < matrixBoard[0].length; col++) {
                    Tile tile = matrixBoard[row][col];
                    if (tile instanceof Storage) {
                        Storage storage = (Storage) tile;
                        int value = storage.checkTotalValue();
                        player.addScore(value);
                    }
                }
            }
            index++;
        }

        //Assegna i punti bonus alla nave migliore
        if (bestShipPlayer != null) {
            bestShipPlayer.addScore(4);
        }
    }

    public void setWinner(){
        Player winnerCandidate = null;
        double maxScore = 0;
        for (Rocket rocket : game.getPlayers()) {
            Player player = rocket.getRocketPlayer();
            double playerScore = player.getScore();  // presumo ci sia un getScore()

            if (playerScore > maxScore) {
                maxScore = playerScore;
                winnerCandidate = player;
            }
        }
        if (winnerCandidate != null) {
            this.winner = winnerCandidate;
        }
    }
}