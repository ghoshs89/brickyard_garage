package com.brickyard.app.art;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

import java.util.Set;

/**
 * The three garage bays, drawn in a 1000 x 560 box. Every repair changes something you can see,
 * and every fixture draws whichever of its three designs is chosen. The vehicle is drawn by the
 * caller in the lift area (centre, ground at y = 470).
 */
public final class GarageArt {
    private GarageArt() {}

    public interface Looks {
        /** Chosen design index for a fixture id, or -1 if the fixture is not unlocked yet. */
        int look(String fixtureId);
    }

    public static final float LIFT_X = 330, LIFT_Y = 300, LIFT_W = 340; // car box placement

    public static void drawBay(Canvas c, int bay, Set<String> repairs, Looks looks, float t) {
        String p = "b" + bay + "-r";
        boolean r1 = repairs.contains(p + "1"), r2 = repairs.contains(p + "2"), r3 = repairs.contains(p + "3"),
                r4 = repairs.contains(p + "4"), r5 = repairs.contains(p + "5");
        int wall = bay == 1 ? 0xFFC8664A : bay == 2 ? 0xFF6E8B74 : bay == 3 ? 0xFFDCE6EA : bay == 4 ? 0xFF7D858E : 0xFF23324D;
        int wallDark = Pal.darker(wall, 0.8f);
        // ---- wall
        Draw.rrectGrad(c, 0, 0, 1000, 470, 0, wall, wallDark, 0);
        if (bay == 1) { // brick courses
            for (int row = 0; row < 16; row++)
                for (int col = 0; col < 14; col++) {
                    float x = col * 76 + (row % 2) * 38 - 38, y = row * 30;
                    c.drawRect(x + 2, y + 2, x + 74, y + 28, Draw.line(Pal.darker(wall, 0.82f), 2));
                }
        } else if (bay == 2) { // corrugated panels
            for (int k = 0; k < 50; k++) c.drawLine(k * 20, 0, k * 20, 470, Draw.line(Pal.darker(wall, 0.88f), 4));
        } else if (bay == 4) { // heavy quarry steel girders + rivets
            for (int k = 0; k < 12; k++) c.drawLine(k * 90, 0, k * 90, 470, Draw.line(0x33000000, 8));
            for (int k = 0; k < 8; k++) c.drawLine(0, k * 65, 1000, k * 65, Draw.line(0x28000000, 6));
        } else if (bay == 5) { // sleek speed lab panels
            for (int k = 0; k < 16; k++) c.drawLine(k * 65, 0, k * 65, 470, Draw.line(0x3356E1FF, 2));
        } else { // clean lab tiles
            for (int k = 0; k < 20; k++) c.drawLine(k * 50, 0, k * 50, 470, Draw.line(0x22000000, 1.5f));
            for (int k = 0; k < 10; k++) c.drawLine(0, k * 50, 1000, k * 50, Draw.line(0x22000000, 1.5f));
        }
        // ---- big bay door (r5 opens it to daylight / night sky with neon)
        float dl = 650, dr = 960, dt = 60, db = 470;
        if (r5) {
            boolean night = (bay == 3 || bay == 5);
            Draw.rrectGrad(c, dl, dt, dr, db, 0, night ? Pal.NIGHT : bay == 4 ? 0xFFBDE0F5 : Pal.SKY, night ? 0xFF3B4A8A : 0xFFE9F6FB, 5);
            if (night) for (int k = 0; k < 14; k++) Draw.circle(c, dl + 20 + (k * 97) % 290, dt + 20 + (k * 53) % 160, 2, 0xFFFFFFFF, 0);
            else { Draw.circle(c, dl + 240, dt + 70, 28, 0xFFFFE066, 0); Draw.rrect(c, dl, db - 60, dr, db, 0, bay == 4 ? 0xFFE3EEF5 : 0xFF7FB069, 0); }
            for (int k = 0; k < 3; k++) Draw.rrect(c, dl, dt + k * 14, dr, dt + 10 + k * 14, 0, Pal.STEEL, 3);
        } else {
            Draw.rrect(c, dl, dt, dr, db, 0, Pal.STEEL_DARK, 5);
            for (int k = 0; k < 12; k++) c.drawLine(dl, dt + 34 * k, dr, dt + 34 * k, Draw.line(Pal.darker(Pal.STEEL_DARK, 0.8f), 4));
            c.drawLine(dl + 40, dt + 40, dl + 120, db - 30, Draw.line(0x55000000, 3)); // scratches
        }
        // ---- sign above (BRICKYARD neon after r5)
        Draw.rrect(c, 300, 14, 640, 74, 10, r5 ? 0xFF1B1B2F : 0xFF5A5148, 5);
        int neonCol = bay == 4 ? 0xFFFFD23F : bay == 5 ? 0xFF56E1FF : 0xFFFF4FC3;
        Paint sp = text(34, r5 ? (((int) (t * 2)) % 7 == 0 ? Pal.lighter(neonCol, 0.35f) : neonCol) : 0xFF8A8072);
        if (r5) { sp.setShadowLayer(14, 0, 0, neonCol); }
        c.drawText(bay == 1 ? "BRICKYARD" : bay == 2 ? "RESCUE RIGS" : bay == 3 ? "PROTO LAB" : bay == 4 ? "CRANE BAY" : "SPEED LAB", 470, 56, sp);
        sp.clearShadowLayer();

        // ---- floor
        int floor = Pal.FLOOR;
        int fl = looks.look("b1-floor");
        if (bay == 1 && fl == 1) floor = 0xFFE9E4D8;
        Draw.rrect(c, 0, 470, 1000, 560, 0, floor, 0);
        if (bay == 1 && fl == 1) for (int k = 0; k < 25; k++) for (int j = 0; j < 3; j++) if ((k + j) % 2 == 0) c.drawRect(k * 40, 470 + j * 30, k * 40 + 40, 500 + j * 30, Draw.fill(0xFF2B2B2B));
        if (bay == 1 && fl == 2) for (int k = 0; k < 40; k++) for (int j = 0; j < 3; j++) Draw.stud(c, 12 + k * 25, 482 + j * 28, 7, 0xFF8FA0AE);
        c.drawLine(0, 470, 1000, 470, Draw.line(Pal.INK, 5));
        if (!r1 || (bay == 1 && fl == 0)) {
            // oil stains
            c.drawOval(new RectF(120, 500, 230, 530), Draw.fill(0x33000000));
            c.drawOval(new RectF(760, 510, 860, 540), Draw.fill(0x33000000));
        }

        // ---- bay-specific repairs
        if (bay == 1) bay1(c, r1, r2, r3, r4, looks, t);
        else if (bay == 2) bay2(c, r1, r2, r3, r4, looks, t);
        else if (bay == 3) bay3(c, r1, r2, r3, r4, looks, t);
        else if (bay == 4) bay4(c, r1, r2, r3, r4, looks, t);
        else bay5(c, r1, r2, r3, r4, looks, t);

        // ---- before the first repair: dust, cobwebs, junk
        if (!r1) {
            c.drawRect(0, 0, 1000, 560, Draw.fill(0x40706050));
            web(c, 0, 0, 1);
            web(c, 1000, 0, -1);
            for (int k = 0; k < 6; k++) Draw.brick(c, 40 + k * 26, 440 - (k % 3) * 22, 80 + k * 26, 470 - (k % 3) * 22, 0xFF8A7F70, 2, 3);
            Draw.rrect(c, 820, 400, 900, 470, 4, 0xFF9C8A6E, 4);
            Draw.rrect(c, 860, 360, 940, 430, 4, 0xFF8C7A5E, 4);
        }
    }

