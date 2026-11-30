export interface Position {
  x: number;
  y: number;
}

export interface GameState {
  map: boolean[][];
  columbusPosition: Position;
  piratePositions: Position[];
  seaMonsterPositions: Position[];
  treasurePosition: Position;
  moveCount: number;
  gameOver: boolean;
  won: boolean;
}

export type Direction = 'north' | 'south' | 'east' | 'west';

async function readResponse<T>(response: Response): Promise<T> {
  if (!response.ok) {
    throw new Error(`Backend returned HTTP ${response.status}`);
  }
  return response.json() as Promise<T>;
}

/** Gets the complete state from the shared Java game. */
export async function getGameState(): Promise<GameState> {
  return readResponse<GameState>(await fetch('/api/state'));
}

/** Sends one movement request; movement is performed only by the backend. */
export async function move(direction: Direction): Promise<GameState> {
  const response = await fetch('/api/move', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ direction })
  });
  return readResponse<GameState>(response);
}

/** Starts a new game through GameManager on the backend. */
export async function newGame(): Promise<GameState> {
  const response = await fetch('/api/newgame', { method: 'POST' });
  return readResponse<GameState>(response);
}
