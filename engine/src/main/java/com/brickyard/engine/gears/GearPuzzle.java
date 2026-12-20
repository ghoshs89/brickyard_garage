package com.brickyard.engine.gears;

import com.brickyard.engine.util.Json;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * A gear-train mini-game: fixed gears (one motor, one or more outputs), blocked pegs, belts between
 * fixed gears, optional compound upper-layer gears (layer 1), optional one-way ratchets, and a tray
 * of gears to place. Solved when every output turns the required way and speed with nothing jammed.
 */
public final class GearPuzzle {
    public static final class Fixed {
        public final GearTrainSimulator.Gear gear;
        public final String role;      // "motor", "output", "fixed", or "axle"
        public final int wantDir;      // outputs: CW/CCW, or 0 for either
        public final double wantSpeed; // outputs: required speed, or 0 for any
        public final String label;

        public Fixed(GearTrainSimulator.Gear g, String role, int wantDir, double wantSpeed, String label) {
            this.gear = g;
            this.role = role;
            this.wantDir = wantDir;
            this.wantSpeed = wantSpeed;
            this.label = label;
        }
    }

    public static final class HintClue {
        public final int tier;     // 1 concept, 2 gear size/layer, 3 exact peg
        public final int x, y, teeth, layer;
        public final String message;

        HintClue(int tier, int x, int y, int teeth, int layer, String message) {
            this.tier = tier;
            this.x = x;
            this.y = y;
            this.teeth = teeth;
            this.layer = layer;
            this.message = message;
        }
    }

    public String id;
    public int index;
    public int bay;
    public String title = "";
    public String prompt = "";
    public String boNote = "";
    public String lesson = "";
    public String hintConcept = "";
    public int w, h;
    public final List<Fixed> fixed = new ArrayList<>();
    public final List<GearTrainSimulator.Belt> belts = new ArrayList<>();
    public final List<int[]> blocked = new ArrayList<>(); // {x0, y0, x1, y1}
    public int[] tray = new int[3];                       // counts of 8T, 16T, 24T
    public int maxPlace = 3;
    public boolean allowStack;
    public int rewardCoins = 15;
    public int rewardTool = -1;
    public List<int[]> witness;                           // {x, y, teeth[, layer]}

    public int motorIndex() {
        int k = 0;
        for (Fixed f : fixed) {
            if (f.role.equals("axle")) continue;
            if (f.role.equals("motor")) return k;
            k++;
        }
        return -1;
    }

    public boolean isAxle(Fixed f) {
        return f.role.equals("axle");
    }

    /** Can a gear sit here (inside the board, off blocked areas, no same-layer overlap)? */
    public boolean canPlace(List<GearTrainSimulator.Gear> placed, GearTrainSimulator.Gear g) {
        int r = g.radius();
        if (g.x - r < 0 || g.y - r < 0 || g.x + r > w || g.y + r > h) return false;
        if (g.layer == 1 && !allowStack) return false;
        for (int[] b : blocked) {
            if (g.x + r > b[0] && g.x - r < b[2] && g.y + r > b[1] && g.y - r < b[3]) return false;
        }
        for (Fixed f : fixed) {
            if (isAxle(f)) continue;
            if (GearTrainSimulator.relation(f.gear, g) == -1) return false;
        }
        for (GearTrainSimulator.Gear p : placed) {
            if (GearTrainSimulator.relation(p, g) == -1) return false;
        }
        // Prevent placing a duplicate gear of exact same layer and position
        for (Fixed f : fixed) {
            if (!isAxle(f) && f.gear.layer == g.layer && f.gear.x == g.x && f.gear.y == g.y) return false;
        }
        for (GearTrainSimulator.Gear p : placed) {
            if (p.layer == g.layer && p.x == g.x && p.y == g.y) return false;
        }
        return true;
    }

    public List<GearTrainSimulator.Gear> all(List<GearTrainSimulator.Gear> placed) {
        List<GearTrainSimulator.Gear> g = new ArrayList<>();
        for (Fixed f : fixed) if (!isAxle(f)) g.add(f.gear);
        g.addAll(placed);
        return g;
    }

    public GearTrainSimulator.Result run(List<GearTrainSimulator.Gear> placed) {
        return GearTrainSimulator.simulate(all(placed), belts, motorIndex());
    }

    /** Index in all(placed) of the gear acting as output f, or -1 (preferring matching layer or top/bottom at axle). */
    public int outputIndex(List<GearTrainSimulator.Gear> placed, Fixed f) {
        int k = 0;
        for (Fixed x : fixed) {
            if (isAxle(x)) continue;
            if (x == f) return k;
            k++;
        }
        int best = -1;
        for (int j = 0; j < placed.size(); j++) {
            GearTrainSimulator.Gear g = placed.get(j);
            if (g.x == f.gear.x && g.y == f.gear.y) {
                if (g.layer == f.gear.layer) return k + j;
                best = k + j;
            }
        }
        return best;
    }

    public boolean solved(List<GearTrainSimulator.Gear> placed) {
        GearTrainSimulator.Result r = run(placed);
        if (r.jammed) return false;
        boolean any = false;
        for (Fixed f : fixed) {
            if (!f.role.equals("output") && !isAxle(f)) continue;
            any = true;
            int i = outputIndex(placed, f);
            if (i < 0 || r.direction[i] == GearTrainSimulator.STILL) return false;
            if (f.wantDir != 0 && r.direction[i] != f.wantDir) return false;
            if (f.wantSpeed > 0 && Math.abs(r.speed[i] - f.wantSpeed) > 1e-4) return false;
        }
        return any;
    }

