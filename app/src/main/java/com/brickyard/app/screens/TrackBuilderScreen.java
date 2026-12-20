package com.brickyard.app.screens;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;

import com.brickyard.app.art.Draw;
import com.brickyard.app.art.Pal;
import com.brickyard.app.game.Game;
import com.brickyard.app.ui.Button;
import com.brickyard.app.ui.Screen;
import com.brickyard.app.ui.Ui;
import com.brickyard.engine.cars.BrickVehicleModel;
import com.brickyard.engine.cars.GarageCatalog;
import com.brickyard.engine.profile.Profile;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Custom Track Builder: snap 4-8 track pieces together, buy new stunt pieces (Ice Sheet, Boost Pad,
 * Stunt Loop) through the Workshop Ledger, save up to 3 custom courses, and launch Race It!
 */
public final class TrackBuilderScreen extends Screen {
    private final String vehicle;
    private int slotIdx;
    private final List<String> segments = new ArrayList<>();
    private final List<GarageCatalog.TrackPiece> catalogPieces;
    private final List<Button> pieceBtns = new ArrayList<>();
    private final Button[] slotTabs = new Button[3];
    private final Button back, undoBtn, clearBtn, raceBtn, buyBtn, cancelBtn;
    private GarageCatalog.TrackPiece pendingBuy;

    public TrackBuilderScreen(final Game g, String vehicle) {
        super(g);
        this.vehicle = vehicle;
        this.catalogPieces = new ArrayList<>(g.content.garage.trackPieces.values());
        back = new Button("Bench", 0xFFBDB6A8, new Runnable() { @Override public void run() { saveSlot(); g.pop(); } });
        undoBtn = new Button("Remove Last", 0xFFFF8A1F, new Runnable() {
            @Override public void run() {
                if (!segments.isEmpty()) { segments.remove(segments.size() - 1); saveSlot(); g.audio.play("tap", 0.6f, 0.9f); }
            }
        });
        undoBtn.textSize = 22;
        clearBtn = new Button("Clear", 0xFFBDB6A8, new Runnable() {
            @Override public void run() { segments.clear(); saveSlot(); }
        });
        clearBtn.textSize = 22;
        raceBtn = new Button("Race It!", Pal.GREEN_OK, new Runnable() {
            @Override public void run() {
                if (segments.size() < 2) return;
                saveSlot();
                GarageCatalog.Track custom = buildTrack();
                g.push(new TrackScreen(g, TrackBuilderScreen.this.vehicle, custom));
            }
        });
        buyBtn = new Button("Buy Piece!", Pal.GREEN_OK, new Runnable() { @Override public void run() { confirmBuy(); } });
        cancelBtn = new Button("Not now", 0xFFBDB6A8, new Runnable() { @Override public void run() { pendingBuy = null; } });

        for (int k = 0; k < 3; k++) {
            final int idx = k;
            slotTabs[k] = new Button("Course " + (k + 1), 0xFFE8C89A, new Runnable() {
                @Override public void run() { saveSlot(); slotIdx = idx; loadSlot(); }
            });
            slotTabs[k].textSize = 24;
            buttons.add(slotTabs[k]);
        }
        for (final GarageCatalog.TrackPiece tp : catalogPieces) {
            Button b = new Button(tp.name, pieceColor(tp.type), new Runnable() {
                @Override public void run() { tapPiece(tp); }
            });
            b.textSize = 22;
            pieceBtns.add(b);
            buttons.add(b);
        }
        buttons.add(back);
        buttons.add(undoBtn);
        buttons.add(clearBtn);
        buttons.add(raceBtn);
        buttons.add(buyBtn);
        buttons.add(cancelBtn);
        loadSlot();
    }

    private void loadSlot() {
        segments.clear();
        String name = "My Course " + (slotIdx + 1);
        for (Profile.CustomTrack ct : g.profile.customTracks) {
            if (name.equals(ct.name)) { segments.addAll(ct.segments); break; }
        }
        if (segments.isEmpty() && slotIdx == 0) {
            segments.add("straight");
            segments.add("ramp");
            segments.add("mud");
            segments.add("straight");
        }
    }

