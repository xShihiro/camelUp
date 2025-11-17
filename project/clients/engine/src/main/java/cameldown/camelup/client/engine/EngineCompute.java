package cameldown.camelup.client.engine;
import cameldown.camelup.interfacedefinition.game.v3.BettingCard;
import cameldown.camelup.interfacedefinition.game.v3.BoardSpace;
import cameldown.camelup.interfacedefinition.game.v3.RolledDice;
import java.util.*;
import java.util.HashMap;


/**
 * The {@link EngineCompute} class determines the move the engine should take based on the current {@link cameldown.camelup.interfacedefinition.game.v3.GameState}
 * by calculating the expected value of coin gain for each possible move.
 * This class interacts with the {@link EngineController} to access the {@link cameldown.camelup.interfacedefinition.game.v3.GameState}
 * and ist used by it to calculate the next best move.
 *
 * @code openFinalBets          The {@link Set} of {@link Integer} camel ids, whoch are still available for final bets.
 * @code gotCamels              A {@link Boolean} flag indicating whether camel positions have been initialized.
 * @code spectatorCardUsable    A {@link Boolean} flag indicating if the {@link cameldown.camelup.interfacedefinition.game.v3.PlayerCard}
 *                              move is currently usable.
 * @code rolledDicesRN          An {@link Integer} tracking the number of dice rolled in the current round.
 */

public class EngineCompute {

    private Set<Integer> openFinalBets = new HashSet<Integer>();
    private boolean gotCamels = false;
    private boolean spectatorCardUsable = true;
    private int rolledDicesRN = 0;


    /**
     * Computes the next move for the game based on the current {@link cameldown.camelup.interfacedefinition.game.v3.GameState}.
     * This method evaluates between the choices to take a {@link BettingCard}, to make {@link cameldown.camelup.interfacedefinition.game.v3.FinalBet}
     * for the winner or loser of the game, to place a {@link cameldown.camelup.interfacedefinition.game.v3.PlayerCard} or to roll the dice if no other profitable action
     * is available.
     * For every possible move is an expected value of coin gain approximately calculated. The action with the highest value is choosen.
     *
     * @param ctrl The {@link EngineController} instance that provides access to the {@link cameldown.camelup.interfacedefinition.game.v3.GameState}
     *             and {@link cameldown.camelup.interfacedefinition.game.v3.GameConfig}.
     */

    public void computeNextMove(EngineController ctrl) {
        HashMap<Integer, BettingCard> bets = ctrl.getBettingCards();

        int maxDiceFace = ctrl.getGameConfig().getDiceFaces();
        int fields = ctrl.getGameConfig().getNumberOfSpaces();
        int amountCamels = ctrl.getGameConfig().getCamels().size() - 2;

        if (!gotCamels) {
            openFinalBets = positionOfCamelsOnBoard(ctrl, fields, amountCamels, true).keySet();
            gotCamels = true;
        }

        Iterator<RolledDice> diceIterator = ctrl.getRolledDice().iterator();
        Set<Integer> dices = new HashSet<Integer>();
        while (diceIterator.hasNext()) {
            dices.add(diceIterator.next().getCamelId());
        }

        if (rolledDicesRN > dices.size()) {
            spectatorCardUsable = true;
        }

        rolledDicesRN = dices.size();

        ArrayList<Object> listCamelToBet = calculateCamelToBet(ctrl, bets, dices, maxDiceFace, fields, amountCamels);
        ArrayList<Object> listCamelToFinalBetWinner = calculateCamelToFinalBet(ctrl, bets, dices, maxDiceFace, fields, amountCamels, true);
        ArrayList<Object> listCamelToFinalBetLooser = calculateCamelToFinalBet(ctrl, bets, dices, maxDiceFace, fields, amountCamels, false);

        Double spectatorCardEV = 0.0;
        ArrayList<Object> listSetSpectatorCard = new ArrayList<>();
        if (spectatorCardUsable) {
            listSetSpectatorCard = calculateFieldForSpectatorCard(ctrl, fields, maxDiceFace, amountCamels);
            spectatorCardEV = (Double) listSetSpectatorCard.get(1);
        }

        Double betEV = (Double) listCamelToBet.get(1);
        Double finalBetWinnerEV = (Double) listCamelToFinalBetWinner.get(1);
        Double finalBetLooserEV = (Double) listCamelToFinalBetLooser.get(1);

        Double bestAction = Math.max(betEV, Math.max(finalBetWinnerEV, Math.max(finalBetLooserEV, spectatorCardEV)));

        if (bestAction <= 1.0) {
            ctrl.rollDice();
        } else if (Objects.equals(bestAction, finalBetWinnerEV)) {
            int camelID = (Integer) listCamelToFinalBetWinner.getFirst();
            openFinalBets.remove(camelID);
            ctrl.placeFinalBet(camelID, true);
        } else if (Objects.equals(bestAction, finalBetLooserEV)) {
            int camelID = (Integer) listCamelToFinalBetLooser.getFirst();
            openFinalBets.remove(camelID);
            ctrl.placeFinalBet(camelID, false);
        } else if (Objects.equals(bestAction, spectatorCardEV)) {
            int fieldPos = (Integer) listSetSpectatorCard.getFirst();
            ctrl.placeSpectatorCard(fieldPos, -1);
            spectatorCardUsable = false;
        } else if (Objects.equals(bestAction, betEV)) {
            ctrl.placeCamelBet((Integer) listCamelToBet.getFirst());
        }
    }


