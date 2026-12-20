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
import com.brickyard.engine.contraptions.ContraptionPuzzle;
import com.brickyard.engine.gears.GearPuzzle;
import com.brickyard.engine.model.Level;
import com.brickyard.engine.profile.Campaign;

import java.util.ArrayList;
import java.util.List;

/** Paged browser for the 24 Blueprint Puzzles, 21 Gear Fix-Its, and 8 Shop Contraptions. */
public final class PuzzleListScreen extends Screen {
    public static final int MODE_BLUEPRINTS = 0, MODE_GEARS = 1, MODE_CONTRAPTIONS = 2;
    private static final int PER_PAGE = 12;

    private final int mode;
    private int page;
    private final List<Button> cards = new ArrayList<>();
    private final List<Campaign.Unlockable> visibleItems = new ArrayList<>();
    private final List<Campaign.Unlockable> items;
    private final Button back, sandboxBtn, prevBtn, nextBtn;

    public PuzzleListScreen(final Game g, boolean blueprints) {
        this(g, blueprints ? MODE_BLUEPRINTS : MODE_GEARS);
    }

    public PuzzleListScreen(final Game g, int mode) {
        super(g);
        this.mode = mode;
        this.items = mode == MODE_BLUEPRINTS ? g.content.campaign.blueprints
                : mode == MODE_GEARS ? g.content.campaign.gears : g.content.campaign.contraptions;
        back = new Button("Garage", 0xFFBDB6A8, new Runnable() { @Override public void run() { g.pop(); } });
        sandboxBtn = new Button("Free-Build Pegboard", 0xFFFF8A1F, new Runnable() {
            @Override public void run() { g.push(GearScreen.sandbox(g)); }
        });
        sandboxBtn.textSize = 23;
        sandboxBtn.visible = mode == MODE_GEARS;
        prevBtn = new Button("◀ Prev", 0xFFE8C89A, new Runnable() { @Override public void run() { if (page > 0) { page--; rebuildCards(); } } });
        nextBtn = new Button("Next ▶", 0xFFE8C89A, new Runnable() { @Override public void run() { if ((page + 1) * PER_PAGE < items.size()) { page++; rebuildCards(); } } });
        prevBtn.textSize = nextBtn.textSize = 24;
        buttons.add(back);
        buttons.add(sandboxBtn);
        buttons.add(prevBtn);
        buttons.add(nextBtn);
        rebuildCards();
    }

    private void rebuildCards() {
        buttons.removeAll(cards);
        cards.clear();
        visibleItems.clear();
        int start = page * PER_PAGE, end = Math.min(items.size(), start + PER_PAGE);
        int col = mode == MODE_BLUEPRINTS ? 0xFF5B8FD9 : mode == MODE_GEARS ? 0xFFB58CFF : 0xFF2A9D8F;
        for (int k = start; k < end; k++) {
            final Campaign.Unlockable u = items.get(k);
            String title = mode == MODE_BLUEPRINTS ? g.content.levels.get(u.id).title
                    : mode == MODE_GEARS ? g.content.gears.get(u.id).title : g.content.contraptions.get(u.id).title;
            Button b = new Button(title, col, new Runnable() {
                @Override public void run() {
                    if (mode == MODE_BLUEPRINTS) g.push(new BriefingScreen(g, g.content.levels.get(u.id)));
                    else if (mode == MODE_GEARS) g.push(new GearScreen(g, g.content.gears.get(u.id)));
                    else g.push(new ContraptionScreen(g, g.content.contraptions.get(u.id)));
                }
            });
            b.textSize = 22;
            cards.add(b);
            visibleItems.add(u);
            buttons.add(b);
        }
        layout(vw, vh);
    }

    @Override
    public void enter() {
        g.audio.music("focus");
    }

    @Override
    public void layout(float vw, float vh) {
        super.layout(vw, vh);
        int cols = 4;
        float cw = Math.min(280, (vw - 120) / cols - 20), ch = 104;
        float x0 = (vw - cols * (cw + 22) + 22) / 2;
        for (int k = 0; k < cards.size(); k++) {
            cards.get(k).at(x0 + (k % cols) * (cw + 22), 146 + (k / cols) * (ch + 66), cw, ch);
        }
        back.at(24, 20, 180, 76);
        sandboxBtn.at(vw - 320, 20, 296, 76);
        prevBtn.at(vw / 2 - 220, vh - 96, 190, 72);
        nextBtn.at(vw / 2 + 30, vh - 96, 190, 72);
    }