    private void saveSlot() {
        String name = "My Course " + (slotIdx + 1);
        Profile.CustomTrack found = null;
        for (Profile.CustomTrack ct : g.profile.customTracks) {
            if (name.equals(ct.name)) { found = ct; break; }
        }
        if (segments.isEmpty()) {
            if (found != null) g.profile.customTracks.remove(found);
        } else {
            if (found == null) {
                found = new Profile.CustomTrack();
                found.name = name;
                g.profile.customTracks.add(found);
            }
            found.segments.clear();
            found.segments.addAll(segments);
        }
        g.save();
    }

    private GarageCatalog.Track buildTrack() {
        List<GarageCatalog.Segment> list = new ArrayList<>();
        for (String t : segments) {
            GarageCatalog.TrackPiece tp = g.content.garage.trackPieces.get(t);
            GarageCatalog.Segment s = new GarageCatalog.Segment();
            s.type = t;
            s.length = tp != null ? tp.defaultLength : 22;
            list.add(s);
        }
        return BrickVehicleModel.buildCustomTrack("custom-" + (slotIdx + 1), "My Course " + (slotIdx + 1), list, g.content.garage);
    }

    private void tapPiece(GarageCatalog.TrackPiece tp) {
        if (!g.progress.trackPieceUnlocked(tp.type)) {
            pendingBuy = tp;
            return;
        }
        if (segments.size() >= 8) {
            g.audio.play("bounce", 0.6f, 1f);
            return;
        }
        segments.add(tp.type);
        saveSlot();
        g.audio.play("snap_3", 0.8f, 1.1f);
    }

    private void confirmBuy() {
        if (pendingBuy == null) return;
        if (g.progress.buyTrackPiece(pendingBuy.type)) {
            g.save();
            g.audio.play("coin");
            g.audio.play("star", 0.5f, 1.2f);
        }
        pendingBuy = null;
    }

    private static int pieceColor(String type) {
        if ("ice".equals(type)) return 0xFF9CE3FF;
        if ("boost".equals(type)) return 0xFF56E1FF;
        if ("loop".equals(type)) return 0xFFFF8A1F;
        if ("ramp".equals(type)) return 0xFFE0B13A;
        if ("mud".equals(type)) return 0xFF9C724A;
        if ("hill".equals(type)) return 0xFF7FB069;
        return 0xFFCFD6DC;
    }

    @Override
    public void layout(float vw, float vh) {
        super.layout(vw, vh);
        back.at(24, 20, 170, 74);
        for (int k = 0; k < 3; k++) slotTabs[k].at(214 + k * 168, 20, 156, 68);
        int n = pieceBtns.size();
        float pw = Math.min(180, (vw - 80) / Math.max(1, n) - 10);
        float px0 = (vw - n * (pw + 10) + 10) / 2;
        for (int k = 0; k < n; k++) pieceBtns.get(k).at(px0 + k * (pw + 10), vh - 250, pw, 98);
        undoBtn.at(36, vh - 120, 220, 86);
        clearBtn.at(270, vh - 120, 160, 86);
        raceBtn.at(vw - 320, vh - 120, 280, 92);
        buyBtn.at(vw / 2 + 16, vh - 126, 250, 96);
        cancelBtn.at(vw / 2 - 266, vh - 126, 250, 96);
    }

    @Override
    public void update(float dt) {
        super.update(dt);
        for (int k = 0; k < 3; k++) {
            slotTabs[k].color = (slotIdx == k) ? 0xFFFFE066 : 0xFFE8C89A;
            slotTabs[k].visible = pendingBuy == null;
        }
        for (int k = 0; k < catalogPieces.size(); k++) {
            GarageCatalog.TrackPiece tp = catalogPieces.get(k);
            boolean open = g.progress.trackPieceUnlocked(tp.type);
            Button b = pieceBtns.get(k);
            b.visible = pendingBuy == null;
            b.enabled = true;
            b.priceBadge = open ? null : String.valueOf(tp.price);
            b.badge = open ? "+" : null;
        }
        back.visible = undoBtn.visible = clearBtn.visible = raceBtn.visible = pendingBuy == null;
        undoBtn.enabled = !segments.isEmpty();
        clearBtn.enabled = !segments.isEmpty();
        raceBtn.enabled = segments.size() >= 2;
        buyBtn.visible = cancelBtn.visible = pendingBuy != null;
        buyBtn.enabled = pendingBuy != null && g.profile.coins >= pendingBuy.price;
    }

