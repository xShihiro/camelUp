# Engine-Design Doc

## Structure

  - Communication with the server
  - Model Game-Flow with [gametree](https://en.wikipedia.org/wiki/Game_tree)
  - Choose what gamestates to focus on using [pruning](https://www.chessprogramming.org/Pruning)
  
## Flow
  1.  Get initial gamestate from the server
  2. Set the gamestate as root of the tree
  3. generate all possible branches
  4. choose what branches are most likely to happen using an [evaluate function](https://www.chessprogramming.org/Evaluation)
  5. [prune](https://www.chessprogramming.org/Pruning) the tree (only focus on likely and good branches)
  6. for the x "best" branches, goto 2. and repeat