    /**
     * Calculates the {@link BoardSpace} position with the highest expected value for placing the {@link cameldown.camelup.interfacedefinition.game.v3.PlayerCard}
     * based on the current {@link cameldown.camelup.interfacedefinition.game.v3.GameState}. Therefore, the potential landing spots of all
     * {@link cameldown.camelup.interfacedefinition.game.v3.Camel} are analysed to find the best legal {@link BoardSpace} to place
     * the {@link cameldown.camelup.interfacedefinition.game.v3.PlayerCard}.
     *
     * @param ctrl         The {@link EngineController} instance that provides access to the {@link cameldown.camelup.interfacedefinition.game.v3.GameState}
     *                     and {@link cameldown.camelup.interfacedefinition.game.v3.GameConfig}.
     * @param fields       The {@link Integer} total number of {@link BoardSpace} in the game.
     * @param maxDiceFace   The {@link Integer} maximum value a dice can roll.
     * @param amountCamels The {@link Integer} number of forward camels participating in the race.
     *
     * @return An {@link ArrayList} containing the {@link Integer} id of the best board position and its {@link Double} expected value.
     */

    private ArrayList<Object> calculateFieldForSpectatorCard(EngineController ctrl, int fields, int maxDiceFace, int amountCamels) {
        HashMap<Integer, Double> camelPositions = positionOfCamelsOnBoard(ctrl, fields, amountCamels, false);

        HashMap<Integer, Double> potLandingSpots = forecastPotLandingSpots(camelPositions, fields, maxDiceFace);

        return findBestSpot(ctrl, potLandingSpots, fields, maxDiceFace);
    }


    /**
     * Calculates the best {@link cameldown.camelup.interfacedefinition.game.v3.Camel} to place a {@link cameldown.camelup.interfacedefinition.game.v3.FinalBet} on by calculating the expected values of all camels.
     *
     * @param ctrl         The {@link EngineController} instance that provides access to the {@link cameldown.camelup.interfacedefinition.game.v3.GameState}
     *                     and {@link cameldown.camelup.interfacedefinition.game.v3.GameConfig}.
     * @param bets         A {@link HashMap} of available {@link BettingCard}, indexed by {@link Integer} camel ID.
     * @param dices        A {@link Set} of {@link Integer} camel IDs which dices have already been rolled.
     * @param maxDiceFace   The {@link Integer} maximum value a dice can roll.
     * @param fields       The {@link Integer} total number of {@link BoardSpace} in the game.
     * @param amountCamels The {@link Integer} number of forward camels participating in the race.
     * @param bool         A {@link Boolean} flag indicating whether the function should consider betting on the winner or loser.
     *
     * @return An {@link ArrayList} containing the {@link Integer} camel ID for the final bet and its {@link Double} expected value.
     */

