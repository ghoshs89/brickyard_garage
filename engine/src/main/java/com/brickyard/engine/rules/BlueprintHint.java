package com.brickyard.engine.rules;

import com.brickyard.engine.model.Board;
import com.brickyard.engine.model.GoalSpec;
import com.brickyard.engine.model.Kinds;
import com.brickyard.engine.model.Level;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Bounded iterative-deepening solver for Blueprint Puzzles (runs on-device in milliseconds).
 * Supports both direct move hints and 3-tier progressive clues (Nudge -> Key Piece -> Exact Move)
 * so young strategists can get just enough help without spoiling the whole puzzle.
 */
public final class BlueprintHint {
    public static final int TIER_NUDGE = 1;
    public static final int TIER_KEY_PIECE = 2;
    public static final int TIER_EXACT_MOVE = 3;

    public static final class Clue {
        public final int tier;
        public final Action action;       // null for NUDGE or dead-end
        public final int focusCell;       // cell to softly highlight (tier >= 2) or -1
        public final boolean deadEnd;
        public final String message;

        Clue(int tier, Action action, int focusCell, boolean deadEnd, String message) {
            this.tier = tier;
            this.action = action;
            this.focusCell = focusCell;
            this.deadEnd = deadEnd;
            this.message = message;
        }
    }

    private static final int MAX_NODES = 65000;
    private int nodes;
    private final Map<Long, Integer> failedAt = new HashMap<>();

    private BlueprintHint() {}

    public static Action solveNext(Board board) {
        Level L = board.level;
        if (board.movesUsed == 0 && L.witness != null && !L.witness.isEmpty()) {
            Action first = Action.decode(L.witness.get(0));
            Board verify = board.copy();
            if (TurnEngine.play(verify, first, false).status != TurnResult.Status.INVALID) return first;
        }
        int budget = Math.min(board.movesLeft, 6);
        if (budget <= 0) return null;
        BlueprintHint solver = new BlueprintHint();
        for (int depth = 1; depth <= budget; depth++) {
            Action found = solver.searchRoot(board, depth);
            if (found != null) return found;
            if (solver.nodes >= MAX_NODES) break;
        }
        return null;
    }

    /** Returns a progressive hint for tier 1 (Nudge), 2 (Key Piece), or 3 (Exact Move). */
    public static Clue clue(Board board, int tier) {
        Action sol = solveNext(board);
        if (sol == null) {
            return new Clue(tier, null, -1, true, "No winning line left from here — tap Undo!");
        }
        int r = sol.a / board.cols, c = sol.a % board.cols;
        if (tier <= TIER_NUDGE) {
            String hint;
            if (sol.type == Action.TAP) {
                hint = "Nudge: look at a power-up near row " + (r + 1) + " — firing it right now helps!";
            } else if (Moves.isPower(board, sol.a) || Moves.isPower(board, sol.b)) {
                hint = "Nudge: try moving a power-up in row " + (r + 1) + " or column " + (c + 1) + "!";
            } else {
                String goalName = remainingGoalName(board);
                hint = "Nudge: look around row " + (r + 1) + ", col " + (c + 1)
                        + (goalName.isEmpty() ? "" : " (helps clear " + goalName + ")") + ".";
            }
            return new Clue(TIER_NUDGE, null, -1, false, hint);
        }
        if (tier == TIER_KEY_PIECE) {
            return new Clue(TIER_KEY_PIECE, null, sol.a, false, "Clue: start with the glowing piece!");
        }
        String msg = sol.type == Action.TAP ? "Move: tap the glowing power-up!" : "Move: swap the two glowing pieces!";
        return new Clue(TIER_EXACT_MOVE, sol, sol.a, false, msg);
    }

    private static String remainingGoalName(Board b) {
        for (int g = 0; g < b.level.goals.size(); g++) {
            if (b.remaining(g) > 0) return b.level.goals.get(g).label();
        }
        return "";
    }

    private Action searchRoot(Board root, int depth) {
        List<Action> legal = Moves.legal(root);
        for (Action a : legal) {
            if (nodes++ >= MAX_NODES) return null;
            Board c = root.copy();
            TurnResult r = TurnEngine.play(c, a, false);
            if (r.status == TurnResult.Status.WON) return a;
            if (r.status == TurnResult.Status.PLAYING && depth > 1 && dfs(c, depth - 1)) return a;
        }
        return null;
    }

    private boolean dfs(Board b, int depth) {
        if (depth <= 0 || nodes >= MAX_NODES) return false;
        long h = b.stateHash();
        Integer f = failedAt.get(h);
        if (f != null && f >= depth) return false;
        for (Action a : Moves.legal(b)) {
            if (nodes++ >= MAX_NODES) return false;
            Board c = b.copy();
            TurnResult r = TurnEngine.play(c, a, false);
            if (r.status == TurnResult.Status.WON) return true;
            if (r.status == TurnResult.Status.PLAYING && depth > 1 && dfs(c, depth - 1)) return true;
        }
        failedAt.put(h, depth);
        return false;
    }
}
