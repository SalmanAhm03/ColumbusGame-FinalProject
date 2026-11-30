import React from 'react';
import './App.css';
import Cell from './Cell';
import { Direction, GameState, getGameState, move, newGame } from './game';

interface AppState {
  game: GameState | null;
  loading: boolean;
  requestInProgress: boolean;
  errorMessage: string;
}

class App extends React.Component<Record<string, never>, AppState> {
  state: AppState = { game: null, loading: true, requestInProgress: false, errorMessage: '' };
  // This synchronous flag closes the race before React applies setState().
  private requestActive = false;

  componentDidMount(): void {
    void this.loadGame();
    window.addEventListener('keydown', this.handleKeyDown);
  }

  componentWillUnmount(): void {
    window.removeEventListener('keydown', this.handleKeyDown);
  }

  private loadGame = async (): Promise<void> => {
    if (this.requestActive) return;
    this.requestActive = true;
    this.setState({ loading: true, requestInProgress: true, errorMessage: '' });
    try {
      const game = await getGameState();
      await new Promise<void>((resolve) => this.setState({ game, loading: false }, resolve));
    } catch (error) {
      await new Promise<void>((resolve) => this.setState({ loading: false, errorMessage: error instanceof Error ? error.message : 'Backend request failed.' }, resolve));
    } finally {
      await new Promise<void>((resolve) => this.setState({ requestInProgress: false }, resolve));
      this.requestActive = false;
    }
  };

  private handleKeyDown = (event: KeyboardEvent): void => {
    const directions: Record<string, Direction> = { ArrowUp: 'north', ArrowDown: 'south', ArrowLeft: 'west', ArrowRight: 'east' };
    const direction = directions[event.key];
    if (direction) {
      event.preventDefault();
      void this.handleMove(direction);
    }
  };

  /** Shares the synchronous request guard with keyboard and button controls. */
  private handleMove = async (direction: Direction): Promise<void> => {
    const { game, loading } = this.state;
    if (this.requestActive || loading || !game || game.gameOver) return;
    this.requestActive = true;
    this.setState({ requestInProgress: true, errorMessage: '' });
    try {
      const updatedGame = await move(direction);
      await new Promise<void>((resolve) => this.setState({ game: updatedGame }, resolve));
    } catch (error) {
      await new Promise<void>((resolve) => this.setState({ errorMessage: error instanceof Error ? error.message : 'Movement request failed.' }, resolve));
    } finally {
      await new Promise<void>((resolve) => this.setState({ requestInProgress: false }, resolve));
      this.requestActive = false;
    }
  };

  private handleNewGame = async (): Promise<void> => {
    if (this.requestActive) return;
    this.requestActive = true;
    this.setState({ requestInProgress: true, errorMessage: '' });
    try {
      const game = await newGame();
      await new Promise<void>((resolve) => this.setState({ game, loading: false }, resolve));
    } catch (error) {
      await new Promise<void>((resolve) => this.setState({ errorMessage: error instanceof Error ? error.message : 'New game request failed.' }, resolve));
    } finally {
      await new Promise<void>((resolve) => this.setState({ requestInProgress: false }, resolve));
      this.requestActive = false;
    }
  };

  private statusText(game: GameState): string {
    if (game.won) return 'Victory! Columbus found the treasure.';
    if (game.gameOver) return 'Defeat! Columbus was caught.';
    return 'Game in progress';
  }

  render(): React.ReactNode {
    const { game, loading, requestInProgress, errorMessage } = this.state;
    if (loading && !game) return <main className="page"><h1>ColumbusGame</h1><p>Loading game...</p></main>;
    const movementDisabled = requestInProgress || !game || game.gameOver;

    return (
      <main className="page">
        <h1>ColumbusGame</h1>
        {errorMessage && <section className="status error"><h2>Connection error</h2><p>{errorMessage}</p><button disabled={requestInProgress} onClick={() => void this.loadGame()}>Retry</button></section>}
        {game && <>
          <section className={`status ${game.gameOver ? 'terminal' : 'success'}`}><strong>{this.statusText(game)}</strong><span>Moves: {game.moveCount}</span></section>
          <div className="ocean-grid" aria-label="20 by 20 ocean grid">
            {game.map[0].map((_, y) => game.map.map((column, x) => (
              <Cell key={`${x}-${y}`} x={x} y={y} isIsland={column[y]} columbusPosition={game.columbusPosition} piratePositions={game.piratePositions} seaMonsterPositions={game.seaMonsterPositions} treasurePosition={game.treasurePosition} />
            )))}
          </div>
          <div className="controls" aria-label="Movement controls">
            <button disabled={movementDisabled} onClick={() => void this.handleMove('north')}>↑</button>
            <button disabled={movementDisabled} onClick={() => void this.handleMove('west')}>←</button>
            <button disabled={movementDisabled} onClick={() => void this.handleMove('south')}>↓</button>
            <button disabled={movementDisabled} onClick={() => void this.handleMove('east')}>→</button>
          </div>
        </>}
        <button className="new-game" disabled={requestInProgress} onClick={() => void this.handleNewGame()}>New Game</button>
        <section className="legend"><strong>Legend:</strong> <img src="/assets/ship.png" alt="Columbus ship" /> Columbus · <img src="/assets/pirateShip.png" alt="Pirate ship" /> Pirate · M Sea Monster · T Treasure · <img src="/assets/island.jpg" alt="Island" /> Island</section>
      </main>
    );
  }
}

export default App;
