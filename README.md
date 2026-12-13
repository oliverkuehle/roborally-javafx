# RoboRally – a networked JavaFX board game

A full digital version of the board game [**RoboRally**](https://en.wikipedia.org/wiki/RoboRally), built in a team of seven as the main project of the software engineering practical (SEP) at LMU Munich in winter term 2022/23 and graded 1.0 as best-project. Up to six players program their robots with cards and race across factory boards full of conveyor belts, lasers, gears and pits.

![Activation phase: robots run their programs, board lasers and robot lasers fire](docs/screenshots/gameplay.gif)

## Highlights

|                               |                                                                                                                                                             |
| ----------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Client–server multiplayer** | A server hosts lobbies; clients connect over TCP and talk a shared JSON protocol (Moshi). Disconnects are caught by alive checks.                           |
| **Complete rule set**         | Programming, activation and upgrade phases, priority antenna, damage cards, reboots, energy, permanent and temporary upgrades.                              |
| **19 boards**                 | All official courses from the starter course *Dizzy Highway* to *Robots.Must.Die.* boards, with a preview in the lobby.                                     |
| **Animations & sound**        | Robots move and turn, lasers fire, belts and gears animate, with a sound effect for every board element. Five background tracks and UI sounds round it off. |
| **Desk metaphor UI**          | The game is played on a desk: a smartphone for lobby, chat, history and upgrade shop, a USB hub whose sticks are your program cards, and a tally counter.   |
| **Three AI levels**           | *Easy* plays the first five cards, *Medium* follows the shortest path, *Hard* also plans around walls, pits, belts and gears.                               |
| **Tutorial & options**        | An in-game tutorial explains all cards and board elements; options cover zoom, checkpoint opacity, music and sound.                                         |
| **Server admin GUI**          | Change the minimum player count and animation speed live, move robots anywhere and inspect every player's cards – handy for testing.                        |
| **Easter egg**                | There's a game of tic-tac-toe hidden on the desk.                                                                                                           |

## Screenshots

![The whole desk: phone, board, USB hub with program sticks, and a few decorations](docs/screenshots/full-table.jpg)

| Main menu                                                                    | Robot selection                                                                                 | Board selection                                                                   |
| ---------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------- |
| <img src="docs/screenshots/main-menu.jpg" alt="Main menu" width="260">                   | <img src="docs/screenshots/selection.jpg" alt="Robot selection on the phone" width="260">                   | <img src="docs/screenshots/map-selection.jpg" alt="Board selection with preview" width="260"> |
| **Upgrade shop**                                                             | **Programming phase**                                                                           | **History**                                                                       |
| <img src="docs/screenshots/shop.jpg" alt="Upgrade shop on the phone" width="260">        | <img src="docs/screenshots/programming.jpg" alt="Programming phase with card case and USB hub" width="260"> | <img src="docs/screenshots/history.jpg" alt="Game history on the phone" width="260">          |
| **Options**                                                                  | **Server GUI**                                                                                  |                                                                                   |
| <img src="docs/screenshots/settings.jpg" alt="Options with music selection" width="260"> | <img src="docs/screenshots/server.jpg" alt="Server admin GUI" width="260">                                  |                                                                                   |

## Design process

Before writing any UI code, the client was designed in Figma: from first wireframes to the final idea of a desk where the program registers are a USB hub, the cards are USB sticks and the phone holds chat, history and upgrades. The assets (USB sticks, hub, tally counter, robots, buttons) were then drawn in Affinity Designer.

**Why a skeuomorphic desk?** RoboRally is a tabletop game, so the UI recreates the table instead of hiding it behind menus. Following Nielsen's *match between system and the real world*, every element has a physical counterpart players already know: the board lies in the middle and your own material in front of you, like at a real table, so players recognise instead of having to recall. A USB stick obviously plugs into a hub, so programming a register needs no explanation (Norman's affordances). And chat, notifications and all other tabs live on a smartphone, an interface everyone already knows.

![Figma drafts: wireframes, phone screens, USB sticks and hub variants](docs/design/process.jpg)

## The project

The SEP ran from November 2022 to February 2023 in milestones: UML data model, program core with chat and a rough GUI, networking and server logic on a tutorial map, then a first AI and the full set of maps. The course chair gave all twelve teams one shared network protocol, so any team's client had to work with any team's server – tested in a cross-team beta test at the end.

Within the team, I ([Oliver Kühle](https://oliverkuehle.de)) created most of the client by designing the UI and implementing desk, phone, USB hub, board rendering, animations, options, the client's message handling and the tic-tac-toe easter egg.

## Getting started

You need **JDK 25** (or newer) and **Maven**. Each part runs in its own window:

```bash
./run.sh server   # start the server and open a lobby
./run.sh client   # join as a human player (start one per player)
./run.sh ai       # add an AI player
```

The client connects to `127.0.0.1:6666` by default; host and port can be changed in its options. For a quick solo game, set the minimum players to 1 in the server GUI.

## Architecture

```
src/main/java/de/lmu/sep/sephphh
├── server     game logic (phases, board elements, players), lobby, sockets, admin GUI
├── client     JavaFX views (FXML + CSS), view models, AI players, server connection
└── shared     protocol messages, board definitions and map JSONs used by both sides
```

- **Server:** each client gets its own handler thread; messages are dispatched to phase-specific handlers that drive the game state.
- **Client:** MVVM with FXML views and controllers; the AI clients reuse the client and plug in a decision strategy instead of the UI input.
- **Protocol:** every message is a typed JSON wrapper (`messageType` + body), shared between server and client.
- **Logging:** Log4j writes separate server, client and combined logs to `SEPlogging/`.

## Team

Luise Donat, Oliver Kühle, Sara Ruckstuhl, Mario Sögtrop, Tobias Stöckel, Tatev, Katharina Urban.

RoboRally is a trademark of its respective owners. This is a non-commercial student project, made for learning purposes only.

## Future work

A 3D board: we prototyped one with JavaFX 3D (the board textured onto a wooden box, spinning under a perspective camera), but we didn't finish it before the deadline.

<img src="docs/design/3d-board.gif" alt="Prototype of a 3D board in JavaFX" width="460">
