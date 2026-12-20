package com.brickyard.engine.gears;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

/**
 * Pure mechanical model of the gear-train mini-games.
 *
 * Coordinates are in half-units on a pegboard. A gear's radius in half-units is teeth / 8
 * (8T = 1, 16T = 2, 24T = 3), so two gears on the same layer mesh when
 * dx^2 + dy^2 == (rA + rB)^2.
 *
 * v2.0 adds:
 *   - Two layers (0 = bottom, 1 = top). Gears on the same (x, y) axle across layers are
 *     coaxially locked (identical angular velocity, no reversal), creating compound ratios
 *     such as 24T -> 8T stacked with 24T -> 8T = x9!
 *   - One-way ratchets (ratchetDir = CW or CCW): if driven opposite to the allowed direction,
 *     the train locks with jamReason = "ratchet".
 */
public final class GearTrainSimulator {
    private GearTrainSimulator() {}

    public static final int CW = 1, CCW = -1, STILL = 0;

    public static final class Gear {
        public final int x, y, teeth;
        public final int layer;       // 0 = bottom plane, 1 = top compound plane
        public final int ratchetDir;  // 0 = free, CW = only CW allowed, CCW = only CCW allowed

        public Gear(int x, int y, int teeth) {
            this(x, y, teeth, 0, 0);
        }

        public Gear(int x, int y, int teeth, int layer) {
            this(x, y, teeth, layer, 0);
        }

        public Gear(int x, int y, int teeth, int layer, int ratchetDir) {
            if (teeth != 8 && teeth != 16 && teeth != 24) throw new IllegalArgumentException("gears are 8T, 16T or 24T");
            this.x = x;
            this.y = y;
            this.teeth = teeth;
            this.layer = layer == 1 ? 1 : 0;
            this.ratchetDir = ratchetDir;
        }

        public int radius() { return teeth / 8; }
    }

    public static final class Belt {
        public final int a, b;
        public final boolean crossed;
        public Belt(int a, int b, boolean crossed) { this.a = a; this.b = b; this.crossed = crossed; }
    }

    public static final class Result {
        public int[] direction;    // per gear: CW, CCW or STILL
        public double[] speed;     // per gear: turns per motor turn (always >= 0)
        public boolean jammed;
        public String jamReason = ""; // "" or "conflict" or "ratchet" or "overlap"
        public final List<int[]> collisions = new ArrayList<>(); // pairs of overlapping gears
        public final List<int[]> meshes = new ArrayList<>();     // pairs that mesh (for drawing teeth contact)
        public final List<int[]> coaxial = new ArrayList<>();    // compound stacked pairs on the same axle
        public int jamGear = -1;
    }

    /** Relationship between two gears: 1 = mesh, 0 = apart (or different layer off-axle), 2 = coaxial stack, -1 = collide. */
    public static int relation(Gear a, Gear b) {
        if (a.layer != b.layer) {
            return (a.x == b.x && a.y == b.y) ? 2 : 0;
        }
        int dx = a.x - b.x, dy = a.y - b.y;
        int d2 = dx * dx + dy * dy;
        int s = a.radius() + b.radius();
        if (d2 == s * s) return 1;
        if (d2 < s * s) return -1;
        return 0;
    }

    /** Runs the train with gears.get(motor) driven clockwise at speed 1. */
    public static Result simulate(List<Gear> gears, List<Belt> belts, int motor) {
        int n = gears.size();
        Result res = new Result();
        res.direction = new int[n];
        res.speed = new double[n];
        List<List<int[]>> adj = new ArrayList<>(); // {other, kind(0=mesh,1=belt,2=coaxial), flip}
        for (int i = 0; i < n; i++) adj.add(new ArrayList<int[]>());
        for (int i = 0; i < n; i++)
            for (int j = i + 1; j < n; j++) {
                int rel = relation(gears.get(i), gears.get(j));
                if (rel == 1) {
                    res.meshes.add(new int[]{i, j});
                    adj.get(i).add(new int[]{j, 0, 1});
                    adj.get(j).add(new int[]{i, 0, 1});
                } else if (rel == 2) {
                    res.coaxial.add(new int[]{i, j});
                    adj.get(i).add(new int[]{j, 2, 0});
                    adj.get(j).add(new int[]{i, 2, 0});
                } else if (rel == -1) {
                    res.collisions.add(new int[]{i, j});
                }
            }
        if (belts != null) for (Belt bt : belts) {
            if (bt.a < 0 || bt.b < 0 || bt.a >= n || bt.b >= n) continue;
            adj.get(bt.a).add(new int[]{bt.b, 1, bt.crossed ? 1 : 0});
            adj.get(bt.b).add(new int[]{bt.a, 1, bt.crossed ? 1 : 0});
        }
        if (motor < 0 || motor >= n) return res;
        double[] w = new double[n];
        boolean[] seen = new boolean[n];
        ArrayDeque<Integer> q = new ArrayDeque<>();
        w[motor] = 1;
        seen[motor] = true;
        q.add(motor);
        while (!q.isEmpty()) {
            int i = q.poll();
            for (int[] e : adj.get(i)) {
                int j = e[0];
                double wj;
                if (e[1] == 2) wj = w[i]; // coaxial compound gear shares exact speed and direction
                else if (e[1] == 1) wj = e[2] == 1 ? -w[i] : w[i]; // belt
                else wj = -w[i] * gears.get(i).teeth / (double) gears.get(j).teeth; // mesh
                if (!seen[j]) {
                    seen[j] = true;
                    w[j] = wj;
                    q.add(j);
                } else if (Math.abs(w[j] - wj) > 1e-7) {
                    res.jammed = true;
                    res.jamGear = j;
                    res.jamReason = "conflict";
                }
            }
        }
        if (!res.jammed) {
            for (int i = 0; i < n; i++) {
                Gear g = gears.get(i);
                if (seen[i] && g.ratchetDir != 0 && Math.abs(w[i]) > 1e-9) {
                    int actual = w[i] > 0 ? CW : CCW;
                    if (actual != g.ratchetDir) {
                        res.jammed = true;
                        res.jamGear = i;
                        res.jamReason = "ratchet";
                        break;
                    }
                }
            }
        }
        if (!res.collisions.isEmpty()) {
            res.jammed = true;
            if (res.jamReason.isEmpty()) res.jamReason = "overlap";
        }
        for (int i = 0; i < n; i++) {
            if (res.jammed || !seen[i]) { res.direction[i] = STILL; res.speed[i] = 0; continue; }
            res.direction[i] = w[i] > 0 ? CW : CCW;
            res.speed[i] = Math.abs(w[i]);
        }
        return res;
    }
}