    private boolean isOpen(Campaign.Unlockable u) {
        if (mode == MODE_BLUEPRINTS) return g.progress.blueprintUnlocked(u.id);
        if (mode == MODE_GEARS) return g.progress.gearUnlocked(u.id);
        return g.progress.contraptionUnlocked(u.id);
    }

    @Override
    public void update(float dt) {
        super.update(dt);
        for (int k = 0; k < visibleItems.size(); k++) {
            Campaign.Unlockable u = visibleItems.get(k);
            cards.get(k).enabled = isOpen(u) && !g.shopClosed();
            cards.get(k).badge = g.profile.won.contains(u.id) ? "✓" : null;
        }
        boolean paged = items.size() > PER_PAGE;
        prevBtn.visible = nextBtn.visible = paged;
        prevBtn.enabled = page > 0;
        nextBtn.enabled = (page + 1) * PER_PAGE < items.size();
    }

    @Override
    public void draw(Canvas c) {
        int bg = mode == MODE_BLUEPRINTS ? 0xFF1F3B5C : mode == MODE_GEARS ? 0xFF4A3B5C : 0xFF1D4742;
        Draw.rrectGrad(c, 0, 0, vw, vh, 0, Pal.lighter(bg, 0.15f), bg, 0);
        for (float x = 0; x < vw; x += 40) c.drawLine(x, 0, x, vh, Draw.line(0x22FFFFFF, 1.5f));
        for (float y = 0; y < vh; y += 40) c.drawLine(0, y, vw, y, Draw.line(0x22FFFFFF, 1.5f));
        String title = mode == MODE_BLUEPRINTS ? "Blueprint Puzzles" : mode == MODE_GEARS ? "Gear Fix-Its" : "Shop Contraptions";
        String desc = mode == MODE_BLUEPRINTS ? "24 planning boards — win in exact moves!"
                : mode == MODE_GEARS ? "21 gear rigs — stacked ratios & one-way ratchets!"
                : "8 ball-routing rigs — pins, switches & pressure gates!";
        Ui.label(c, title, 230, 72, 44, 0xFFFFFFFF, Paint.Align.LEFT);
        Ui.label(c, desc, 232, 108, 24, 0xFFDDE3E8, Paint.Align.LEFT);
        if (items.size() > PER_PAGE) {
            int pages = (items.size() + PER_PAGE - 1) / PER_PAGE;
            Ui.center(c, "Page " + (page + 1) + " / " + pages, vw / 2, vh - 52, 22, 0xFFDDE3E8);
        }
        drawButtons(c);
        for (int k = 0; k < visibleItems.size(); k++) {
            Campaign.Unlockable u = visibleItems.get(k);
            Button b = cards.get(k);
            boolean open = isOpen(u);
            String sub;
            if (!open) {
                if (mode == MODE_BLUEPRINTS || mode == MODE_CONTRAPTIONS) sub = "Opens after level " + (g.content.campaign.storyIndex(u.unlockAfter) + 1);
                else {
                    GarageCatalog.Repair r = g.content.garage.repairs.get(u.unlockAfter);
                    sub = "Opens with: " + (r == null ? "a repair" : r.name);
                }
            } else if (mode == MODE_BLUEPRINTS) {
                Level L = g.content.levels.get(u.id);
                sub = "Win in exactly " + L.exactMoves;
            } else if (mode == MODE_GEARS) {
                GearPuzzle gp = g.content.gears.get(u.id);
                sub = "Bay " + gp.bay + (gp.allowStack ? " · Stack" : "");
            } else {
                ContraptionPuzzle cp = g.content.contraptions.get(u.id);
                sub = "Bay " + cp.bay;
            }
            Ui.wrap(c, sub, b.r.centerX(), b.r.bottom + 34, b.r.width() + 10, 19, 0xFFFFFFFF, Paint.Align.CENTER);
        }
    }
}