    private ArrayList<Object> calculateCamelToFinalBet(EngineController ctrl, HashMap<Integer, BettingCard> bets, Set<Integer> dices, int maxDiceFace, int fields, int amountCamels, boolean bool) {
        HashMap<Integer, Double> camelPositions = positionOfCamelsOnBoard(ctrl, fields, amountCamels, true);

        HashMap<Integer, Double> winningProb = probabilityOfCamelFinalBet(camelPositions, dices, fields - 1.0, maxDiceFace, bool);

        HashMap<Integer, Double> expectedGains = calculateEV(winningProb, bets, true);

        Double maxEVBet = Collections.max(expectedGains.values());

        int maxEVBetCamel = 0;
        for (int id : expectedGains.keySet()) {
            if (Objects.equals(expectedGains.get(id), maxEVBet)) {
                maxEVBetCamel = id;
            }
        }

        ArrayList<Object> returnArray = new ArrayList<>();

        returnArray.add(maxEVBetCamel);
        returnArray.add(maxEVBet);

        return returnArray;
    }


    /**
     * Calculates the {@link cameldown.camelup.interfacedefinition.game.v3.Camel} to place a {@link BettingCard} on by evaluating
     * the expected values for each bet.
     *
     * @param ctrl         The {@link EngineController} instance that provides access to the {@link cameldown.camelup.interfacedefinition.game.v3.GameState}
     *                     and {@link cameldown.camelup.interfacedefinition.game.v3.GameConfig}.
     * @param bets         A {@link HashMap} of available {@link BettingCard}, indexed by {@link Integer} camel ID.
     * @param dices        A {@link Set} of {@link Integer} camel IDs which dices have already been rolled.
     * @param maxDiceFace   The {@link Integer} maximum value a dice can roll.
     * @param fields       The {@link Integer} total number of {@link BoardSpace} in the game.
     * @param amountCamels The {@link Integer} number of forward camels participating in the race.
     *
     * @return An {@link ArrayList} containing the {@link Integer} camel ID for the final bet and its {@link Double} expected value.
     */

    private ArrayList<Object> calculateCamelToBet(EngineController ctrl, HashMap<Integer, BettingCard> bets, Set<Integer> dices, int maxDiceFace, int fields, int amountCamels) {
        ArrayList<Object> returnArray = new ArrayList<>();

        HashMap<Integer, Double> camelPositions = positionOfCamelsOnBoard(ctrl, fields, amountCamels, true);

        Double first = Collections.max(camelPositions.values());
        int firstCamel = 0;
        for (int id : camelPositions.keySet()) {
            if (Objects.equals(camelPositions.get(id), first)) {
                firstCamel = id;
            }
        }

        HashMap<Integer, Double> winningProb = probabilityOfCamelWinning(camelPositions, dices, first, maxDiceFace);

        HashMap<Integer, Double> expectedGains = calculateEV(winningProb, bets, false);

        Double maxEVBet = Collections.max(expectedGains.values());

        int rewardFirstCamel = bets.get(firstCamel).getAmount();

        int maxEVBetCamel = 0;
        for (int id : expectedGains.keySet()) {
            if (Objects.equals(expectedGains.get(id), maxEVBet)) {
                maxEVBetCamel = id;
            }
        }

        Double maxEVBetCamelProb = winningProb.get(maxEVBetCamel);
        Double firstCamelEV = rewardFirstCamel * (1 - maxEVBetCamelProb) - maxEVBetCamelProb;

        if (firstCamelEV > maxEVBet) {
            returnArray.add(firstCamel);
            returnArray.add(firstCamelEV);
        } else {
            returnArray.add(maxEVBetCamel);
            returnArray.add(maxEVBet);
        }

        return returnArray;
    }


    /**
     * Calculates the expected value of betting on each {@link cameldown.camelup.interfacedefinition.game.v3.Camel} based on their winning probabilities
     * and the potential rewards associated with the bet.
     *
     * @param winningProb  A {@link HashMap} containing the {@link Double} winning probability of each camel, indexed by their {@link Integer} ID.
     * @param bets         A {@link HashMap} of available {@link BettingCard}, indexed by {@link Integer} camel ID.
     * @param finalBet     A {@link Boolean} flag indicating whether the calculation is for a final bet (true for final bet, false for round bet).
     *
     * @return A {@link HashMap} where each key is a {@link Integer} camel ID and the value is the calculated {@link Double} expected value.
     *
     */