    private static void bay1(Canvas c, boolean r1, boolean r2, boolean r3, boolean r4, Looks looks, float t) {
        // Hydraulic lift (r2): posts either side of the car
        int post = r2 ? 0xFFE0B13A : 0xFF7D7462;
        Draw.rrect(c, 300, 230, 330, 470, 4, post, 4);
        Draw.rrect(c, 670, 230, 700, 470, 4, post, 4);
        if (!r2) { c.drawLine(300, 300, 330, 330, Draw.line(Pal.RUST, 6)); Draw.circle(c, 690, 350, 10, Pal.RUST, 0); }
        // workbench (fixture, after r2)
        int bench = looks.look("b1-bench");
        if (bench >= 0) {
            int top = bench == 0 ? Pal.WOOD : bench == 1 ? 0xFFC0392B : 0xFF2F6FD6;
            if (bench == 2) Draw.brick(c, 40, 360, 260, 390, top, 7, 4); else Draw.rrect(c, 40, 360, 260, 386, 4, top, 4);
            Draw.rrect(c, 52, 386, 72, 470, 2, Pal.darker(top, 0.7f), 4);
            Draw.rrect(c, 228, 386, 248, 470, 2, Pal.darker(top, 0.7f), 4);
            Draw.rrect(c, 90, 330, 150, 360, 4, 0xFF555555, 3); // vice
            Draw.circle(c, 200, 345, 14, Pal.PIECE[1], 3);
        }
        // paint booth (r3): curtain + spray light
        if (r3) {
            Draw.rrect(c, 720, 120, 760, 470, 4, 0xFFF4F1E8, 4);
            Draw.circle(c, 740, 140, 12, 0xFFFFE066, 3);
        } else {
            Path torn = new Path();
            torn.moveTo(720, 120); torn.lineTo(760, 120); torn.lineTo(750, 300); torn.lineTo(730, 260); torn.close();
            Draw.path(c, torn, 0xFFBDB4A0, 4);
        }
        // tool wall (fixture after r4)
        int wallLook = looks.look("b1-wall");
        if (wallLook >= 0) toolWall(c, 40, 110, 260, 320, wallLook);
        else if (!r4) for (int k = 0; k < 4; k++) c.drawLine(60 + k * 50, 140, 70 + k * 50, 300, Draw.line(0x33000000, 3));
    }

