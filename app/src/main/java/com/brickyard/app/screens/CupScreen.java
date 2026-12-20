package com.brickyard.app.screens;

import android.graphics.Canvas;
import android.graphics.Paint;

import com.brickyard.app.art.Draw;
import com.brickyard.app.art.Pal;
import com.brickyard.app.game.Game;
import com.brickyard.app.ui.Button;
import com.brickyard.app.ui.Screen;
import com.brickyard.app.ui.Ui;
import com.brickyard.engine.cars.GarageCatalog;

import java.util.ArrayList;
import java.util.List;

/**
 * Championship Cups: 4 multi-stage rallies racing head-to-head against Grandpa Bo, Juno, and Sprocket!
 */
public final class CupScreen extends Screen {
    private final String vehicle;
    private final List<GarageCatalog.Cup> cups;
    private final List<Button> cupBtns = new ArrayList<>();
    private final Button back, raceStageBtn, benchBtn;
    private int selectedCup;
    private int stageIdx; // 0..2 inside active cup

    public CupScreen(final Game g, String vehicle) {
        super(g);
        this.vehicle = vehicle;
        this.cups = new ArrayList<>(g.content.garage.cups.values());
        back = new Button("Garage", 0xFFBDB6A8, new Runnable() { @Override public void run() { g.pop(); } });
        benchBtn = new Button("Tune Car", 0xFFFF8A1F, new Runnable() { @Override public void run() { g.push(new BenchScreen(g, CupScreen.this.vehicle)); } });
        raceStageBtn = new Button("Race Stage 1!", Pal.GREEN_OK, new Runnable() { @Override public void run() { startStage(); } });
        for (int k = 0; k < cups.size(); k++) {
            final int idx = k;
            final GarageCatalog.Cup cup = cups.get(k);
            Button b = new Button(cup.name, 0xFFE8C89A, new Runnable() {
                @Override public void run() { selectedCup = idx; stageIdx = 0; }
            });
            b.textSize = 24;
            cupBtns.add(b);
            buttons.add(b);
        }
        buttons.add(back);
        buttons.add(benchBtn);
        buttons.add(raceStageBtn);
    }

    private void startStage() {
        final GarageCatalog.Cup cup = cups.get(selectedCup);
        if (!g.progress.cupUnlocked(cup)) return;
        String trackId = cup.tracks.get(stageIdx);
        GarageCatalog.Track tr = g.content.garage.tracks.get(trackId);
        if (tr == null) return;
        g.push(new TrackScreen(g, vehicle, tr, cup, stageIdx, new TrackScreen.CupCallback() {
            @Override public void onFinish(int place) {
                if (stageIdx < cup.tracks.size() - 1) {
                    stageIdx++;
                } else {
                    g.progress.recordCupFinish(cup.id, place);
                    if (place == 1) g.audio.play("trophy");
                    g.save();
                    stageIdx = 0;
                }
            }
        }));
    }

    @Override
    public void enter() {
        g.audio.music("show");
    }

    @Override
    public void layout(float vw, float vh) {
        super.layout(vw, vh);
        back.at(24, 20, 180, 76);
        int n = cupBtns.size();
        float cw = Math.min(280, (vw - 80) / Math.max(1, n) - 16);
        float x0 = (vw - n * (cw + 16) + 16) / 2;
        for (int k = 0; k < n; k++) cupBtns.get(k).at(x0 + k * (cw + 16), 116, cw, 92);
        benchBtn.at(vw / 2 - 310, vh - 120, 280, 92);
        raceStageBtn.at(vw / 2 + 30, vh - 120, 300, 92);
    }

    @Override
    public void update(float dt) {
        super.update(dt);
        for (int k = 0; k < cups.size(); k++) {
            GarageCatalog.Cup c = cups.get(k);
            boolean open = g.progress.cupUnlocked(c);
            Integer trophy = g.profile.cupTrophies.get(c.id);
            Button b = cupBtns.get(k);
            b.enabled = true;
            b.locked = !open;
            b.color = (k == selectedCup) ? 0xFFFFE066 : 0xFFE8C89A;
            b.badge = trophy == null ? null : trophy == 1 ? "🥇" : trophy == 2 ? "🥈" : "🥉";
        }
        GarageCatalog.Cup cur = cups.get(selectedCup);
        raceStageBtn.enabled = g.progress.cupUnlocked(cur);
        raceStageBtn.label = "Race Stage " + (stageIdx + 1) + "!";
    }

    @Override
    public void draw(Canvas c) {
        Draw.rrectGrad(c, 0, 0, vw, vh, 0, 0xFF2B3A4E, 0xFF1A2330, 0);
        Ui.label(c, "Championship Cups", 230, 72, 42, 0xFFFFFFFF, Paint.Align.LEFT);
        Ui2.topBar(c, g.profile.stars, g.profile.coins, vw - 446, 20);
        GarageCatalog.Cup cup = cups.get(selectedCup);
        float l = 50, r = vw - 50, t = 230, b = vh - 144;
        Ui.panel(c, l, t, r, b, Pal.PANEL);
        Ui.label(c, cup.name, l + 36, t + 56, 38, Pal.INK, Paint.Align.LEFT);
        boolean open = g.progress.cupUnlocked(cup);
        if (!open) {
            GarageCatalog.Repair rep = g.content.garage.repairs.get(cup.unlockBay);
            Ui.center(c, "Finish \"" + (rep != null ? rep.name : cup.unlockBay) + "\" to unlock this cup!", vw / 2, (t + b) / 2, 30, Pal.RED_BAD);
        } else {
            Ui.label(c, "Prize: " + cup.rewardCoins + " coins + Trophy", r - 36, t + 56, 26, Pal.GOLD_DARK, Paint.Align.RIGHT);
            // Stages
            float sy = t + 100;
            for (int i = 0; i < cup.tracks.size(); i++) {
                String tid = cup.tracks.get(i);
                GarageCatalog.Track tr = g.content.garage.tracks.get(tid);
                float sx = l + 36 + i * ((r - l - 108) / 3f + 18);
                float sw = (r - l - 108) / 3f;
                int fill = i == stageIdx ? 0xFFFFE066 : i < stageIdx ? 0xFFE3F4E1 : 0xFFFFFFFF;
                Draw.rrect(c, sx, sy, sx + sw, sy + 110, 16, fill, 3);
                Ui.center(c, "Stage " + (i + 1), sx + sw / 2, sy + 42, 24, Pal.INK);
                Ui.center(c, tr != null ? tr.name : tid, sx + sw / 2, sy + 82, 22, 0xFF5A4A36);
            }
            // Rivals
            float ry = sy + 148;
            Ui.label(c, "Head-to-Head Rivals:", l + 36, ry, 26, Pal.INK, Paint.Align.LEFT);
            for (int i = 0; i < cup.rivals.size(); i++) {
                GarageCatalog.Rival rv = cup.rivals.get(i);
                float rx = l + 36 + i * ((r - l - 108) / 3f + 18);
                float rw = (r - l - 108) / 3f;
                Draw.rrect(c, rx, ry + 20, rx + rw, ry + 110, 14, 0xFFFFFFFF, 3);
                Draw.circle(c, rx + 36, ry + 65, 18, rv.colorHex, 3);
                Ui.label(c, rv.name, rx + 68, ry + 58, 26, Pal.INK, Paint.Align.LEFT);
                Ui.label(c, "Spd " + rv.speed + " · Grp " + rv.grip + " · Bst " + rv.boost, rx + 68, ry + 90, 20, 0xFF5A4A36, Paint.Align.LEFT);
            }
        }
        drawButtons(c);
    }
}
