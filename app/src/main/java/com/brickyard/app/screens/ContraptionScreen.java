package com.brickyard.app.screens;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;

import com.brickyard.app.art.CharacterArt;
import com.brickyard.app.art.Draw;
import com.brickyard.app.art.Pal;
import com.brickyard.app.game.Game;
import com.brickyard.app.game.Story;
import com.brickyard.app.ui.Button;
import com.brickyard.app.ui.Screen;
import com.brickyard.app.ui.Ui;
import com.brickyard.engine.contraptions.ContraptionPuzzle;
import com.brickyard.engine.contraptions.ContraptionSimulator;
import com.brickyard.engine.model.Kinds;
import com.brickyard.engine.profile.Progress;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Interactive Shop Contraptions puzzle screen: pull pins, flip chute switches, drop heavy & steel
 * balls, open pressure-plate gates, and watch the deterministic simulation run frame by frame!
 */
public final class ContraptionScreen extends Screen {
    private final ContraptionPuzzle p;
    private final Set<Integer> pulledPins = new HashSet<>();
    private final Set<Integer> flippedSwitches = new HashSet<>();
    private ContraptionSimulator.Result runResult;
    private int frameIdx;
    private float frameT;
    private boolean playing, solvedShown;
    private int hintTier;
    private String hintMsg = "";
    private int hintCell = -1;
    private float ox, oy, cell;
    private final Button back, dropBtn, resetBtn, hintBtn;

    public ContraptionScreen(final Game g, ContraptionPuzzle p) {
        super(g);
        this.p = p;
        back = new Button("Garage", 0xFFBDB6A8, new Runnable() { @Override public void run() { g.pop(); } });
        dropBtn = new Button("Drop Balls!", Pal.GREEN_OK, new Runnable() { @Override public void run() { launch(); } });
        resetBtn = new Button("Reset", 0xFFFF8A1F, new Runnable() { @Override public void run() { resetAll(); } });
        hintBtn = new Button("Nudge", 0xFFFFE066, new Runnable() { @Override public void run() { showHint(); } });
        hintBtn.textSize = 24;
        buttons.add(back);
        buttons.add(dropBtn);
        buttons.add(resetBtn);
        buttons.add(hintBtn);
    }

    private void resetAll() {
        pulledPins.clear();
        flippedSwitches.clear();
        runResult = null;
        playing = false;
        frameIdx = 0;
        frameT = 0;
        hintTier = 0;
        hintMsg = "";
        hintCell = -1;
    }

    private void launch() {
        if (playing) return;
        runResult = ContraptionSimulator.simulate(p, pulledPins, flippedSwitches);
        frameIdx = 0;
        frameT = 0;
        playing = true;
        g.audio.play("ball_roll", 0.8f, 1.0f);
    }

    private void showHint() {
        hintTier = Math.min(3, hintTier + 1);
        hintCell = -1;
        if (hintTier == 1) {
            hintMsg = p.hintConcept.isEmpty() ? "Trace each ball straight down before pulling pins!" : p.hintConcept;
        } else if (hintTier == 2) {
            for (int pin : p.witnessPins) if (!pulledPins.contains(pin)) { hintMsg = "Clue: pull the pin that blocks a safe chute!"; return; }
            for (int sw : p.witnessSwitches) if (!flippedSwitches.contains(sw)) { hintMsg = "Clue: flip a chute switch away from the oil pit!"; return; }
            hintMsg = "Looks right! Tap Drop Balls to test it!";
        } else {
            for (int pin : p.witnessPins) if (!pulledPins.contains(pin)) { hintCell = pin; hintMsg = "Pull the glowing pin!"; return; }
            for (int sw : p.witnessSwitches) if (!flippedSwitches.contains(sw)) { hintCell = sw; hintMsg = "Flip the glowing switch!"; return; }
            hintMsg = "All set — tap Drop Balls!";
        }
        g.audio.play("star", 0.4f, 1.4f);
    }

    @Override
    public void enter() {
        g.audio.music("focus");
    }

    @Override
    public void layout(float vw, float vh) {
        super.layout(vw, vh);
        float availW = vw - 440, availH = vh - 210;
        cell = Math.min(availW / p.cols, availH / p.rows);
        ox = 40 + (availW - cell * p.cols) / 2;
        oy = 148 + (availH - cell * p.rows) / 2;
        back.at(24, 20, 170, 74);
        hintBtn.at(vw - 360, vh - 336, 310, 78);
        resetBtn.at(vw - 360, vh - 238, 310, 82);
        dropBtn.at(vw - 360, vh - 134, 310, 102);
    }