    private static void bay2(Canvas c, boolean r1, boolean r2, boolean r3, boolean r4, Looks looks, float t) {
        // skylights (r4)
        for (int k = 0; k < 3; k++) {
            float x = 100 + k * 180;
            Draw.rrect(c, x, 90, x + 120, 150, 4, r4 ? 0xFFBFE7F5 : 0xFF46504A, 4);
            if (!r4) c.drawLine(x + 10, 100, x + 100, 145, Draw.line(0xFF222222, 3));
        }
        // crane (fixture after r2) on a roof rail
        Draw.rrect(c, 0, 170, 1000, 186, 0, Pal.STEEL_DARK, 4);
        int crane = looks.look("b2-crane");
        float hookY = 250 + (float) Math.sin(t) * 6;
        if (crane >= 0) {
            int col = crane == 0 ? 0xFF8C8C8C : crane == 1 ? 0xFFF5C518 : 0xFFE03B2E;
            if (crane == 2) Draw.brick(c, 420, 186, 580, 214, col, 6, 4); else Draw.rrect(c, 430, 186, 570, 212, 4, col, 4);
            c.drawLine(500, 212, 500, hookY, Draw.line(Pal.INK, 4));
            c.drawArc(new RectF(488, hookY - 4, 512, hookY + 20), 0, 200, false, Draw.line(Pal.INK, 5));
        } else {
            c.drawLine(500, 186, 520, 260, Draw.line(0xFF555555, 4));
        }
        // rescue stripes on the wall (r3)
        if (r3) for (int k = 0; k < 12; k++) {
            Path s = new Path();
            float x = k * 60;
            s.moveTo(x, 420); s.lineTo(x + 30, 420); s.lineTo(x + 60, 450); s.lineTo(x + 30, 450); s.close();
            Draw.path(c, s, k % 2 == 0 ? 0xFFFF7A1A : 0xFF222222, 0);
        }
        // lift (fixture after r1)
        int lift = looks.look("b2-lift");
        if (lift == 0) { Draw.rrect(c, 300, 230, 330, 470, 4, 0xFF5D7F9E, 4); Draw.rrect(c, 670, 230, 700, 470, 4, 0xFF5D7F9E, 4); }
        else if (lift == 1) { Draw.rrect(c, 320, 440, 680, 458, 4, 0xFF3A6EA5, 4); c.drawLine(340, 458, 660, 470, Draw.line(Pal.INK, 5)); c.drawLine(340, 470, 660, 458, Draw.line(Pal.INK, 5)); }
        else if (lift == 2) { Path ramp = new Path(); ramp.moveTo(260, 470); ramp.lineTo(330, 430); ramp.lineTo(670, 430); ramp.lineTo(740, 470); ramp.close(); Draw.path(c, ramp, 0xFFFF7A1A, 4); }
        // parts shelves (fixture after r4)
        int shelves = looks.look("b2-shelves");
        if (shelves >= 0) {
            for (int k = 0; k < 3; k++) {
                float y = 260 + k * 70;
                Draw.rrect(c, 30, y, 250, y + 10, 2, shelves == 1 ? Pal.STEEL : Pal.WOOD, 3);
                for (int j = 0; j < 4; j++) {
                    if (shelves == 2) Draw.brick(c, 40 + j * 52, y - 34, 84 + j * 52, y, Pal.PIECE[(j + k) % 6], 2, 3);
                    else Draw.rrect(c, 40 + j * 52, y - 34, 84 + j * 52, y, 3, shelves == 0 ? Pal.WOOD_DARK : 0xFF6F7C88, 3);
                }
            }
        }
        // mud before r1
        if (!r1) c.drawOval(new RectF(200, 480, 800, 550), Draw.fill(0xCC5B4026));
    }

