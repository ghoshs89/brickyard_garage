package com.brickyard.app.screens;

import android.graphics.Canvas;
import android.graphics.Paint;

import com.brickyard.app.art.CarArt;
import com.brickyard.app.art.Draw;
import com.brickyard.app.art.Pal;
import com.brickyard.app.game.Game;
import com.brickyard.app.ui.Button;
import com.brickyard.app.ui.Screen;
import com.brickyard.app.ui.Ui;
import com.brickyard.engine.cars.BrickVehicleModel;
import com.brickyard.engine.cars.GarageCatalog;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Snap brick parts onto any vehicle, customize racing numbers & stripes, toggle Cross-Fit Brick Mix,
 * compare Speed / Grip / Boost, pick any of the 3 tracks, and launch a Test Drive!
 */
public final class BenchScreen extends Screen {
    private static final int[] NUMBERS = {0, 1, 7, 11, 24, 42, 77, 88, 99};
    private static final String[] STRIPE_NAMES = {"Plain", "Racing", "Checkered", "Lightning"};

    private String vehicle;
    private String slot = "CHASSIS";
    private int trackIdx;
    private int partPage;
    private int benchMode; // 0 = Parts, 1 = Chassis Lab, 2 = Gearbox
    private final List<GarageCatalog.Track> trackList;
    private final List<Button> slotBtns = new ArrayList<>();
    private final List<Button> partBtns = new ArrayList<>();
    private final List<Button> blockBtns = new ArrayList<>();
    private final List<GarageCatalog.ChassisBlock> blockList = new ArrayList<>();
    private final List<GarageCatalog.Part> visibleParts = new ArrayList<>();
    private final List<GarageCatalog.Part> allSlotParts = new ArrayList<>();
    private final Button back, drive, buy, cancel, mixBtn, numBtn, stripeBtn, trackBtn, prevPage, nextPage;
    private final Button modePartsBtn, modeChassisBtn, modeGearBtn, builderBtn, cupsBtn;
    private final Button drive8Btn, drive16Btn, drive24Btn, wheel8Btn, wheel16Btn, wheel24Btn;
    private final Button[] carTabs = new Button[5];
    private GarageCatalog.Part focus, pendingBuy;
    private GarageCatalog.ChassisBlock pendingBlock;

