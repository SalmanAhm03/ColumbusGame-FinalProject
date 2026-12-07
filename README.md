# ColumbusGame - Final Project

CSCI 513 - Software Engineering

## Overview

ColumbusGame is a web-based adventure game developed using Java, NanoHTTPD, React, and TypeScript. The objective is to collect the treasure while avoiding pirates, sea monsters, and islands.

## Requirements

- Java 17
- Apache Maven
- Node.js
- npm

Make sure Java 17 is configured before running the backend.

## Running the Game

Open the project in VS Code and use two separate terminals.

### Terminal 1 - Backend

```bash
cd back-end
mvn compile exec:exec
```

The backend runs on port 8080.

### Terminal 2 - Frontend

```bash
cd front-end
npm ci
npm start
```

Open the following URL in your browser:

http://localhost:3000

Keep both terminals running while playing the game.

## Game Controls

- Use the arrow keys or movement buttons to move Columbus.
- Avoid islands, pirates, and sea monsters.
- Reach the treasure safely to win.
- Select New Game to restart.

## Design Patterns

- Observer
- Singleton
- Strategy
- Factory Method
- State

## Running Unit Tests

Open a separate terminal from the project root:

```bash
cd back-end
mvn test
```

The project contains 15 JUnit test cases:

- ShipTest: 6 tests
- GameTest: 9 tests

All 15 tests passed during final project testing.