    @Override
    public void update(float dt) {
        super.update(dt);
        hintBtn.label = hintTier == 0 ? "Nudge" : hintTier == 1 ? "Clue" : "Step";
        dropBtn.enabled = !playing;
        if (playing && runResult != null) {
            frameT += dt * g.speed;
            if (frameT >= 0.22f) {
                frameT = 0;
                if (frameIdx < runResult.frames.size() - 1) {
                    frameIdx++;
                } else {
                    playing = false;
                    if (runResult.status == ContraptionSimulator.Status.WIN && !solvedShown) {
                        solvedShown = true;
                        Progress.Reward r = g.progress.solveContraption(p.id);
                        g.save();
                        g.audio.play("win");
                        List<Story.Line> lines = new ArrayList<>();
                        lines.add(new Story.Line(CharacterArt.JUNO, 3, "Bullseye! " + p.lesson));
                        if (r.firstTime) {
                            String msg = "Reward: " + r.coins + " coins";
                            if (r.tool >= 0) msg += " + " + Kinds.TOOL_NAMES[r.tool];
                            lines.add(new Story.Line(CharacterArt.BO, 3, msg + ". Clean engineering!"));
                        }
                        g.say(lines, null);
                    } else if (runResult.status == ContraptionSimulator.Status.LOST_HAZARD) {
                        g.audio.play("oil");
                        hintMsg = "Splash! A ball hit the oil pit — tweak a pin or switch and retry!";
                    } else if (runResult.status == ContraptionSimulator.Status.STUCK) {
                        g.audio.play("bounce");
                        hintMsg = "A ball got blocked! Check pins and pressure-plate gates.";
                    }
                }
            }
        }
    }

    @Override
    public boolean onDown(float x, float y) {
        if (super.onDown(x, y)) return true;
        if (playing) return true;
        int c = (int) Math.floor((x - ox) / cell), r = (int) Math.floor((y - oy) / cell);
        if (!p.inside(r, c)) return false;
        int i = p.idx(r, c);
        char ch = p.grid[i];
        if (ch == 'P') {
            if (pulledPins.contains(i)) pulledPins.remove(i); else pulledPins.add(i);
            runResult = null;
            g.audio.play("pin");
            return true;
        } else if (ch == 'L' || ch == 'R') {
            if (flippedSwitches.contains(i)) flippedSwitches.remove(i); else flippedSwitches.add(i);
            runResult = null;
            g.audio.play("switch_click");
            return true;
        }
        return false;
    }