    public BenchScreen(final Game g, String vehicle) {
        super(g);
        this.vehicle = vehicle;
        this.trackList = new ArrayList<>(g.content.garage.tracks.values());
        this.trackIdx = defaultTrackIndex(vehicle);

        for (final String s : GarageCatalog.SLOTS) {
            Button b = new Button(s.charAt(0) + s.substring(1).toLowerCase(), 0xFFE8C89A, new Runnable() {
                @Override public void run() { slot = s; focus = null; partPage = 0; rebuildParts(); }
            });
            b.textSize = 23;
            b.icon = new Button.Icon() { @Override public void draw(Canvas c, float x, float y, float sz) { CarArt.slotIcon(c, s, x, y, sz, 0xFFE03B2E); } };
            slotBtns.add(b);
            buttons.add(b);
        }
        mixBtn = new Button("Brick Mix", 0xFF9FD3E8, new Runnable() {
            @Override public void run() {
                g.profile.mixParts = !g.profile.mixParts;
                g.save();
                partPage = 0;
                rebuildParts();
            }
        });
        mixBtn.textSize = 22;
        numBtn = new Button("# --", 0xFFE8C89A, new Runnable() { @Override public void run() { cycleNumber(); } });
        numBtn.textSize = 22;
        stripeBtn = new Button("Stripe", 0xFFE8C89A, new Runnable() { @Override public void run() { cycleStripe(); } });
        stripeBtn.textSize = 22;
        trackBtn = new Button("Track", 0xFF9FD3E8, new Runnable() {
            @Override public void run() { trackIdx = (trackIdx + 1) % trackList.size(); }
        });
        trackBtn.textSize = 22;
        prevPage = new Button("◀", 0xFFE8C89A, new Runnable() { @Override public void run() { if (partPage > 0) { partPage--; rebuildParts(); } } });
        nextPage = new Button("▶", 0xFFE8C89A, new Runnable() { @Override public void run() { if ((partPage + 1) * 3 < allSlotParts.size()) { partPage++; rebuildParts(); } } });
        prevPage.textSize = 24;
        nextPage.textSize = 24;

        back = new Button("Garage", 0xFFBDB6A8, new Runnable() { @Override public void run() { g.pop(); } });
        drive = new Button("Test Drive!", 0xFFE03B2E, new Runnable() {
            @Override public void run() {
                GarageCatalog.Track tr = trackList.get(trackIdx);
                g.push(new TrackScreen(g, BenchScreen.this.vehicle, tr.id));
            }
        });
        buy = new Button("Buy it!", Pal.GREEN_OK, new Runnable() { @Override public void run() { confirmBuy(); } });
        cancel = new Button("Not now", 0xFFBDB6A8, new Runnable() { @Override public void run() { pendingBuy = null; pendingBlock = null; } });

        modePartsBtn = new Button("Parts", 0xFFFFE066, new Runnable() { @Override public void run() { benchMode = 0; } });
        modeChassisBtn = new Button("Chassis Lab", 0xFFE8C89A, new Runnable() { @Override public void run() { benchMode = 1; } });
        modeGearBtn = new Button("Gearbox", 0xFFE8C89A, new Runnable() { @Override public void run() { benchMode = 2; } });
        modePartsBtn.textSize = modeChassisBtn.textSize = modeGearBtn.textSize = 21;

        builderBtn = new Button("Track Builder", 0xFF9FD3E8, new Runnable() { @Override public void run() { g.push(new TrackBuilderScreen(g, BenchScreen.this.vehicle)); } });
        cupsBtn = new Button("Cup Races", 0xFFFFD23F, new Runnable() { @Override public void run() { g.push(new CupScreen(g, BenchScreen.this.vehicle)); } });
        builderBtn.textSize = cupsBtn.textSize = 21;

        drive8Btn = new Button("8T", 0xFFE8C89A, new Runnable() { @Override public void run() { setGear(true, 8); } });
        drive16Btn = new Button("16T", 0xFFE8C89A, new Runnable() { @Override public void run() { setGear(true, 16); } });
        drive24Btn = new Button("24T", 0xFFE8C89A, new Runnable() { @Override public void run() { setGear(true, 24); } });
        wheel8Btn = new Button("8T", 0xFFE8C89A, new Runnable() { @Override public void run() { setGear(false, 8); } });
        wheel16Btn = new Button("16T", 0xFFE8C89A, new Runnable() { @Override public void run() { setGear(false, 16); } });
        wheel24Btn = new Button("24T", 0xFFE8C89A, new Runnable() { @Override public void run() { setGear(false, 24); } });

        for (final GarageCatalog.ChassisBlock cb : g.content.garage.chassisBlocks.values()) {
            blockList.add(cb);
            Button bb = new Button(cb.name, 0xFFFFFFFF, new Runnable() { @Override public void run() { tapBlock(cb); } });
            bb.textSize = 20;
            blockBtns.add(bb);
            buttons.add(bb);
        }

        buttons.add(mixBtn);
        buttons.add(numBtn);
        buttons.add(stripeBtn);
        buttons.add(trackBtn);
        buttons.add(prevPage);
        buttons.add(nextPage);
        buttons.add(modePartsBtn);
        buttons.add(modeChassisBtn);
        buttons.add(modeGearBtn);
        buttons.add(builderBtn);
        buttons.add(cupsBtn);
        buttons.add(drive8Btn); buttons.add(drive16Btn); buttons.add(drive24Btn);
        buttons.add(wheel8Btn); buttons.add(wheel16Btn); buttons.add(wheel24Btn);
        buttons.add(back);
        buttons.add(drive);
        int k = 0;
        for (final GarageCatalog.Vehicle v : g.content.garage.vehicles.values()) {
            if (k >= carTabs.length) break;
            carTabs[k] = new Button(v.name.replace("The ", ""), 0xFFE8C89A, new Runnable() {
                @Override public void run() {
                    BenchScreen.this.vehicle = v.id;
                    trackIdx = defaultTrackIndex(v.id);
                    focus = null;
                    partPage = 0;
                    rebuildParts();
                }
            });
            carTabs[k].textSize = 21;
            buttons.add(carTabs[k]);
            k++;
        }
        buttons.add(buy);
        buttons.add(cancel);
        rebuildParts();
    }

