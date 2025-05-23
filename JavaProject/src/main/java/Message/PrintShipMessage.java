package Message;

public class PrintShipMessage extends Message{

        private String nickname;
        private String shipRepresentation;

        public PrintShipMessage(String nickname, String shipRepresentation) {
            super(nickname, MessageType.PRINT_SHIP);
            this.nickname = nickname;
            this.shipRepresentation = shipRepresentation;
        }

        public String getNickname() {
            return nickname;
        }

        public String getShipRepresentation() {
            return shipRepresentation;
        }

}