    private HashMap<Integer, Double> calculateEV(HashMap<Integer, Double> winningProb, HashMap<Integer, BettingCard> bets, boolean finalBet) {
        HashMap<Integer, Double> expectedGains = new HashMap<Integer, Double>();
        for (int camel : winningProb.keySet()) {
            Double prob = winningProb.get(camel);

            double reward;
            if (finalBet) {
                reward = 19.0 / 6.0;
            } else {
                reward = bets.get(camel).getAmount() + 1.0;
            }

            expectedGains.put(camel, reward * prob - (1 - prob));
        }

        return expectedGains;
    }


    /**
     * Calculates the probability of each {@link cameldown.camelup.interfacedefinition.game.v3.Camel} winning or losing the entire game
     * or winning the current round scenario.
     *
     * @param camelPositions A {@link HashMap} containing the current positions of camels, indexed by {@link cameldown.camelup.interfacedefinition.game.v3.Camel} ID.
     * @param dices        A {@link HashSet} of {@link Integer} camel IDs which dices have already been rolled.
     * @param goal           The {@link Double} board space desired to surparse.
     * @param maxDiceFace     The {@link Integer} maximum value a dice can roll.
     * @param winner         A {@link Boolean} flag indicating whether to calculate probabilities for winning (true) or losing (false).
     *
     * @return A {@link HashMap} where each key is a {@link Integer} camel ID and the value is the {@link Double} probability of that camel
     *         winning or losing based on the selected betting type.
     */

    private HashMap<Integer, Double> probabilityOfCamelFinalBet(HashMap<Integer, Double> camelPositions, Set<Integer> dices, double goal, int maxDiceFace, boolean winner) {
        HashMap<Integer, Double> winningProb = new HashMap<>();
        HashMap<Integer, Double> distanceToTravel = calculateCamelsDistanceToGoal(camelPositions, dices, maxDiceFace, goal, false);

        Double allDistancesWinner = sumDistances(distanceToTravel, true);
        Double allDistancesLooser = sumDistances(distanceToTravel, false);

        for (int camel : camelPositions.keySet()) {
            if (!openFinalBets.contains(camel)) {
                winningProb.put(camel, 0.0);
            } else if (winner) {
                winningProb.put(camel, 1 / (allDistancesWinner * distanceToTravel.get(camel)));
            } else {
                winningProb.put(camel, distanceToTravel.get(camel) / allDistancesLooser);
            }
        }

        return winningProb;
    }


    /**
     * Searches for the optimal {@link BoardSpace} to legally place the {@link cameldown.camelup.interfacedefinition.game.v3.PlayerCard}
     * based on potential landing probabilities.
     *
     * @param ctrl              The {@link EngineController} instance that provides access to the {@link cameldown.camelup.interfacedefinition.game.v3.GameState}
     *                          and {@link cameldown.camelup.interfacedefinition.game.v3.GameConfig}.
     * @param potLandingSpots   A {@link HashMap} containing the {@link Double} landing probability for all camels,indexed by the {@link Integer} id of each board space.
     *                          with their associated probability values.
     * @param fields            The {@link Integer} total number of {@link BoardSpace} in the game.
     * @param maxDiceFace        The {@link Integer} maximum value a dice can roll.
     *
     * @return An {@link ArrayList} containing the {@link Integer} id of the best board space to place the spectator card and
     * its {@link Double} probability.
     */

    private ArrayList<Object> findBestSpot(EngineController ctrl, HashMap<Integer, Double> potLandingSpots, int fields, int maxDiceFace) {
        double bestProb = 0.0;

        for (int spots : potLandingSpots.keySet()) {
            if (bestProb < potLandingSpots.get(spots) & Objects.isNull(ctrl.getBoardSpaces().get(spots).getPlayerCard()) & Objects.isNull(ctrl.getBoardSpaces().get(Math.max(spots - 1, 0)).getPlayerCard()) & Objects.isNull(ctrl.getBoardSpaces().get(Math.min(spots + 1, fields - 1)).getPlayerCard()) & Objects.isNull(ctrl.getBoardSpaces().get(spots).getCamelIds())) {
                bestProb = potLandingSpots.get(spots);
            }
        }

        int bestField = 0;

        if (bestProb > 0.0) {
            for (int spots : potLandingSpots.keySet()) {
                if (Objects.equals(bestProb, potLandingSpots.get(spots)) & bestField < spots) {
                    bestField = spots;
                }
            }
        }

        ArrayList<Object> returnArray = new ArrayList<>();

        returnArray.add(bestField);
        returnArray.add(bestProb / maxDiceFace);

        return returnArray;
    }


