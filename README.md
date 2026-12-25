<img src="docs/cover.svg" alt="A spaceship is built tile by tile, then four coloured ships race around the flight board while cards make them gain and lose ground" width="100%">

# Galaxy Trucker

The board game Galaxy Trucker as a networked application in Java. Two to four players build spaceships from a shared
pile of tiles, then fly them through meteors, pirates and abandoned stations. The server runs several games at the
same time, and every player chooses a terminal or a graphical interface.

The animation is a real game, played by four bots on the actual rules of the project.

## Watch a game

`BotFlight` plays a whole game without a server or an interface. Tiles come from the real pile, ships are checked by
the model, and the cards are played by the controller. Every run is different:

```bash
cd JavaProject
mvn -q -DskipTests compile
java -cp target/classes Simulation.BotFlight
```

```text
Ships: Vega (yellow, 13 tiles), Rigel (green, 15 tiles), Altair (blue, 20 tiles), Deneb (red, 13 tiles)

CombatZone       Vega -4 days, -1 tile
MeteorSwarm                          Rigel -3 tiles      Altair -1 tile
Stardust         Vega -5 days        Rigel -8 days       Altair -9 days      Deneb -5 days
OpenSpace        Vega +2 days        Rigel +3 days       Altair +5 days      Deneb +2 days
...
Final credits: Deneb 8, Altair 6, Vega 1, Rigel 1
```

## Play

Start the server, then one client per player, each in its own terminal. The JARs are in `deliverables/final/jar`.

```bash
java -jar ServerMain.jar
```

```bash
java -jar ClientMain.jar
```

The server listens on port **2727** for sockets and **1098** for RMI. Both must be free and allowed by the firewall. If
RMI does not connect, turn off unused virtual network cards.

The JARs need Java 23 or later. Type `TUI` when the client asks: the graphical interface does not start from them,
because they lack the native part of JavaFX. At delivery the project was tested on macOS Sequoia 15.5 and Windows 11
(23H2 and 24H2, 64 bit).

## How a ship is checked

<img src="docs/film.svg" alt="A player says the ship is finished and the message reaches the server. There the ship is read as a graph: a pair of tiles whose connectors do not match loses the tile farther from the cabin, then a search starts from the cabin and every tile it cannot reach falls away. The checked ship goes back to all four players" width="100%">

When a player finishes building, the server runs `checkBoardConnections`. A pair of tiles that does not match loses the
one farther from the cabin, then a search starts from the cabin and removes every tile it cannot reach. The same check
runs again whenever a tile is lost in flight. With the Stardust card, each open connector moves the ship back.

## What is inside

- The complete rules, plus the **trial flight** for a first, simpler game.
- A terminal interface and a JavaFX interface on the same client.
- Socket and RMI, chosen by each player: both can be used in the same game.
- **Several games at once** on one server.

| Path | Contents |
|---|---|
| `JavaProject/src/main/java/Model` | Ships, tiles, cards and the flight board |
| `JavaProject/src/main/java/Controller` | The flow of a game |
| `JavaProject/src/main/java/Network`, `Message` | Server, clients and the messages they exchange |
| `JavaProject/src/main/java/View` | Terminal and JavaFX interfaces |
| `JavaProject/src/main/java/Simulation` | The four bots |
| `deliverables/final/UML` | Class and sequence diagrams, [first design](deliverables/final/UML/UML%20INIZIALI) and [final](deliverables/final/UML/UML%20FINALI) |

## Tests

```bash
cd JavaProject
mvn test
```

203 tests, in about a minute. At delivery, they covered 89% of the lines of the model and 44% of the whole project.
Built with Maven, JavaFX and JUnit.

## Team

Final project of the *Software Engineering* course at Politecnico di Milano, academic year 2024–2025, by
[David Gadiaga](https://github.com/DavidGadiaga), [Nicolas Grasselli](https://github.com/nicolasgrasselli),
[Anita Grossi](https://github.com/anitagrossi) and [Rocco Nazzarelli](https://github.com/RoccoNazzarelliPolimi).

Released under the [MIT licence](LICENSE.md). Galaxy Trucker is a board game by Vlaada Chvátil, published by Czech Games
Edition. This is a student project, not connected to them.