    private static void bay3(Canvas c, boolean r1, boolean r2, boolean r3, boolean r4, Looks looks, float t) {
        // wind tunnel ring on the left with the fan (fixture after r1)
        Draw.circle(c, 150, 260, 130, 0xFF9AA6B2, 5);
        Draw.circle(c, 150, 260, 110, 0xFF2B3440, 4);
        int fan = looks.look("b3-fan");
        float spin = r4 ? t * 8 : 0;
        if (fan >= 0) {
            int blades = fan == 0 ? 2 : fan == 1 ? 3 : 6;
            for (int k = 0; k < blades; k++) {
                c.save();
                c.rotate((float) Math.toDegrees(spin) + k * 360f / blades, 150, 260);
                Path b = new Path();
                b.moveTo(150, 260); b.cubicTo(170, 220, 190, 180, 160, 160); b.cubicTo(140, 180, 140, 220, 150, 260); b.close();
                Draw.path(c, b, fan == 2 ? 0xFF7FDBFF : 0xFFDCE6EA, 3);
                c.restore();
            }
            if (fan == 2) c.drawCircle(150, 260, 100, Draw.line(0xFF7FDBFF, 5));
            Draw.circle(c, 150, 260, 16, Pal.STEEL_DARK, 3);
        }
        if (r4) for (int k = 0; k < 4; k++) { // smoke streams
            float y = 180 + k * 50, ph = (t * 0.5f + k * 0.25f) % 1f;
            c.drawLine(280, y, 280 + ph * 340, y + (float) Math.sin(ph * 6 + k) * 10, Draw.line(0x55FFFFFF, 8));
        }
        // dyno rollers (fixture after r2) under the car
        int dyno = looks.look("b3-dyno");
        if (dyno >= 0) {
            int col = dyno == 0 ? Pal.STEEL : dyno == 1 ? 0xFFE03B2E : 0xFF7FDBFF;
            for (float x : new float[]{410, 620}) {
                Draw.rrect(c, x - 50, 466, x + 50, 486, 8, col, 4);
                if (dyno == 1) for (int k = 0; k < 4; k++) c.drawLine(x - 40 + k * 25, 468, x - 30 + k * 25, 484, Draw.line(0xFFFFFFFF, 4));
            }
        }
        // clean room glass (r3)
        if (r3) Draw.rrect(c, 700, 120, 980, 300, 6, 0x5596D8F0, 4);
        // showcase plinth (fixture after r3)
        int stand = looks.look("b3-stand");
        if (stand >= 0) {
            if (stand == 0) Draw.brick(c, 760, 400, 940, 470, 0xFF8FA0AE, 6, 4);
            else if (stand == 1) { Draw.rrect(c, 760, 440, 940, 470, 30, 0xFF555555, 4); Draw.rrect(c, 780, 425, 920, 445, 20, 0xFF888888, 4); }
            else {
                Draw.rrect(c, 760, 440, 940, 470, 4, 0xFF333333, 4);
                Path beam = new Path(); beam.moveTo(850, 120); beam.lineTo(790, 440); beam.lineTo(910, 440); beam.close();
                c.drawPath(beam, Draw.fill(0x33FFF4A8));
                Draw.circle(c, 850, 120, 14, 0xFFFFF4A8, 3);
            }
            Draw.star(c, 850, 380, 22, Pal.GOLD, 3);
        }
        if (!r2) for (int k = 0; k < 5; k++) c.drawLine(380 + k * 60, 470, 400 + k * 60, 440, Draw.line(0xFF3A3A3A, 3)); // loose wires
    }

