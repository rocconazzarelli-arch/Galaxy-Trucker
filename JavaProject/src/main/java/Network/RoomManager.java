package Network;

//
import Controller.*;
import Model.*;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
/**
 * Manages all active game rooms on the server.
 * This class provides methods to create rooms, check if a room exists, retrieve rooms and controllers,
 * and track which players are in which rooms. Rooms are stored in a concurrent map to allow safe access
 * across multiple threads.
 */

public class RoomManager implements Serializable {

    private static final Map<String, GameRoom> rooms = new ConcurrentHashMap<>();

    /**
     * Constructs an empty RoomManager.
     */
    public RoomManager(){};

    /**
     * Checks if a room with the given name already exists.
     *
     * @param roomName the name of the room
     * @return {@code true} if the room exists, {@code false} otherwise
     */

    public boolean roomExists(String roomName)
    {
        return rooms.containsKey(roomName);
    }

    /**
     * Retrieves the {@link GameRoom} object associated with the specified name.
     *
     * @param roomName the name of the room
     * @return the {@code GameRoom} instance, or {@code null} if not found
     */
    public GameRoom getGameRoom(String roomName) {
        return rooms.get(roomName);
    }

    /**
     * Adds a new game room with the specified name.
     * If a room with the same name already exists, no action is taken.
     *
     * @param roomName the name of the new room
     */
    public void addGameRoom(String roomName)
    {
        if (roomName != null && !rooms.containsKey(roomName)) {
            GameRoom newRoom = new GameRoom(roomName, new ArrayList<String>());
            rooms.put(roomName, newRoom);
        }
    }


    /**
     * Retrieves the {@link Controller} associated with the given player's room.
     *
     * @param nickname the player's nickname
     * @return the controller of the player's room, or {@code null} if not found
     */
    public Controller getControllerByPlayer(String nickname) {
        String roomName = this.getRoomNameByPlayer(nickname);
        if (roomName != null) {
            GameRoom room = rooms.get(roomName);
            if (room != null) {
                return room.getController();
            }
        }
        return null;
    }

    /**
     * Retrieves the name of the room that contains the specified player.
     *
     * @param nickname the player's nickname
     * @return the room name, or {@code null} if the player is not in any room
     */

    public String getRoomNameByPlayer(String nickname) {
        for (Map.Entry<String, GameRoom> entry : rooms.entrySet()) {
            if (entry.getValue().getRoomMembers().contains(nickname)) {
                return entry.getKey();
            }
        }
        return null;
    }

    /**
     * Returns the {@link GameRoom} with the specified name.
     *
     * @param roomName the name of the room
     * @return the {@code GameRoom} instance, or {@code null} if not found
     */
    public  GameRoom getRoom(String roomName) {
        return rooms.get(roomName);
    }


    /**
     * Returns a map of all room names to their list of player nicknames.
     *
     * @return a map with room names as keys and list of player names as values
     */
    public static Map<String, List<String>> listRooms() {
        Map<String, List<String>> roomMap = new HashMap<>();
        for (Map.Entry<String, GameRoom> entry : rooms.entrySet()) {
            roomMap.put(entry.getKey(), new ArrayList<>(entry.getValue().getRoomMembers()));
        }
        return roomMap;
    }


    /**
     * Returns a map of all active game rooms currently managed by the server.
     * The keys in the map are the names of the rooms, and the values are the corresponding {@link GameRoom} objects.
     * This map is shared across all threads and is used to keep track of the current state of each room.
     *
     * Note: The returned map is the actual internal map, so modifications to it may affect the internal state.
     *
     * @return a map containing all room names and their corresponding GameRoom instances
     */
    public static Map<String, GameRoom> getRooms() {
        return rooms;
    }
}
