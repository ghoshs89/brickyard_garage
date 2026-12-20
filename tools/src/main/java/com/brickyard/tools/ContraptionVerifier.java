package com.brickyard.tools;

import com.brickyard.engine.contraptions.ContraptionPuzzle;
import com.brickyard.engine.contraptions.ContraptionSimulator;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Exhaustive bitmask verifier for Shop Contraption puzzles: proves every puzzle is solvable,
 * not already solved before touching any pin/switch, and records a witness pin/switch config.
 */
public final class ContraptionVerifier {
    public static final class Result {
        public boolean solvable;
        public boolean solvedAtStart;
        public int winningConfigs;
        public int totalConfigs;
        public List<Integer> witnessPins = new ArrayList<>();
        public List<Integer> witnessSwitches = new ArrayList<>();
    }

    public static Result verify(ContraptionPuzzle p) {
        Result res = new Result();
        List<Integer> pins = p.pins();
        List<Integer> sws = p.switches();
        int np = pins.size(), ns = sws.size();
        int maxP = 1 << np, maxS = 1 << ns;
        res.totalConfigs = maxP * maxS;

        // Check untouched state
        ContraptionSimulator.Result start = ContraptionSimulator.simulate(p, new HashSet<Integer>(), new HashSet<Integer>());
        res.solvedAtStart = (start.status == ContraptionSimulator.Status.WIN);

        for (int pm = 0; pm < maxP; pm++) {
            Set<Integer> pulled = new HashSet<>();
            for (int i = 0; i < np; i++) if ((pm & (1 << i)) != 0) pulled.add(pins.get(i));
            for (int sm = 0; sm < maxS; sm++) {
                Set<Integer> flipped = new HashSet<>();
                for (int i = 0; i < ns; i++) if ((sm & (1 << i)) != 0) flipped.add(sws.get(i));
                ContraptionSimulator.Result sim = ContraptionSimulator.simulate(p, pulled, flipped);
                if (sim.status == ContraptionSimulator.Status.WIN) {
                    res.winningConfigs++;
                    if (!res.solvable) {
                        res.solvable = true;
                        res.witnessPins.addAll(pulled);
                        res.witnessSwitches.addAll(flipped);
                    }
                }
            }
        }
        return res;
    }

    public static boolean replay(ContraptionPuzzle p) {
        Set<Integer> pulled = new HashSet<>(p.witnessPins);
        Set<Integer> flipped = new HashSet<>(p.witnessSwitches);
        return ContraptionSimulator.simulate(p, pulled, flipped).status == ContraptionSimulator.Status.WIN;
    }
}
