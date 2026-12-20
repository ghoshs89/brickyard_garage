package com.brickyard.engine;

import com.brickyard.engine.cars.BrickVehicleModel;
import com.brickyard.engine.cars.GarageCatalog;
import com.brickyard.engine.contraptions.ContraptionPuzzle;
import com.brickyard.engine.contraptions.ContraptionSimulator;
import com.brickyard.engine.gears.GearPuzzle;
import com.brickyard.engine.gears.GearTrainSimulator;
import com.brickyard.engine.model.Board;
import com.brickyard.engine.model.Kinds;
import com.brickyard.engine.profile.Profile;
import com.brickyard.engine.rules.Action;
import com.brickyard.engine.rules.BlueprintHint;
import com.brickyard.engine.rules.Step;
import com.brickyard.engine.rules.TurnEngine;
import com.brickyard.engine.rules.TurnResult;
import com.brickyard.engine.util.Json;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.brickyard.engine.T.*;
import static org.junit.jupiter.api.Assertions.*;

class V2EngineTest {

    @Test
    void frostIceCracksFromBothDirectAndAdjacentMatches() {
        String[] ov = new String[8];
        for (int r = 0; r < 8; r++) ov[r] = "........";
        ov[3] = "i......."; // directly in the 4-in-a-row match
        ov[2] = ".j......"; // 2-layer ice adjacent to row 3
        Board b = new LB(MatchAndPowerTest.fourInRow()).overlay(ov).goal("ICE", null, -1).board();
        assertEquals(2, b.countIce());
        TurnResult r = TurnEngine.play(b, Action.swap(idx(4, 2), idx(3, 2)), true);
        Step pop = first(r, Step.Type.MATCH_POP);
        assertTrue(pop.iceHit);
        assertEquals(0, pop.after.ice[idx(3, 0)], "direct match cracks 1-layer ice");
        assertEquals(1, pop.after.ice[idx(2, 1)], "adjacent match cracks 2-layer ice to 1");
    }

    @Test
    void magnetCoilTakesTwoHitsAndZapsFourNeighbors() {
        String[] L = set(MatchAndPowerTest.fourInRow(), 2, 1, 'm');
        Board b = new LB(L).goal("MAGNET", null, 1).board();
        assertEquals(Kinds.MAGNET, b.entity[idx(2, 1)]);
        assertEquals(2, b.layers[idx(2, 1)]);

        // First adjacent match reduces Magnet Coil from 2 to 1
        TurnResult r1 = TurnEngine.play(b, Action.swap(idx(4, 2), idx(3, 2)), true);
        Step pop1 = first(r1, Step.Type.MATCH_POP);
        assertEquals(Kinds.MAGNET, pop1.after.entity[idx(2, 1)]);
        assertEquals(1, pop1.after.layers[idx(2, 1)]);
        if (b.entity[idx(2, 1)] == Kinds.MAGNET) {
            assertEquals(1, b.layers[idx(2, 1)]);
            assertNotEquals(TurnResult.Status.WON, r1.status);
            // Second hit via Wrench triggers MAGNET_ZAP and completes the goal
            b.tools[Kinds.TOOL_WRENCH] = 1;
            TurnResult r2 = TurnEngine.play(b, Action.tool(Kinds.TOOL_WRENCH, idx(2, 1), -1), true);
            assertNotNull(first(r2, Step.Type.MAGNET_ZAP));
            assertEquals(TurnResult.Status.WON, r2.status);
        } else {
            // A follow-up cascade finished the coil on the same turn; zap must have fired!
            assertNotNull(first(r1, Step.Type.MAGNET_ZAP));
            assertEquals(TurnResult.Status.WON, r1.status);
        }
    }

    @Test
    void blueprintProgressiveHintsReturnThreeDistinctTiers() {
        Board b = new LB(MatchAndPowerTest.fourInRow()).put("kind", "BLUEPRINT").put("moves", 1L).put("exactMoves", 1L)
                .goal("COLOR", "RED", 4).board();
        BlueprintHint.Clue c1 = BlueprintHint.clue(b, 1);
        BlueprintHint.Clue c2 = BlueprintHint.clue(b, 2);
        BlueprintHint.Clue c3 = BlueprintHint.clue(b, 3);
        assertFalse(c1.deadEnd);
        assertNull(c1.action);
        assertEquals(-1, c1.focusCell);
        assertTrue(c2.focusCell >= 0);
        assertNull(c2.action);
        assertNotNull(c3.action);
        assertEquals(TurnResult.Status.WON, TurnEngine.play(b.copy(), c3.action, false).status);
    }