    @Override
    public void draw(Canvas c) {
        Draw.rrectGrad(c, 0, 0, vw, vh, 0, 0xFF2F3F4F, 0xFF1D2833, 0);
        Ui.label(c, p.title, 220, 66, 40, 0xFFFFFFFF, Paint.Align.LEFT);
        Ui.wrap(c, p.prompt, 220, 102, vw - 260, 23, 0xFFDDE3E8, Paint.Align.LEFT);

        ContraptionSimulator.Frame fr = (runResult != null && !runResult.frames.isEmpty())
                ? runResult.frames.get(Math.min(frameIdx, runResult.frames.size() - 1)) : null;
        boolean g1 = fr != null && fr.gate1Open, g2 = fr != null && fr.gate2Open;

        for (int r = 0; r < p.rows; r++) {
            for (int col = 0; col < p.cols; col++) {
                int i = p.idx(r, col);
                char ch = p.grid[i];
                float l = ox + col * cell, tp = oy + r * cell;
                c.drawRect(l, tp, l + cell, tp + cell, Draw.fill(ch == '#' ? 0xFF4A535C : 0xFFEFE4CE));
                if (ch == '#') Draw.rrect(c, l + 2, tp + 2, l + cell - 2, tp + cell - 2, 4, 0xFF5D6B78, 2);
                else c.drawRect(l, tp, l + cell, tp + cell, Draw.line(0x22000000, 1.5f));
                if (i == hintCell) Draw.rrect(c, l + 3, tp + 3, l + cell - 3, tp + cell - 3, 10, 0x88FFE066, 4);

                if (ch == 'P') {
                    boolean pulled = pulledPins.contains(i);
                    if (pulled) {
                        Draw.rrect(c, l + cell * 0.1f, tp + cell * 0.4f, l + cell * 0.9f, tp + cell * 0.6f, 6, 0x44888888, 2);
                    } else {
                        Draw.rrect(c, l + 4, tp + cell * 0.34f, l + cell - 4, tp + cell * 0.66f, 8, 0xFFFF8A1F, 3);
                        Draw.circle(c, l + cell * 0.8f, tp + cell * 0.5f, cell * 0.14f, Pal.GOLD, 2);
                    }
                } else if (ch == '/' || ch == '\\') {
                    if (ch == '/') c.drawLine(l + 8, tp + cell - 8, l + cell - 8, tp + 8, Draw.line(Pal.STEEL_DARK, 10));
                    else c.drawLine(l + 8, tp + 8, l + cell - 8, tp + cell - 8, Draw.line(Pal.STEEL_DARK, 10));
                } else if (ch == 'L' || ch == 'R') {
                    boolean pointLeft = (ch == 'L' && !flippedSwitches.contains(i)) || (ch == 'R' && flippedSwitches.contains(i));
                    Draw.rrect(c, l + 8, tp + 8, l + cell - 8, tp + cell - 8, 12, 0xFF9FD3E8, 3);
                    if (pointLeft) c.drawLine(l + 14, tp + 14, l + cell - 14, tp + cell - 14, Draw.line(0xFF1E5FB0, 8));
                    else c.drawLine(l + cell - 14, tp + 14, l + 14, tp + cell - 14, Draw.line(0xFF1E5FB0, 8));
                    Ui.center(c, pointLeft ? "◀" : "▶", l + cell / 2, tp + cell * 0.62f, 22, Pal.INK);
                } else if (ch == '1' || ch == '2') {
                    boolean on = ch == '1' ? g1 : g2;
                    Draw.rrect(c, l + 10, tp + cell * 0.68f, l + cell - 10, tp + cell - 4, 6, on ? Pal.GREEN_OK : Pal.GOLD, 3);
                    Ui.center(c, String.valueOf(ch), l + cell / 2, tp + cell * 0.56f, 20, Pal.INK);
                } else if (ch == 'a' || ch == 'b') {
                    boolean open = ch == 'a' ? g1 : g2;
                    if (!open) {
                        Draw.rrect(c, l + 4, tp + cell * 0.2f, l + cell - 4, tp + cell * 0.8f, 6, Pal.RED_BAD, 3);
                        Ui.center(c, ch == 'a' ? "1" : "2", l + cell / 2, tp + cell * 0.58f, 24, 0xFFFFFFFF);
                    }
                } else if (ch == 'B') {
                    Draw.rrect(c, l + 8, tp + cell * 0.25f, l + cell - 8, tp + cell - 4, 10, Pal.GREEN_OK, 3);
                    Ui.center(c, "IN", l + cell / 2, tp + cell * 0.72f, 20, 0xFFFFFFFF);
                } else if (ch == 'X') {
                    Draw.rrect(c, l + 6, tp + cell * 0.28f, l + cell - 6, tp + cell - 4, 10, Pal.OIL, 3);
                    Ui.center(c, "OIL", l + cell / 2, tp + cell * 0.72f, 18, 0xFFFF8A1F);
                }
            }
        }

        // Draw balls (either live simulation frame or spawn positions)
        if (fr != null) {
            for (ContraptionSimulator.Ball b : fr.balls) {
                if (b.done || b.trapped) continue;
                drawBall(c, ox + b.c * cell + cell / 2, oy + b.r * cell + cell / 2, b.heavy);
            }
        } else {
            for (int r = 0; r < p.rows; r++)
                for (int col = 0; col < p.cols; col++) {
                    char ch = p.grid[p.idx(r, col)];
                    if (ch == 'S' || ch == 'H') drawBall(c, ox + col * cell + cell / 2, oy + r * cell + cell / 2, ch == 'H');
                }
        }

        // Side legend & hint panel
        float px = vw - 380;
        Ui.panel(c, px, 148, vw - 24, vh - 356, Pal.PANEL);
        Ui.label(c, "Legend", px + 24, 192, 28, Pal.INK, Paint.Align.LEFT);
        drawBall(c, px + 44, 232, false);
        Ui.label(c, "Steel ball (light)", px + 76, 240, 22, Pal.INK, Paint.Align.LEFT);
        drawBall(c, px + 44, 284, true);
        Ui.label(c, "Iron ball (opens plates)", px + 76, 292, 22, Pal.INK, Paint.Align.LEFT);
        Ui.wrap(c, hintMsg.isEmpty() ? "Tap pins to pull them out. Tap switches to flip their direction." : hintMsg,
                px + 24, 336, 308, 22, hintMsg.isEmpty() ? 0xFF5A4A36 : Pal.TEAL, Paint.Align.LEFT);
        drawButtons(c);
    }

    private void drawBall(Canvas c, float x, float y, boolean heavy) {
        float r = cell * 0.30f;
        if (r < 12) r = 16;
        Draw.circle(c, x, y, r, heavy ? 0xFF3E444D : 0xFFB8C6D4, 3);
        if (heavy) c.drawCircle(x, y, r - 3, Draw.line(Pal.GOLD, 4));
        Draw.circle(c, x - r * 0.3f, y - r * 0.3f, r * 0.25f, 0xAAFFFFFF, 0);
    }
}
