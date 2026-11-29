# ColumbusGame Final Project Requirements

## Project description

ColumbusGame is a browser-based exploration game that extends the completed Assignment 2 implementation. A player moves Columbus through an ocean, avoids enemies and islands, and reaches a hidden treasure before an enemy catches him. A Java backend owns the game rules and state. A React and TypeScript frontend displays the game and sends player actions to the backend.

The documents from the professor define the required client-server direction, new gameplay, design-pattern work, and testing expectations. The details below separate those course requirements from implementation choices made for this initial design.

## Functional requirements

### Ocean and player

1. The game shall create a 20 by 20 ocean grid.
2. The game shall randomly place 30 islands on valid ocean cells.
3. The game shall place Columbus on a valid, non-island cell.
4. Columbus shall move north, south, east, or west.
5. Columbus shall not move outside the grid.
6. Columbus shall not move onto an island.
7. The interface shall support keyboard movement controls.
8. The interface shall provide on-screen movement controls.

### Enemies and treasure

9. The game shall create three pirate ships.
10. The three pirates shall use different movement strategies.
11. The game shall create two sea monsters.
12. Sea monsters shall patrol their designated areas.
13. The game shall place one treasure at random on a reachable, non-island cell.
14. Enemy movement shall occur after each successful Columbus movement.
15. The game shall detect contact between Columbus and a pirate or sea monster.
16. The game shall enter a lost state when Columbus is caught by an enemy.
17. The game shall enter a won state when Columbus safely reaches the treasure.
18. The game shall provide a new-game action that creates a fresh game.

### Client-server communication

19. The application shall provide a browser-based game interface.
20. The React frontend shall communicate with the Java backend through HTTP requests.
21. Game information and action responses shall use JSON.
22. The backend shall provide a simple endpoint for starting a new game.
23. The backend shall provide an endpoint for submitting a Columbus movement.
24. The backend shall return enough state for the frontend to render the current game.

## Non-functional requirements

### Usability

- The board, Columbus, islands, enemies, treasure status, current state, and useful instructions should be understandable without reading the source code.
- Keyboard and on-screen controls should provide the same movement behavior.
- Victory, loss, and invalid actions should be communicated clearly.

### Maintainability

- The backend game rules shall remain independent of React and browser rendering.
- Classes should have focused responsibilities and simple public interfaces.
- The existing Assignment 2 behavior should be reused where it remains appropriate instead of being rewritten without need.
- New movement behavior shall be replaceable without changing the main game controller.

### Reliability

- Invalid movement requests shall not corrupt the game state.
- Islands, boundaries, and occupied cells shall be checked consistently.
- Only successful Columbus movement shall advance enemy turns.
- A completed game shall not accept ordinary movement as if it were still playing.

### Testability

- Core game rules shall be usable without JavaFX or a browser.
- Random placement should allow deterministic tests through controlled randomness or test fixtures.
- JUnit tests shall cover at least two classes, as required by the course.
- State transitions, movement restrictions, reachability, and collision outcomes should be testable independently of HTTP.

### Responsiveness

- Normal movement requests should receive a response promptly on a local machine.
- The interface should update after each completed backend response.
- The initial implementation does not require real-time multiplayer, animation, or persistent storage.

## Constraints

### Professor/course constraints

The professor's materials require the project to:

- Build upon the completed Columbus game from Assignment 2.
- Use a client-server architecture.
- Implement the backend in Java using NanoHTTPD.
- Implement the frontend with React and JavaScript or TypeScript.
- Communicate between frontend and backend through HTTP.
- Add a larger grid, treasure and win behavior, sea monsters, improved pirate movement, and a web-based interface.
- Use five design patterns. Observer is already present from Assignment 2; the final project must also demonstrate the additional required patterns selected for the project.
- Include JUnit tests for two classes.
- Use Java 17 and Maven for the Java project.
- Provide project documentation, UML, source code, tests, and the required presentation materials.

### Chosen implementation details

The following decisions are proposed for this project and may be revised as implementation reveals better options:

- The backend package will be `columbusgame`.
- NanoHTTPD will listen on port 8080.
- The React development server will use port 3000 and proxy API requests to port 8080.
- The frontend will use TypeScript.
- The backend will be authoritative for the map, entities, turns, collisions, victory, and loss.
- JSON responses will contain a renderable snapshot of the current game.
- The initial grid will use integer `(x, y)` coordinates with `(0, 0)` at the top-left.
- The three pirates will be created through three concrete Factory Method factories and assigned Chase, Smart Chase, and Patrol strategies.
- The existing `java.util.Observable` and `java.util.Observer` implementation will be preserved for the Observer pattern, even though those APIs are deprecated.
- A single active game will be managed by a `GameManager` Singleton. Persistence and multiple simultaneous games are out of scope for the first version.
- Sea monster patrol areas will be configured by the backend and represented as valid coordinate collections or rectangular regions.
- Treasure placement will be rejected and retried until the selected cell is reachable from Columbus's starting cell.

## Out of scope for the initial implementation

- User accounts and saved games.
- Multiplayer support.
- Database storage.
- Real-time sockets or server push.
- Mobile-native applications.
- Optional extensions such as whirlpools, scrolling maps, animations, or configurable map editing.