    private void setGear(boolean driveGear, int teeth) {
        int[] gb = g.progress.gearboxFor(vehicle);
        g.profile.carGearbox.put(vehicle, driveGear ? new int[]{teeth, gb[1]} : new int[]{gb[0], teeth});
        g.save();
        g.audio.play("mesh", 0.7f, 1.1f);
    }

    private void tapBlock(GarageCatalog.ChassisBlock cb) {
        if (!g.profile.ownedChassisBlocks.contains(cb.id)) {
            pendingBlock = cb;
            pendingBuy = null;
            return;
        }
        List<String> layout = g.profile.chassisLayout.get(vehicle);
        if (layout == null) { layout = new ArrayList<>(); g.profile.chassisLayout.put(vehicle, layout); }
        while (layout.remove(""));
        if (layout.contains(cb.id)) layout.remove(cb.id);
        else if (layout.size() < 6) layout.add(cb.id);
        else { g.audio.play("bounce", 0.6f, 1f); return; }
        g.save();
        g.audio.play("snap_3", 0.7f, 1.05f);
    }

    private int defaultTrackIndex(String veh) {
        for (int i = 0; i < trackList.size(); i++) if (trackList.get(i).vehicle.equals(veh)) return i;
        return 0;
    }

    private void cycleNumber() {
        int cur = g.profile.carNumbers.containsKey(vehicle) ? g.profile.carNumbers.get(vehicle) : 0;
        int next = NUMBERS[0];
        for (int i = 0; i < NUMBERS.length; i++) if (NUMBERS[i] == cur) { next = NUMBERS[(i + 1) % NUMBERS.length]; break; }
        g.profile.carNumbers.put(vehicle, next);
        g.save();
        g.audio.play("snap_3", 0.7f, 1.1f);
    }

    private void cycleStripe() {
        int cur = g.profile.carStripes.containsKey(vehicle) ? g.profile.carStripes.get(vehicle) : 0;
        g.profile.carStripes.put(vehicle, (cur + 1) % STRIPE_NAMES.length);
        g.save();
        g.audio.play("snap_2", 0.7f, 1.2f);
    }

    @Override
    public void enter() {
        g.audio.music("show");
    }

    private void rebuildParts() {
        buttons.removeAll(partBtns);
        partBtns.clear();
        visibleParts.clear();
        allSlotParts.clear();
        if (g.profile.mixParts) {
            // Current car's parts first, then any owned parts from other vehicles for cross-fit brick mixing.
            allSlotParts.addAll(g.content.garage.partsFor(vehicle, slot));
            for (GarageCatalog.Part p : g.content.garage.allPartsForSlot(slot)) {
                if (!p.vehicle.equals(vehicle) && g.profile.ownedParts.contains(p.id)) allSlotParts.add(p);
            }
        } else {
            allSlotParts.addAll(g.content.garage.partsFor(vehicle, slot));
        }
        int maxPage = Math.max(0, (allSlotParts.size() - 1) / 3);
        if (partPage > maxPage) partPage = maxPage;
        int start = partPage * 3, end = Math.min(allSlotParts.size(), start + 3);
        for (int i = start; i < end; i++) {
            final GarageCatalog.Part p = allSlotParts.get(i);
            String label = (!p.vehicle.equals(vehicle) && !p.vehicle.equals("any")) ? p.name + " ★" : p.name;
            Button b = new Button(label, 0xFFFFFFFF, new Runnable() { @Override public void run() { tapPart(p); } });
            b.textSize = 23;
            partBtns.add(b);
            visibleParts.add(p);
        }
        buttons.addAll(buttons.size() - 2, partBtns);
        layout(vw, vh);
    }

