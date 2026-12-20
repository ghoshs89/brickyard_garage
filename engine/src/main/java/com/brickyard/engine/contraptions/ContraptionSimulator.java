package com.brickyard.engine.contraptions;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Deterministic discrete-tick ball-routing simulator for Shop Contraptions.
 * Each ball drops under gravity, deflects off fixed ramps ('/' left, '\' right) and flip switches
 * ('L'/'R'), gets stopped by unpulled pins ('P') or closed gates ('a'/'b'), and triggers pressure
 * plates ('1'/'2') when a Heavy iron ball ('H') crosses them!
 */
public final class ContraptionSimulator {
    private ContraptionSimulator() {}

    public enum Status { WIN, LOST_HAZARD, STUCK }

    public static final class Ball {
        public int r, c;
        public final boolean heavy;
        public boolean done;    // landed in goal bucket
        public boolean trapped; // fell into hazard

        Ball(int r, int c, boolean heavy) {
            this.r = r;
            this.c = c;
            this.heavy = heavy;
        }

        Ball copy() {
            Ball b = new Ball(r, c, heavy);
            b.done = done;
            b.trapped = trapped;
            return b;
        }
    }

    public static final class Frame {
        public final List<Ball> balls;
        public final boolean gate1Open, gate2Open;

        Frame(List<Ball> balls, boolean gate1Open, boolean gate2Open) {
            this.balls = new ArrayList<>(balls.size());
            for (Ball b : balls) this.balls.add(b.copy());
            this.gate1Open = gate1Open;
            this.gate2Open = gate2Open;
        }
    }

    public static final class Result {
        public Status status = Status.STUCK;
        public int collected, total, trapped;
        public final List<Frame> frames = new ArrayList<>();
    }

    public static Result simulate(ContraptionPuzzle p, Set<Integer> pulledPins, Set<Integer> flippedSwitches) {
        Result res = new Result();
        List<Ball> balls = new ArrayList<>();
        for (int r = 0; r < p.rows; r++) {
            for (int c = 0; c < p.cols; c++) {
                char ch = p.grid[p.idx(r, c)];
                if (ch == 'S') balls.add(new Ball(r, c, false));
                else if (ch == 'H') balls.add(new Ball(r, c, true));
            }
        }
        res.total = balls.size();
        boolean gate1 = false, gate2 = false;
        res.frames.add(new Frame(balls, gate1, gate2));

        for (int tick = 0; tick < 60; tick++) {
            boolean moved = false;
            for (Ball b : balls) {
                if (b.done || b.trapped) continue;
                int here = p.idx(b.r, b.c);
                char ch = p.grid[here];

                // Heavy balls trigger pressure plates!
                if (b.heavy && ch == '1' && !gate1) { gate1 = true; moved = true; }
                if (b.heavy && ch == '2' && !gate2) { gate2 = true; moved = true; }

                // Check current ramp / switch redirection
                if (ch == '/' || (ch == 'L' && !flippedSwitches.contains(here)) || (ch == 'R' && flippedSwitches.contains(here))) {
                    // Pointing left: try down-left first, then straight left
                    if (canEnter(p, b.r + 1, b.c - 1, pulledPins, gate1, gate2)) {
                        b.r++; b.c--; moved = true;
                    } else if (canEnter(p, b.r, b.c - 1, pulledPins, gate1, gate2)) {
                        b.c--; moved = true;
                    } else if (canEnter(p, b.r + 1, b.c, pulledPins, gate1, gate2)) {
                        b.r++; moved = true;
                    }
                } else if (ch == '\\' || (ch == 'R' && !flippedSwitches.contains(here)) || (ch == 'L' && flippedSwitches.contains(here))) {
                    // Pointing right: try down-right first, then straight right
                    if (canEnter(p, b.r + 1, b.c + 1, pulledPins, gate1, gate2)) {
                        b.r++; b.c++; moved = true;
                    } else if (canEnter(p, b.r, b.c + 1, pulledPins, gate1, gate2)) {
                        b.c++; moved = true;
                    } else if (canEnter(p, b.r + 1, b.c, pulledPins, gate1, gate2)) {
                        b.r++; moved = true;
                    }
                } else {
                    // Standard gravity drop
                    if (canEnter(p, b.r + 1, b.c, pulledPins, gate1, gate2)) {
                        b.r++; moved = true;
                    }
                }

                // Check destination outcome
                char dest = p.grid[p.idx(b.r, b.c)];
                if (b.heavy && dest == '1' && !gate1) { gate1 = true; moved = true; }
                if (b.heavy && dest == '2' && !gate2) { gate2 = true; moved = true; }
                if (dest == 'B') { b.done = true; res.collected++; }
                else if (dest == 'X') { b.trapped = true; res.trapped++; }
            }
            res.frames.add(new Frame(balls, gate1, gate2));
            if (res.trapped > 0) { res.status = Status.LOST_HAZARD; return res; }
            if (res.collected == res.total && res.total > 0) { res.status = Status.WIN; return res; }
            if (!moved) break;
        }
        res.status = (res.collected == res.total && res.total > 0 && res.trapped == 0) ? Status.WIN : Status.STUCK;
        return res;
    }

    private static boolean canEnter(ContraptionPuzzle p, int r, int c, Set<Integer> pulledPins, boolean gate1, boolean gate2) {
        if (!p.inside(r, c)) return false;
        int i = p.idx(r, c);
        char ch = p.grid[i];
        if (ch == '#') return false;
        if (ch == 'P' && !pulledPins.contains(i)) return false;
        if (ch == 'a' && !gate1) return false;
        if (ch == 'b' && !gate2) return false;
        return true;
    }
}
