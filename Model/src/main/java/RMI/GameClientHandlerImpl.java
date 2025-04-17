package RMI;

import Controller.Controller;
import Message.Message;

public class GameClientHandlerImpl implements GameClientHandler {

    private Controller controller;

    public GameClientHandlerImpl(Controller controller) {
        this.controller = controller;
    }

    @Override
    public void handleMessage(Message message) {
        switch (message.getType()) {
            case ASK_TILE_DECISION -> {



            }

        }

    }
}