    private void tapPart(GarageCatalog.Part p) {
        focus = p;
        if (!g.progress.slotUnlocked(vehicle, slot)) {
            g.audio.play("bounce", 0.6f, 1f);
            return;
        }
        if (g.profile.ownedParts.contains(p.id)) {
            if (g.progress.equip(vehicle, p.id)) {
                g.save();
                g.audio.play("snap_" + (2 + (int) (Math.random() * 3)));
            }
        } else if (p.source.equals("shop")) {
            pendingBuy = p;
        }
    }

    private void confirmBuy() {
        if (pendingBlock != null) {
            if (g.progress.buyChassisBlock(pendingBlock.id)) {
                List<String> layout = g.profile.chassisLayout.get(vehicle);
                if (layout == null) { layout = new ArrayList<>(); g.profile.chassisLayout.put(vehicle, layout); }
                while (layout.remove(""));
                if (layout.size() < 6) layout.add(pendingBlock.id);
                g.save();
                g.audio.play("coin");
                g.audio.play("snap_4");
            }
            pendingBlock = null;
            return;
        }
        if (pendingBuy == null) return;
        if (g.progress.buyPart(pendingBuy.id)) {
            g.progress.equip(vehicle, pendingBuy.id);
            g.save();
            g.audio.play("coin");
            g.audio.play("snap_4");
        }
        pendingBuy = null;
    }

    @Override
    public void layout(float vw, float vh) {
        super.layout(vw, vh);
        for (int k = 0; k < slotBtns.size(); k++) slotBtns.get(k).at(24, 112 + k * 84, 230, 74);
        mixBtn.at(24, vh - 102, 230, 76);
        modePartsBtn.at(vw - 410, 108, 122, 54);
        modeChassisBtn.at(vw - 282, 108, 144, 54);
        modeGearBtn.at(vw - 132, 108, 114, 54);
        for (int k = 0; k < partBtns.size(); k++) partBtns.get(k).at(vw - 400, 180 + k * 108, 370, 92);
        for (int k = 0; k < blockBtns.size(); k++) {
            blockBtns.get(k).at(vw - 406 + (k % 2) * 194, 184 + (k / 2) * 92, 186, 78);
        }
        drive8Btn.at(vw - 386, 260, 100, 62); drive16Btn.at(vw - 276, 260, 100, 62); drive24Btn.at(vw - 166, 260, 100, 62);
        wheel8Btn.at(vw - 386, 396, 100, 62); wheel16Btn.at(vw - 276, 396, 100, 62); wheel24Btn.at(vw - 166, 396, 100, 62);
        prevPage.at(vw - 400, 504, 80, 54);
        nextPage.at(vw - 110, 504, 80, 54);
        back.at(24, 20, 180, 74);
        float cx = 280, cw = vw - 710;
        numBtn.at(cx, 424, cw * 0.28f - 6, 54);
        stripeBtn.at(cx + cw * 0.28f + 4, 424, cw * 0.34f - 6, 54);
        trackBtn.at(cx + cw * 0.62f + 8, 424, cw * 0.38f - 8, 54);
        builderBtn.at(cx, vh - 112, cw * 0.32f - 6, 86);
        drive.at(cx + cw * 0.32f + 2, vh - 112, cw * 0.36f - 4, 86);
        cupsBtn.at(cx + cw * 0.68f + 6, vh - 112, cw * 0.32f - 6, 86);
        for (int k = 0; k < carTabs.length; k++) if (carTabs[k] != null) carTabs[k].at(cx + k * ((cw - 32) / 5f + 8), 20, (cw - 32) / 5f, 70);
        buy.at(vw / 2 + 16, vh - 126, 250, 96);
        cancel.at(vw / 2 - 266, vh - 126, 250, 96);
    }

