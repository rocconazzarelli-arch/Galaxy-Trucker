package Network;


import Controller.*;
import Model.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class RoomManager {

    private static final Map<String, GameRoom> rooms = new ConcurrentHashMap<>();

    public RoomManager(){};

    public boolean roomExists(String roomName)
    {
        return rooms.containsKey(roomName);
    }

    public GameRoom getGameRoom(String roomName) {
        return rooms.get(roomName);
    }


    public void addGameRoom(String roomName)
    {
        if (roomName != null && !rooms.containsKey(roomName)) {
            GameRoom newRoom = new GameRoom(roomName, new ArrayList<String>());
            rooms.put(roomName, newRoom);
        }
    }



    public Controller getControllerByPlayer(String nickname) {
        String roomName = getRoomNameByPlayer(nickname);
        if (roomName != null) {
            GameRoom room = rooms.get(roomName);
            if (room != null) {
                return room.getController();
            }
        }
        return null; // Controller not found or player not in any room
    }

    public static String getRoomNameByPlayer(String nickname) {
        for (Map.Entry<String, GameRoom> entry : rooms.entrySet()) {
            if (entry.getValue().getRoomMembers().contains(nickname)) {
                return entry.getKey();
            }
        }
        return null; // non trovato
    }

    public static synchronized GameRoom getOrCreateRoom(String roomName) {
        return rooms.computeIfAbsent(roomName, name -> new GameRoom(name, new ArrayList<>()));
    }

    public static Map<String, List<String>> listRooms() {
        Map<String, List<String>> roomMap = new HashMap<>();
        for (Map.Entry<String, GameRoom> entry : rooms.entrySet()) {
            roomMap.put(entry.getKey(), new ArrayList<>(entry.getValue().getRoomMembers()));
        }
        return roomMap;
    }

    public static GameRoom getRoom(String name) {
        return rooms.get(name);
    }
}