    /**
     * Calculates the sum of distances for each {@link cameldown.camelup.interfacedefinition.game.v3.Camel} to travel to reach the favored position
     * based on whether the winning or losing view is considered.
     *
     * @param distanceToTravel A {@link HashMap} containing the {@link Double} distance for each camel to reach the favored position,
     *                         indexed by {@link Integer} camel ID.
     * @param winning          A {@link Boolean} flag indicating the calculation type:
     *                         - `true` to sum the inverse of distances (used for winning probability calculation).
     *                         - `false` to sum the direct distances (used for losing probability calculation).
     *
     * @return The {@link Double} total sum of the distances according to the winning or loosing view.
     */

    private Double sumDistances(HashMap<Integer, Double> distanceToTravel, boolean winning) {
        double sum = 0.0;
        for (int camel : distanceToTravel.keySet()) {
            if (winning) {
                sum = sum + (1 / distanceToTravel.get(camel));
            } else {
                sum = sum + distanceToTravel.get(camel);
            }
        }

        return sum;
    }


    /**
     * Calculates the distance each {@link cameldown.camelup.interfacedefinition.game.v3.Camel} needs to travel to reach the favored position (goal),
     * considering whether it's a {@link BettingCard} or {@link cameldown.camelup.interfacedefinition.game.v3.FinalBet} scenario.
     *
     * @param camelPositions    A {@link HashMap} containing the current positions of camels, indexed by {@link cameldown.camelup.interfacedefinition.game.v3.Camel} ID.
     * @param dices             A {@link Set} of {@link Integer} camel IDs which dices have already been rolled.
     * @param maxDiceFace        The {@link Integer} maximum value a dice can roll.
     * @param goal              The {@link Double} board space desired to surparse.
     * @param roundBet          A {@link Boolean} flag indicating if the calculation is for a round bet (true)
     *                          or a final bet (false).
     *
     * @return A {@link HashMap} where each key is a {@link Integer} camel ID, and the value is the {@link Double} estimated distance the camel
     *         needs to travel to reach the goal.
     */

    private HashMap<Integer, Double> calculateCamelsDistanceToGoal(HashMap<Integer, Double> camelPositions, Set<Integer> dices, int maxDiceFace, double goal, boolean roundBet) {
        HashMap<Integer, Double> distanceToTravel = new HashMap<>();

        double diceEV = (maxDiceFace + 1.0) / 2.0;

        for (int camel : camelPositions.keySet()) {
            if (roundBet) {
                distanceToTravel.put(camel, goal - camelPositions.get(camel));
            } else {
                double diceIsRolled = 0.0;
                if (!dices.contains(camel)) {
                    diceIsRolled++;
                }
                distanceToTravel.put(camel, ((goal - camelPositions.get(camel)) / diceEV) - diceIsRolled);
            }
        }

        return distanceToTravel;
    }


    /**
     * Forecasts all potential {@link BoardSpace} spots for {@link cameldown.camelup.interfacedefinition.game.v3.Camel} based
     * on their current positions and possible dice rolls.
     *
     * @param camelPositions    A {@link HashMap} containing the current positions of camels, indexed by {@link cameldown.camelup.interfacedefinition.game.v3.Camel} ID.
     * @param fields            The {@link Integer} total number of {@link BoardSpace} in the game.
     * @param maxDiceFace        The {@link Integer} maximum value a dice can roll.
     *
     * @return A {@link HashMap} where each key represents the {@link Integer} id of a board space (potential landing spot), and the value
     *         represents the aggregated {@link Double} probability weight of camels landing on that spot.
     */