    @Override
    public void update(float dt) {
        super.update(dt);
        boolean overlay = pendingBuy != null || pendingBlock != null;
        boolean unlocked = g.progress.slotUnlocked(vehicle, slot);
        Map<String, String> eq = g.progress.equippedFor(vehicle);
        for (int k = 0; k < slotBtns.size(); k++) {
            String s = GarageCatalog.SLOTS[k];
            Button b = slotBtns.get(k);
            boolean slotOpen = g.progress.slotUnlocked(vehicle, s);
            b.enabled = true;
            b.locked = !slotOpen;
            b.color = s.equals(slot) ? 0xFFFFE066 : 0xFFE8C89A;
            b.visible = !overlay;
        }
        mixBtn.visible = !overlay;
        mixBtn.label = g.profile.mixParts ? "Brick Mix: ON" : "Brick Mix: OFF";
        mixBtn.color = g.profile.mixParts ? 0xFF7FDBFF : 0xFFBDB6A8;

        modePartsBtn.visible = modeChassisBtn.visible = modeGearBtn.visible = !overlay;
        modePartsBtn.color = benchMode == 0 ? 0xFFFFE066 : 0xFFE8C89A;
        modeChassisBtn.color = benchMode == 1 ? 0xFFFFE066 : 0xFFE8C89A;
        modeGearBtn.color = benchMode == 2 ? 0xFFFFE066 : 0xFFE8C89A;

        int num = g.profile.carNumbers.containsKey(vehicle) ? g.profile.carNumbers.get(vehicle) : 0;
        int stripe = g.profile.carStripes.containsKey(vehicle) ? g.profile.carStripes.get(vehicle) : 0;
        numBtn.label = num == 0 ? "No. --" : "No. " + num;
        stripeBtn.label = STRIPE_NAMES[stripe % STRIPE_NAMES.length];
        trackBtn.label = trackList.get(trackIdx).name.replace(" Strip", "").replace(" Sprint", "");
        numBtn.visible = stripeBtn.visible = trackBtn.visible = !overlay;
        builderBtn.visible = cupsBtn.visible = !overlay;

        boolean paged = benchMode == 0 && allSlotParts.size() > 3 && !overlay;
        prevPage.visible = nextPage.visible = paged;
        prevPage.enabled = partPage > 0;
        nextPage.enabled = (partPage + 1) * 3 < allSlotParts.size();

        for (int k = 0; k < partBtns.size(); k++) {
            GarageCatalog.Part p = visibleParts.get(k);
            Button b = partBtns.get(k);
            boolean owned = g.profile.ownedParts.contains(p.id), on = p.id.equals(eq.get(slot));
            b.visible = benchMode == 0 && !overlay;
            b.enabled = unlocked && (owned || p.source.equals("shop"));
            b.locked = !unlocked;
            b.color = on ? 0xFFB9F0B0 : focus == p ? 0xFFFFF2B3 : 0xFFFFFFFF;
            b.priceBadge = (!owned && p.source.equals("shop")) ? String.valueOf(p.price) : null;
            b.badge = owned ? null : p.source.equals("blueprint") ? "BP" : p.source.equals("gear") ? "Gear" : null;
        }
        List<String> layout = g.progress.chassisBlocksFor(vehicle);
        for (int k = 0; k < blockBtns.size(); k++) {
            GarageCatalog.ChassisBlock cb = blockList.get(k);
            boolean owned = g.profile.ownedChassisBlocks.contains(cb.id);
            boolean mounted = layout.contains(cb.id);
            Button bb = blockBtns.get(k);
            bb.visible = benchMode == 1 && !overlay;
            bb.color = mounted ? 0xFFB9F0B0 : 0xFFFFFFFF;
            bb.priceBadge = owned ? null : String.valueOf(cb.price);
            bb.badge = mounted ? "ON" : null;
        }
        int[] gb = g.progress.gearboxFor(vehicle);
        drive8Btn.visible = drive16Btn.visible = drive24Btn.visible = benchMode == 2 && !overlay;
        wheel8Btn.visible = wheel16Btn.visible = wheel24Btn.visible = benchMode == 2 && !overlay;
        drive8Btn.color = gb[0] == 8 ? 0xFFFFE066 : 0xFFFFFFFF;
        drive16Btn.color = gb[0] == 16 ? 0xFFFFE066 : 0xFFFFFFFF;
        drive24Btn.color = gb[0] == 24 ? 0xFFFFE066 : 0xFFFFFFFF;
        wheel8Btn.color = gb[1] == 8 ? 0xFF7FDBFF : 0xFFFFFFFF;
        wheel16Btn.color = gb[1] == 16 ? 0xFF7FDBFF : 0xFFFFFFFF;
        wheel24Btn.color = gb[1] == 24 ? 0xFF7FDBFF : 0xFFFFFFFF;

        int k = 0;
        for (GarageCatalog.Vehicle v : g.content.garage.vehicles.values()) {
            if (k >= carTabs.length) break;
            carTabs[k].enabled = g.progress.slotUnlocked(v.id, "CHASSIS");
            carTabs[k].color = v.id.equals(vehicle) ? 0xFFFFE066 : 0xFFE8C89A;
            carTabs[k].visible = !overlay;
            k++;
        }
        drive.visible = !overlay;
        drive.enabled = g.progress.slotUnlocked(vehicle, "WHEELS");
        back.visible = !overlay;
        buy.visible = cancel.visible = overlay;
        int cost = pendingBuy != null ? pendingBuy.price : pendingBlock != null ? pendingBlock.price : 0;
        buy.enabled = overlay && g.profile.coins >= cost;
    }

