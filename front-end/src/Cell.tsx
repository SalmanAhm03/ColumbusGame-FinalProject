import React from 'react';
import { Position } from './game';

interface CellProps {
  x: number;
  y: number;
  isIsland: boolean;
  columbusPosition: Position;
  piratePositions: Position[];
  seaMonsterPositions: Position[];
  treasurePosition: Position;
}

function samePosition(first: Position, second: Position): boolean {
  return first.x === second.x && first.y === second.y;
}

function countAt(position: Position, positions: Position[]): number {
  return positions.filter((item) => samePosition(position, item)).length;
}

/** Renders one coordinate cell using the backend's map[x][y] convention. */
export default function Cell(props: CellProps): React.ReactElement {
  const { x, y, isIsland, columbusPosition, piratePositions, seaMonsterPositions, treasurePosition } = props;
  const position = { x, y };
  const pirates = countAt(position, piratePositions);
  const monsters = countAt(position, seaMonsterPositions);
  const hasColumbus = samePosition(position, columbusPosition);
  const hasTreasure = samePosition(position, treasurePosition);

  return (
    <div className={`cell ${isIsland ? 'island' : 'ocean'}`} title={`(${x}, ${y})`}>
      {isIsland && <img className="cell-image" src="/assets/island.jpg" alt="Island" />}
      {hasColumbus && <img className="cell-image entity-image" src="/assets/ship.png" alt="Columbus" />}
      {pirates > 0 && <img className="cell-image entity-image" src="/assets/pirateShip.png" alt={`${pirates} pirate${pirates > 1 ? 's' : ''}`} />}
      <span className="cell-labels">
        {hasColumbus && 'C'}{pirates > 0 && ` P${pirates > 1 ? `×${pirates}` : ''}`}
        {monsters > 0 && ` M${monsters > 1 ? `×${monsters}` : ''}`}{hasTreasure && ' T'}
      </span>
    </div>
  );
}
