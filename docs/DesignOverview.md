# Initial Design Overview

This document describes the first proposed design. It is intentionally small and may change as the implementation and tests expose better choices.

## Planned classes

### `App`

The NanoHTTPD entry point. It starts the server on port 8080, accepts HTTP requests, passes actions to `GameManager`, and returns JSON game snapshots. It does not contain movement rules or UI code.

### `Game`

The main game model. It owns the current map, Columbus's ship, pirates, sea monsters, treasure, and current `GameState`. It coordinates a successful player move, advances enemies, checks collisions, and checks the treasure win condition.

### `GameManager`

The Singleton service that owns the one active game for the running application. It creates a new game, returns the current game view, and forwards movement requests to the game.

### `OceanMap`

Creates and exposes the 20 by 20 map rules: dimensions, islands, valid cells, boundaries, and reachability checks. It should not know about React, HTTP, or JavaFX.

### `Ship`

Represents Columbus. It preserves the Assignment 2 role of an observable movable ship. It validates movement against the map and notifies registered observers only after a successful move.

### `PirateShip`

Represents an enemy pirate and remains an Observer of `Ship`. It delegates movement decisions to a `MovementStrategy`. The three pirate instances can therefore share the same entity class while behaving differently.

### `SeaMonster`

Represents a patrolling enemy. It moves within its designated patrol area after a successful Columbus move and can cause a loss on collision.

### `Treasure`

Represents the single target location and whether it has been reached. The game places it on a reachable valid cell and checks it after Columbus moves.

## Design patterns

### Observer

Assignment 2 already uses `Ship extends Observable` and `PirateShip implements Observer`. The final design preserves that relationship. After Columbus completes a move, `Ship` notifies its pirate observers. This keeps the ship from directly knowing how each pirate moves.

The API is deprecated in modern Java, but preserving it is a deliberate course-continuity decision. A later change can isolate the deprecated API behind a small adapter if compiler warnings become a problem.

### Strategy

`MovementStrategy` defines the decision needed to select a legal next location for an enemy. The planned implementations are:

- `ChaseStrategy`: keeps the simple greedy horizontal-then-vertical behavior from Assignment 2.
- `SmartChaseStrategy`: uses breadth-first search to find a short legal route around islands.
- `PatrolStrategy`: follows a simple patrol sequence and pursues Columbus when he is nearby.

The pirate entity delegates to a strategy instead of containing three movement algorithms.

### Factory Method

`PirateFactory` is an abstract creator with a factory method for creating a `PirateShip`. Three concrete creators create pirates with the required strategies:

- `ChasePirateFactory`
- `SmartChasePirateFactory`
- `PatrolPirateFactory`

This is a genuine Factory Method design: each concrete factory overrides the creation method and configures the product. A single conditional factory is intentionally avoided.

### Singleton

`GameManager` has a private constructor and one shared instance returned by `getInstance()`. It owns the active game so the HTTP request handlers use the same game rather than accidentally creating a separate game per request.

The Singleton is limited to the application-level game manager. It does not make every game object global.

### State

`GameState` defines operations that depend on the game phase. `ReadyState`, `PlayingState`, `WonState`, and `LostState` are concrete states.

The states control behavior, not only labels. For example, `ReadyState` can start a game, `PlayingState` accepts movement and performs turn processing, and `WonState` and `LostState` reject ordinary movement while allowing a new game. `Game` delegates phase-dependent actions to its current state.

## Frontend and backend communication

The React application runs on port 3000. Its development proxy forwards API requests to the NanoHTTPD backend on port 8080. The frontend sends requests such as:

```text
GET /api/new-game
GET /api/move?direction=EAST
```

The backend returns JSON containing the current board, entity positions, game state, and any user-facing message. React stores that response in component state and renders the returned snapshot. The browser does not calculate enemy movement or decide whether a move wins or loses.

## Player movement flow

1. The player presses an arrow key or clicks an on-screen direction control.
2. React sends one HTTP request to the backend.
3. `App` parses the request and calls `GameManager`.
4. `GameManager` forwards the action to the active `Game`.
5. The current `GameState` decides whether movement is allowed.
6. `Ship` checks boundaries and islands. If the move is invalid, the game does not advance.
7. If the move succeeds, `Ship` notifies the pirate observers.
8. The game advances the pirates and sea monsters.
9. The game checks enemy collisions and then checks whether Columbus reached the treasure.
10. The backend returns a JSON snapshot, and React renders it.

Enemy movement occurs only after a successful player movement. This keeps the game turn-based and avoids changing the game when a player attempts an invalid move.

## Victory and defeat

After enemy movement, the game checks whether Columbus shares a cell with a pirate or sea monster. If so, it changes to `LostState`.

If Columbus reaches the treasure without being caught, the game changes to `WonState`. The order of these checks will be documented and covered by tests; the proposed order is to resolve enemy movement and collision first, then accept treasure only when Columbus remains safe.

## Reuse from Assignment 2

The following behaviors are intended for reuse:

- `OceanMap` remains responsible for a boolean-style island grid, but its dimensions and island count become configurable.
- `Ship` remains the observable Columbus entity and retains four-direction movement and legal-cell checks.
- `PirateShip` remains an Observer of Columbus and retains the basic entity responsibility.
- The original greedy pirate movement becomes `ChaseStrategy`.
- Assignment 2's collision and Game Over concepts become backend game rules rather than JavaFX alert handling.

`OceanExplorer` and its JavaFX rendering, keyboard handler, image views, and alert are not part of the backend. The React frontend replaces those presentation responsibilities.