    @Override
    public void draw(Canvas c) {
        Draw.rrectGrad(c, 0, 0, vw, vh, 0, 0xFF5E6E7A, 0xFF34404A, 0);
        for (float x = 20; x < vw; x += 40) for (float y = 20; y < vh; y += 40) Draw.circle(c, x, y, 3, 0x33000000, 0);
        GarageCatalog.Vehicle v = g.content.garage.vehicles.get(vehicle);
        Map<String, String> eq = new LinkedHashMap<>(g.progress.equippedFor(vehicle));
        float cx = 280, cw = vw - 710;
        int num = g.profile.carNumbers.containsKey(vehicle) ? g.profile.carNumbers.get(vehicle) : 0;
        int stripe = g.profile.carStripes.containsKey(vehicle) ? g.profile.carStripes.get(vehicle) : 0;

        c.drawOval(new android.graphics.RectF(cx + 20, 360, cx + cw - 20, 424), Draw.fill(0xFF2B2B2B));
        CarArt.draw(c, g.content.garage, vehicle, eq, num, stripe, cx + 40, 180, cw - 80, time * 2, time);
        Ui.center(c, v.name, cx + cw / 2, 134, 42, 0xFFFFFFFF);
        Ui.center(c, v.nickname, cx + cw / 2, 168, 24, 0xFFDDE3E8);

        int[] gb = g.progress.gearboxFor(vehicle);
        List<String> layout = g.progress.chassisBlocksFor(vehicle);
        BrickVehicleModel now = new BrickVehicleModel(g.content.garage, vehicle, eq, layout, gb[0], gb[1]);
        BrickVehicleModel with = now;
        if (focus != null && g.progress.slotUnlocked(vehicle, slot)) {
            Map<String, String> trial = new LinkedHashMap<>(eq);
            trial.put(slot, focus.id);
            with = new BrickVehicleModel(g.content.garage, vehicle, trial, layout, gb[0], gb[1]);
        }
        float sy = 496;
        Ui.panel(c, cx, sy - 12, cx + cw, sy + 178, Pal.PANEL);
        Ui.statBar(c, "Speed", with.speed, with.speed - now.speed, cx + 26, sy, cw - 52);
        Ui.statBar(c, "Grip", with.grip, with.grip - now.grip, cx + 26, sy + 42, cw - 52);
        Ui.statBar(c, "Boost", with.boost, with.boost - now.boost, cx + 26, sy + 84, cw - 52);
        Ui.statBar(c, "Weight", with.weight, with.weight - now.weight, cx + 26, sy + 126, cw - 52);

        // right column (Parts / Chassis Lab / Gearbox)
        Ui.panel(c, vw - 420, 168, vw - 12, vh - 114, Pal.PANEL);
        if (benchMode == 0) {
            if (!g.progress.slotUnlocked(vehicle, slot)) {
                String req = unlockRepairName(vehicle, slot);
                Ui.wrap(c, "Locked! Opens with repair:\n" + req, vw - 400, 566, 370, 23, Pal.RED_BAD, Paint.Align.LEFT);
            } else if (focus != null) {
                String d = focus.blurb + "  " + statDeltaString(focus);
                if (!g.profile.ownedParts.contains(focus.id) && !focus.source.equals("shop"))
                    d = focus.source.equals("blueprint") ? "Earned by solving a Blueprint Puzzle." : "Earned by finishing a Gear Fix-It.";
                Ui.wrap(c, d, vw - 400, 574, 370, 21, 0xFF5A4A36, Paint.Align.LEFT);
            }
        } else if (benchMode == 1) {
            int usedBlocks = 0;
            for (String bid : layout) if (bid != null && !bid.isEmpty()) usedBlocks++;
            Ui.label(c, "Chassis Blocks (" + usedBlocks + " / 6)", vw - 400, 580, 23, Pal.INK, Paint.Align.LEFT);
            Ui.wrap(c, "Tap owned blocks to snap them on or off. Heavier builds grip Frost Ice better!", vw - 400, 610, 370, 19, 0xFF5A4A36, Paint.Align.LEFT);
        } else {
            Ui.label(c, "Drive Gear (from engine):", vw - 386, 238, 22, Pal.INK, Paint.Align.LEFT);
            Ui.label(c, "Wheel Gear (to axle):", vw - 386, 374, 22, Pal.INK, Paint.Align.LEFT);
            double ratio = gb[0] / (double) gb[1];
            String mode = ratio > 1.05 ? "High-Speed Overdrive!" : ratio < 0.95 ? "High-Torque Hill/Mud!" : "Balanced Drive";
            Ui.center(c, String.format(java.util.Locale.ROOT, "Ratio: %dT → %dT  (%.2f×)", gb[0], gb[1], ratio), vw - 216, 514, 24, Pal.TEAL);
            Ui.center(c, mode, vw - 216, 554, 23, Pal.GOLD_DARK);
            Ui.wrap(c, "Small→Big gives torque for hills & mud. Big→Small gives speed on straights & boosts!", vw - 394, 594, 358, 19, 0xFF5A4A36, Paint.Align.LEFT);
        }
        boolean overlay = pendingBuy != null || pendingBlock != null;
        if (!overlay) Ui2.topBar(c, g.profile.stars, g.profile.coins, vw - 434, vh - 96);
        drawButtons(c);
        if (pendingBuy != null) {
            c.drawRect(0, 0, vw, vh, Draw.fill(0x77000000));
            Ui2.ledger(c, pendingBuy.name + " (" + pendingBuy.price + " coins)", statDeltaString(pendingBuy),
                    g.profile.coins, pendingBuy.price, vw / 2 - 440, vh - 444, 880);
            buy.draw(c);
            cancel.draw(c);
        } else if (pendingBlock != null) {
            c.drawRect(0, 0, vw, vh, Draw.fill(0x77000000));
            String note = (delta("Spd", pendingBlock.speed) + delta("Grp", pendingBlock.grip) + delta("Bst", pendingBlock.boost) + delta("Wgt", pendingBlock.weight)).trim();
            Ui2.ledger(c, pendingBlock.name + " (" + pendingBlock.price + " coins)", note,
                    g.profile.coins, pendingBlock.price, vw / 2 - 440, vh - 444, 880);
            buy.draw(c);
            cancel.draw(c);
        }
    }

    private String unlockRepairName(String veh, String targetSlot) {
        for (GarageCatalog.Bay bay : g.content.garage.bays) {
            if (!bay.vehicle.equals(veh)) continue;
            for (GarageCatalog.Repair r : bay.repairs) {
                if (r.unlocksSlot.contains(targetSlot)) return "\"" + r.name + "\" (" + bay.name + ")";
            }
        }
        return "a garage repair";
    }

    private static String statDeltaString(GarageCatalog.Part p) {
        return (delta("Speed", p.speed) + delta("Grip", p.grip) + delta("Boost", p.boost)).trim();
    }

    private static String delta(String n, int d) {
        return d == 0 ? "" : n + (d > 0 ? " +" : " ") + d + "  ";
    }

    @Override
    public boolean onDown(float x, float y) {
        if (pendingBuy != null || pendingBlock != null) {
            if (buy.hit(x, y) || cancel.hit(x, y)) return super.onDown(x, y);
            return true;
        }
        return super.onDown(x, y);
    }
}