    private HashMap<Integer, Double> forecastPotLandingSpots(HashMap<Integer, Double> camelPositions, int fields, int maxDiceFace) {
        HashMap<Integer, Double> potLandingSpots = new HashMap<>();

        for (int pos : camelPositions.keySet()) {
            for (int dice = 1; dice < maxDiceFace + 1; dice++) {
                if (pos + dice < (double) fields) {
                    double oldValue = 0.0;
                    if (Objects.nonNull(potLandingSpots.get(pos + dice))) {
                        oldValue = potLandingSpots.get(pos + dice);
                    }

                    double stackLanding = 1 + (camelPositions.get(pos) - 1.0) / 4.0;
                    potLandingSpots.put(pos + dice, stackLanding + oldValue);
                }
            }
        }

        return potLandingSpots;
    }


    /**
     * Calculates the probability of each {@link cameldown.camelup.interfacedefinition.game.v3.Camel} winning the current round
     * based on their {@link BoardSpace} positions, remaining distances, and dice availability.
     *
     * @param camelPositions    A {@link HashMap} containing the current positions of camels, indexed by {@link cameldown.camelup.interfacedefinition.game.v3.Camel} ID.
     * @param dices             A {@link Set} of {@link Integer} camel IDs which dices have already been rolled.
     * @param first             The {@link Double} id of the {@link BoardSpace} of the leading camel.
     * @param maxDiceFace        The {@link Integer} maximum value a dice can roll.
     *
     * @return A {@link HashMap} where each key represents a {@link Integer} camel ID, and the value is the {@link Double} calculated probability
     *         of that camel winning the current round.
     */

    private HashMap<Integer, Double> probabilityOfCamelWinning(HashMap<Integer, Double> camelPositions, Set<Integer> dices, Double first, int maxDiceFace) {
        HashMap<Integer, Double> winningProb = new HashMap<Integer, Double>();
        HashMap<Integer, Double> distanceToTravel = calculateCamelsDistanceToGoal(camelPositions, dices, maxDiceFace, first + 1, true);

        Double distancesWinner = sumDistances(distanceToTravel, true);

        for (int camel : camelPositions.keySet()) {
            if (!dices.contains(camel)) {
                if (!(maxDiceFace - (first - camelPositions.get(camel)) <= 0.0)) {
                    winningProb.put(camel, Math.max(0.0, 1 / (distancesWinner * distanceToTravel.get(camel))));
                }
            } else {
                winningProb.put(camel, 0.0);
            }
        }

        return winningProb;
    }


    /**
     * Determines the {@link BoardSpace} positions of each {@link cameldown.camelup.interfacedefinition.game.v3.Camel} in the game
     * and records their placement with optimised stacking information.
     *
     * @param ctrl         The {@link EngineController} instance that provides access to the {@link cameldown.camelup.interfacedefinition.game.v3.GameState}
     *                     and {@link cameldown.camelup.interfacedefinition.game.v3.GameConfig}.
     * @param fields       The {@link Integer} total number of {@link BoardSpace} in the game.
     * @param amountCamels The {@link Integer} number of forward camels participating in the race.
     * @param bool         A {@link Boolean} flag indicating how camel positions should be recorded:
     *                     - `true`: Track individual camel positions with stacking.
     *                     - `false`: Count the number of camels on each space.
     *
     * @return A {@link HashMap} where:
     *         - If `bool` is true, the key is the {@link Integer} camel ID, and the value represents its
     *           {@link Double} position on the board (considering stacking as a decimal offset).
     *         - If `bool` is false, the key is the {@link Integer} board space id, and the value is the
     *           {@link Double} number of camels occupying that space.
     */

    private HashMap<Integer, Double> positionOfCamelsOnBoard(EngineController ctrl, int fields, int amountCamels, boolean bool) {
        HashMap<Integer, Double> camelPositions = new HashMap<Integer, Double>();
        HashMap<Integer, BoardSpace> spaces = ctrl.getBoardSpaces();

        int i = 0;
        int remainingCamels = amountCamels;
        while (i < fields & remainingCamels > 0) {
            Set<Integer> boardCamels = spaces.get(i).getCamelIds();
            int hight = 1;
            if (bool) {
                for (int j : boardCamels) {
                    if (j >= 0) {
                        camelPositions.put(j, i + (hight - 1) * 0.1);
                        remainingCamels--;
                        hight++;
                    }
                }
            } else {
                double camels = boardCamels.size();
                if (camels > 0.0) {
                    camelPositions.put(i, camels);
                }
            }
            i++;
        }

        return camelPositions;
    }
}