    private static void bay4(Canvas c, boolean r1, boolean r2, boolean r3, boolean r4, Looks looks, float t) {
        // overhead quarry crane gantry
        int gantry = looks.look("b4-gantry");
        Draw.rrect(c, 0, 128, 1000, 152, 0, gantry >= 1 ? 0xFFF2BE22 : Pal.STEEL_DARK, 4);
        if (gantry >= 1) for (int k = 0; k < 16; k++) c.drawLine(k * 64, 130, k * 64 + 32, 150, Draw.line(0xFF222222, 6));
        float tx = 480 + (float) Math.sin(t * 0.7f) * 35;
        Draw.rrect(c, tx - 38, 152, tx + 38, 178, 4, gantry == 2 ? 0xFFE03B2E : 0xFF444B52, 3);
        c.drawLine(tx, 178, tx, 240, Draw.line(Pal.INK, 4));
        if (gantry == 2) c.drawLine(tx + 18, 178, tx + 18, 224, Draw.line(Pal.INK, 4));
        // safety chevrons along bottom wall (r3)
        if (r3) for (int k = 0; k < 18; k++) {
            float sx = k * 56;
            Draw.rrect(c, sx, 434, sx + 28, 466, 0, 0xFFF2BE22, 0);
            Draw.rrect(c, sx + 28, 434, sx + 56, 466, 0, 0xFF222222, 0);
        }
        // parts hopper (fixture after r2)
        int silo = looks.look("b4-silo");
        if (silo >= 0) {
            Path hp = new Path();
            hp.moveTo(60, 260); hp.lineTo(240, 260); hp.lineTo(210, 410); hp.lineTo(90, 410); hp.close();
            Draw.path(c, hp, silo == 0 ? Pal.WOOD : silo == 1 ? Pal.STEEL : 0xFFE08D2B, 4);
            Draw.rrect(c, 120, 410, 180, 470, 2, Pal.STEEL_DARK, 3);
            if (silo == 2) Draw.brick(c, 80, 210, 220, 260, 0xFF2F6FD6, 4, 3);
        }
        // quarry door frame accent (fixture after r4)
        int door = looks.look("b4-door");
        if (door >= 1) Draw.rrect(c, 646, 56, 964, 72, 2, door == 2 ? 0xFFE03B2E : 0xFFF2BE22, 3);
        if (!r1) {
            // frost patches before thaw
            c.drawOval(new RectF(160, 472, 420, 520), Draw.fill(0xAA9CE3FF));
            c.drawOval(new RectF(580, 476, 820, 522), Draw.fill(0xAA9CE3FF));
        }
    }

