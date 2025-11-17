# Camel Up Rules

## **Configurables for a Game**

- Number of players
- Size of the playing field
- Number of camels
- Number of ballots per camel
- Time per turn
- What to do with rule breakers
- Max time for a game
- Max turns

## **Game Setup**

### Players

- Number of players [2,6]
- Every player starts with 3 coins
- Every player has one FinalBet card per camel
- Players can have no less than 0 coins

### The Playing Field

- [3,32768] fields in a circle
- Field 1 is the starting field, field n is the end field
- The finish line exists **between** the start and end fields

### Camels

- min. 2 forwards camels (fc), exactly 2 backwards camels (bc)
- Every fc has a tent on the playing field to put down betting cards
- Every fc has more than 3 betting cards
- Every fc has one die
- The bc share one die
- Dice generate a random number between [1,n/3], n being the number of fields
- Dice can only be rolled once per stage

### Camel Stack:
- If a camel moves onto an occupied field, it is placed on top of the camel (or stack) already on that field
- A camel stack has a first and last camel, those being the topmost and bottommost camels
- If a camel is moved, all camels above it in the stack are moved as well
- There is a stack for the final cards for the first and last camel over the finish line
- **Special rule:** if 2 bc are in a camel stack, the top bc will be moved instead of the lower one

### Betting:
- A betting card has value m+1 (m being the number of the betting card)
- Betting cards are sorted in ascending order (m is drawn first, then m-1 ...)
- There is a stack for final cards (ordered FIFO)

### Spectator Cards (sc)
- Every player has one (1) sc (which can be used once per stage)
- An sc placed on a field moves the arriving camel +1 or -1 field in walking direction
- Only 1 sc can be on a field
- If a camel is already on a field, **no sc can be placed on it**
- If an sc is on a field, **no sc can be placed directly before or after that field**
- If a camel lands on an sc, the player gets 1 coin
- A camel stack is treated like a single camel
- **Special rule:** if a stack is already on a field, the arriving camel will be placed on top or below it

### Turns:
- A player has three possibilities when taking their turn:
    1. Roll dice
        - A random die is thrown and the corresponding camel is moved
        - The player receives 1 coin
    2. Place an sc
        - The player places an sc on a field
        - The player decides between a +1 or -1 sc
    3. Betting
        - The player can take a betting card from one camel
        - The player can place a final card

## Stage End
- A stage ends if no more dice are available
- After a stage, the betting cards are counted
- After a stage, all dice become available again
    ### *Scoring*:
  - The order of camels in the stage is counted
  - For every betting card of the first camel, players receive m coins
  - For every betting card on the second camel, players receive 1 coin
  - For every other betting card, players **lose** 1 coin

## Game End
- The game ends when a camel crosses the finish line, or is canceled by the admin
- Player order is determined by the number of coins they have
- The player with the most coins wins
- ***Tiebreaker 1***: number of betting cards taken
- ***Tiebreaker 2***: random

    ### *Scoring*:
  - The first final card of each stack receives 8 coins
  - The second final card receives 5 coins
  - The third final card receives 3 coins
  - All others receive 1 coin