    @Override
    public void draw(Canvas c) {
        Draw.rrectGrad(c, 0, 0, vw, vh, 0, 0xFF3E5566, 0xFF283742, 0);
        Ui.label(c, "Custom Track Builder", 220, 128, 36, 0xFFFFFFFF, Paint.Align.LEFT);
        Ui.label(c, segments.size() + " / 8 pieces (min 2)", vw - 40, 128, 26, 0xFFDDE3E8, Paint.Align.RIGHT);
        if (pendingBuy == null) Ui2.topBar(c, g.profile.stars, g.profile.coins, vw - 446, 20);

        // Live preview strip
        float pl = 40, pr = vw - 40, pt = 152, pb = vh - 310;
        Ui.panel(c, pl, pt, pr, pb, 0xFFEDF6FA);
        if (segments.isEmpty()) {
            Ui.center(c, "Tap track pieces below to build your course!", vw / 2, (pt + pb) / 2, 30, 0xFF7A8B99);
        } else {
            float segW = (pr - pl - 48) / Math.max(4, segments.size());
            float baseY = pb - 72;
            for (int k = 0; k < segments.size(); k++) {
                String t = segments.get(k);
                float sx = pl + 24 + k * segW, ex = sx + segW - 6;
                int col = pieceColor(t);
                if ("loop".equals(t)) {
                    float cx = (sx + ex) / 2, r = Math.min(segW * 0.34f, (pb - pt - 130) * 0.45f);
                    c.drawCircle(cx, baseY - r, r, Draw.line(col, 14));
                    c.drawCircle(cx, baseY - r, r, Draw.line(Pal.INK, 3));
                } else if ("ramp".equals(t)) {
                    Path rp = new Path();
                    rp.moveTo(sx, baseY); rp.lineTo(ex - segW * 0.25f, baseY - 68); rp.lineTo(ex - segW * 0.25f, baseY); rp.close();
                    Draw.path(c, rp, col, 3);
                } else if ("hill".equals(t)) {
                    Path hp = new Path();
                    hp.moveTo(sx, baseY); hp.lineTo(ex, baseY - 76); hp.lineTo(ex, baseY + 12); hp.lineTo(sx, baseY + 12); hp.close();
                    Draw.path(c, hp, col, 3);
                } else {
                    Draw.rrect(c, sx, baseY - 18, ex, baseY + 18, 6, col, 3);
                }
                Ui.center(c, (k + 1) + ". " + t.toUpperCase(Locale.ROOT), (sx + ex) / 2, baseY + 46, 18, Pal.INK);
            }
            if (segments.size() >= 2) {
                GarageCatalog.Track tr = buildTrack();
                String pars = String.format(Locale.ROOT, "Auto Par Times:   Gold %.1f s   ·   Silver %.1f s   ·   Bronze %.1f s", tr.gold, tr.silver, tr.bronze);
                Ui.center(c, pars, vw / 2, pt + 40, 24, Pal.TEAL);
            }
        }
        Ui.label(c, "Tap a piece to add it (locked pieces open with coins!):", 44, vh - 270, 22, 0xFFDDE3E8, Paint.Align.LEFT);
        drawButtons(c);
        if (pendingBuy != null) {
            c.drawRect(0, 0, vw, vh, Draw.fill(0x77000000));
            Ui2.ledger(c, pendingBuy.name + " (" + pendingBuy.price + " coins)", pendingBuy.blurb,
                    g.profile.coins, pendingBuy.price, vw / 2 - 440, vh - 444, 880);
            buyBtn.draw(c);
            cancelBtn.draw(c);
        }
    }

    @Override
    public boolean onDown(float x, float y) {
        if (pendingBuy != null) {
            if (buyBtn.hit(x, y) || cancelBtn.hit(x, y)) return super.onDown(x, y);
            return true;
        }
        return super.onDown(x, y);
    }
}