    private static void bay5(Canvas c, boolean r1, boolean r2, boolean r3, boolean r4, Looks looks, float t) {
        // telemetry wall screens (fixture after r1)
        int desk = looks.look("b5-desk");
        if (desk >= 0) {
            int scr = desk == 2 ? 0xFF14D8E8 : desk == 1 ? 0xFF2F8FE0 : 0xFF3FA34D;
            Draw.rrect(c, 40, 150, 270, 320, 10, 0xFF121826, 4);
            Draw.rrect(c, 54, 164, 256, 266, 6, Pal.alpha(scr, 90), 2);
            for (int k = 0; k < 5; k++) {
                float bh = 18 + 26 * Math.abs((float) Math.sin(t * 2 + k));
                Draw.rrect(c, 70 + k * 34, 256 - bh, 92 + k * 34, 256, 2, scr, 0);
            }
            if (desk >= 1) Draw.rrect(c, 56, 280, 254, 304, 4, 0xFF28344B, 2);
        }
        // blast deflector (fixture after r2)
        int ramp = looks.look("b5-ramp");
        if (ramp >= 0) {
            Path bd = new Path();
            bd.moveTo(290, 470); bd.lineTo(350, 390); bd.lineTo(380, 470); bd.close();
            Draw.path(c, bd, ramp == 2 ? 0xFF1CC5DC : ramp == 1 ? Pal.STEEL : 0xFF6B6E75, 4);
        }
        // launch countdown tree (fixture after r4)
        int tree = looks.look("b5-tree");
        if (tree >= 0) {
            Draw.rrect(c, 600, 180, 628, 470, 6, 0xFF1E2430, 4);
            int phase = ((int) (t * 1.5f)) % 4;
            int[] cols = {0xFFE03B2E, 0xFFF2BE22, 0xFFF2BE22, 0xFF34E058};
            for (int k = 0; k < 4; k++) {
                int col = k == phase ? cols[k] : Pal.darker(cols[k], 0.35f);
                Draw.circle(c, 614, 210 + k * 34, 10, col, 2);
            }
            if (tree == 2) Draw.rrect(c, 560, 160, 668, 178, 8, 0xFF56E1FF, 3);
        }
        // subtle cyan speed lines
        if (r3) for (int k = 0; k < 4; k++) c.drawLine(0, 340 + k * 30, 1000, 340 + k * 30, Draw.line(0x2256E1FF, 3));
    }

    private static void toolWall(Canvas c, float l, float t, float r, float b, int look) {
        if (look == 0) {
            Draw.rrect(c, l, t, r, b, 4, 0xFFD9B98C, 4);
            for (float x = l + 14; x < r; x += 22) for (float y = t + 14; y < b; y += 22) Draw.circle(c, x, y, 2.5f, 0xFF7A5A36, 0);
        } else if (look == 1) {
            Draw.rrect(c, l + 30, t + 40, r - 30, b, 6, 0xFFC0392B, 4);
            for (int k = 0; k < 5; k++) Draw.rrect(c, l + 40, t + 52 + k * 36, r - 40, t + 80 + k * 36, 3, 0xFFA93226, 3);
        } else {
            Draw.rrect(c, l, t + 60, r, t + 78, 4, 0xFF333333, 4);
        }
        // tools hang on all three designs
        int[] cols = {Pal.PIECE[5], Pal.STEEL, Pal.PIECE[0], Pal.PIECE[2]};
        for (int k = 0; k < 4; k++) {
            float x = l + 30 + k * (r - l - 60) / 3f;
            c.drawLine(x, t + 70, x, t + 150, Draw.line(cols[k], 10));
            Draw.circle(c, x, t + 66, 12, cols[k], 3);
        }
    }

    private static void web(Canvas c, float x, float y, int dir) {
        for (int k = 0; k < 5; k++) c.drawLine(x, y, x + dir * (40 + k * 30), y + (140 - k * 30), Draw.line(0x88FFFFFF, 2));
        for (int r = 1; r < 4; r++) c.drawArc(new RectF(x - r * 50, y - r * 50, x + r * 50, y + r * 50), dir > 0 ? 0 : 90, 90, false, Draw.line(0x66FFFFFF, 2));
    }

    static Paint text(float size, int color) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setTextSize(size);
        p.setColor(color);
        p.setFakeBoldText(true);
        p.setTextAlign(Paint.Align.CENTER);
        p.setLetterSpacing(0.08f);
        return p;
    }
}