    @Test
    void compoundStackedGearsMultiplyRatioToNineX() {
        // Motor 24T(layer 0) at (3,5) -> 8T(layer 0) at (7,5) [x3 CCW]
        // Stacked coaxially: 24T(layer 1) at (7,5) [x3 CCW] -> 8T(layer 1) at (11,5) [x9 CW!]
        List<GearTrainSimulator.Gear> gears = Arrays.asList(
                new GearTrainSimulator.Gear(3, 5, 24, 0, 0),
                new GearTrainSimulator.Gear(7, 5, 8, 0, 0),
                new GearTrainSimulator.Gear(7, 5, 24, 1, 0),
                new GearTrainSimulator.Gear(11, 5, 8, 1, 0)
        );
        GearTrainSimulator.Result r = GearTrainSimulator.simulate(gears, Collections.<GearTrainSimulator.Belt>emptyList(), 0);
        assertFalse(r.jammed);
        assertEquals(GearTrainSimulator.CW, r.direction[3]);
        assertEquals(9.0, r.speed[3], 1e-6);
    }

    @Test
    void oneWayRatchetLocksWhenDrivenWrongWay() {
        List<GearTrainSimulator.Gear> gears = Arrays.asList(
                new GearTrainSimulator.Gear(3, 5, 16, 0, 0),           // CW
                new GearTrainSimulator.Gear(7, 5, 16, 0, GearTrainSimulator.CW) // driven CCW -> MUST LOCK!
        );
        GearTrainSimulator.Result r = GearTrainSimulator.simulate(gears, Collections.<GearTrainSimulator.Belt>emptyList(), 0);
        assertTrue(r.jammed);
        assertEquals("ratchet", r.jamReason);
    }

    @Test
    void gearboxRatioTradesTopSpeedForHillTorqueAndLoopRotates360() {
        GarageCatalog.Vehicle v = new GarageCatalog.Vehicle();
        v.id = "t"; v.speed = 5; v.grip = 5; v.boost = 5; v.weight = 5;
        BrickVehicleModel overdrive = new BrickVehicleModel(v, 5, 5, 5, 5, 24, 8);
        BrickVehicleModel torque = new BrickVehicleModel(v, 5, 5, 5, 5, 8, 24);
        assertTrue(overdrive.segmentSpeed("straight") > torque.segmentSpeed("straight"));
        assertTrue(torque.segmentSpeed("hill") > overdrive.segmentSpeed("hill"));
        assertTrue(torque.segmentSpeed("mud") > overdrive.segmentSpeed("mud"));

        GarageCatalog.Track loopTrack = new GarageCatalog.Track();
        loopTrack.id = "loop"; loopTrack.name = "Loop";
        GarageCatalog.Segment seg = new GarageCatalog.Segment();
        seg.type = "loop"; seg.length = 36;
        loopTrack.segments.add(seg);
        loopTrack.gold = 2; loopTrack.silver = 5; loopTrack.bronze = 12;
        BrickVehicleModel.Run run = overdrive.run(loopTrack);
        boolean sawUpsideDown = false;
        for (float[] kf : run.keyframes) if (kf[3] < -150f && kf[3] > -210f) sawUpsideDown = true;
        assertTrue(sawUpsideDown, "loop trajectory must rotate car upside down at apex");
    }

    @Test
    void contraptionHeavyBallTriggersPressurePlateToOpenGate() {
        String json = "{"
                + "\"id\":\"c-test\",\"grid\":["
                + "\"#H.#S#\","
                + "\"#P.#P#\","
                + "\"#1.#a#\","
                + "\"#B.#B#\""
                + "],\"witnessPins\":[7,10],\"witnessSwitches\":[]}";
        ContraptionPuzzle p = ContraptionPuzzle.parse(json);
        // Pulling only the right pin (10) leaves gate 'a' closed -> stuck
        ContraptionSimulator.Result stuck = ContraptionSimulator.simulate(p, new HashSet<Integer>(Collections.singletonList(10)), Collections.<Integer>emptySet());
        assertEquals(ContraptionSimulator.Status.STUCK, stuck.status);
        // Pulling both pins lets heavy ball hit plate '1' -> opens gate 'a' -> both reach bucket!
        ContraptionSimulator.Result win = ContraptionSimulator.simulate(p, new HashSet<Integer>(Arrays.asList(7, 10)), Collections.<Integer>emptySet());
        assertEquals(ContraptionSimulator.Status.WIN, win.status);
        assertEquals(2, win.collected);
    }

    @Test
    void profileV1SaveMigratesCleanlyToV2() {
        String v1 = "{\"version\":1,\"stars\":3,\"coins\":120,\"won\":[\"b1-01\"],\"repairs\":[\"b1-r1\"],\"playerName\":\"Builder\",\"partnerName\":\"Grandma\"}";
        Profile p = Profile.fromJson(Json.parseObject(v1));
        assertEquals(3, p.stars);
        assertEquals(120, p.coins);
        assertTrue(p.won.contains("b1-01"));
        assertFalse(p.fastAnim);
        assertTrue(p.customTracks.isEmpty());
        assertTrue(p.cupTrophies.isEmpty());
        // Round-trip as v2
        String v2 = Json.write(p.toJson());
        Profile p2 = Profile.fromJson(Json.parseObject(v2));
        assertEquals(120, p2.coins);
    }
}