    /** Progressive 3-tier hint using the verified witness solution. */
    public HintClue hint(List<GearTrainSimulator.Gear> placed, int tier) {
        if (tier <= 1) {
            String msg = hintConcept.isEmpty()
                    ? "Nudge: " + (allowStack ? "stack two gears on the same peg to multiply their speeds!" : "count how many gears sit between the motor and the output.")
                    : "Nudge: " + hintConcept;
            return new HintClue(1, -1, -1, 0, 0, msg);
        }
        int[] next = null;
        if (witness != null) {
            for (int[] wg : witness) {
                int wl = wg.length > 3 ? wg[3] : 0;
                boolean present = false;
                for (GearTrainSimulator.Gear pg : placed) {
                    if (pg.x == wg[0] && pg.y == wg[1] && pg.teeth == wg[2] && pg.layer == wl) {
                        present = true;
                        break;
                    }
                }
                if (!present) { next = new int[]{wg[0], wg[1], wg[2], wl}; break; }
            }
        }
        if (next == null) {
            return new HintClue(tier, -1, -1, 0, 0, "Check for an extra gear blocking or jamming the train — tap it to remove!");
        }
        if (tier == 2) {
            String layerTxt = next[3] == 1 ? " on the TOP stack layer" : "";
            return new HintClue(2, -1, -1, next[2], next[3], "Clue: try placing a " + next[2] + "-tooth gear" + layerTxt + "!");
        }
        String layerTxt = next[3] == 1 ? " (Top Stack)" : "";
        return new HintClue(3, next[0], next[1], next[2], next[3], "Place a " + next[2] + "T gear" + layerTxt + " on the glowing peg!");
    }

    // ------------------------------------------------------------------ parsing

    public static GearPuzzle parse(String json) {
        Map<String, Object> m = Json.parseObject(json);
        GearPuzzle p = new GearPuzzle();
        p.id = Json.getString(m, "id", null);
        if (p.id == null) throw new IllegalArgumentException("gear puzzle missing id");
        p.index = Json.getInt(m, "index", 0);
        p.bay = Json.getInt(m, "bay", 1);
        p.title = Json.getString(m, "title", "");
        p.prompt = Json.getString(m, "prompt", "");
        p.boNote = Json.getString(m, "boNote", "");
        p.lesson = Json.getString(m, "lesson", "");
        p.hintConcept = Json.getString(m, "hintConcept", "");
        p.w = Json.getInt(m, "w", 16);
        p.h = Json.getInt(m, "h", 10);
        p.maxPlace = Json.getInt(m, "maxPlace", 3);
        p.allowStack = Json.getBool(m, "allowStack", false);
        p.rewardCoins = Json.getInt(m, "rewardCoins", 15);
        String tool = Json.getString(m, "rewardTool", "");
        p.rewardTool = tool.equals("WRENCH") ? 0 : tool.equals("CLAW") ? 1 : tool.equals("BROOM") ? 2 : -1;
        for (Object o : Json.getList(m, "fixed")) {
            @SuppressWarnings("unchecked") Map<String, Object> f = (Map<String, Object>) o;
            String role = Json.getString(f, "role", "fixed");
            int layer = Json.getInt(f, "layer", 0);
            String rStr = Json.getString(f, "ratchet", "");
            int ratchet = rStr.equals("CW") ? GearTrainSimulator.CW : rStr.equals("CCW") ? GearTrainSimulator.CCW : 0;
            GearTrainSimulator.Gear g = new GearTrainSimulator.Gear(Json.getInt(f, "x", 0), Json.getInt(f, "y", 0),
                    role.equals("axle") ? 8 : Json.getInt(f, "teeth", 16), layer, ratchet);
            String dir = Json.getString(f, "wantDir", "");
            int wd = dir.equals("CW") ? GearTrainSimulator.CW : dir.equals("CCW") ? GearTrainSimulator.CCW : 0;
            p.fixed.add(new Fixed(g, role, wd, Json.getDouble(f, "wantSpeed", 0), Json.getString(f, "label", "")));
        }
        for (Object o : Json.getList(m, "belts")) {
            @SuppressWarnings("unchecked") Map<String, Object> b = (Map<String, Object>) o;
            p.belts.add(new GearTrainSimulator.Belt(Json.getInt(b, "a", 0), Json.getInt(b, "b", 0), Json.getBool(b, "crossed", false)));
        }
        for (Object o : Json.getList(m, "blocked")) {
            @SuppressWarnings("unchecked") List<Object> r = (List<Object>) o;
            p.blocked.add(new int[]{((Number) r.get(0)).intValue(), ((Number) r.get(1)).intValue(), ((Number) r.get(2)).intValue(), ((Number) r.get(3)).intValue()});
        }
        List<Object> tray = Json.getList(m, "tray");
        for (int k = 0; k < 3 && k < tray.size(); k++) p.tray[k] = ((Number) tray.get(k)).intValue();
        if (m.containsKey("witness")) {
            p.witness = new ArrayList<>();
            for (Object o : Json.getList(m, "witness")) {
                @SuppressWarnings("unchecked") List<Object> g = (List<Object>) o;
                if (g.size() >= 4) p.witness.add(new int[]{((Number) g.get(0)).intValue(), ((Number) g.get(1)).intValue(), ((Number) g.get(2)).intValue(), ((Number) g.get(3)).intValue()});
                else p.witness.add(new int[]{((Number) g.get(0)).intValue(), ((Number) g.get(1)).intValue(), ((Number) g.get(2)).intValue(), 0});
            }
        }
        if (p.motorIndex() < 0) throw new IllegalArgumentException(p.id + ": needs a motor");
        return p;
    }
}
