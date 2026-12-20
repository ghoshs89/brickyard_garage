package com.brickyard.engine.profile;

import com.brickyard.engine.util.Json;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Everything that is saved: stars, coins, wins, repairs, décor, brick parts, tools, medals, settings,
 * and the in-progress board. Serialised as one JSON file written atomically by the app.
 */
public final class Profile {
    public static final int VERSION = 2;

    public static final class CustomTrack {
        public String name = "My Track";
        public final List<String> segments = new ArrayList<>(); // segment types (length comes from catalog)
    }

    public int stars;              // unspent
    public int starsEarned;        // lifetime, equals the number of distinct story levels won
    public int coins;
    public final Set<String> won = new LinkedHashSet<>();            // story levels, blueprints, gear puzzles
    public final Map<String, Double> best = new LinkedHashMap<>();   // best goal progress 0..1 per level
    public final Map<String, Integer> attempts = new LinkedHashMap<>();
    public final Set<String> repairs = new LinkedHashSet<>();
    public final Set<String> ownedDesigns = new LinkedHashSet<>();
    public final Map<String, String> fixtureChoice = new LinkedHashMap<>(); // fixture -> design
    public final Set<String> ownedParts = new LinkedHashSet<>();
    public final Map<String, Map<String, String>> equipped = new LinkedHashMap<>(); // vehicle -> slot -> part
    public final Map<String, Integer> medals = new LinkedHashMap<>(); // "vehicle|track" -> best medal
    public final Map<String, Double> bestTimes = new LinkedHashMap<>();
    public int[] tools = new int[3];
    public final Set<String> seen = new LinkedHashSet<>(); // tutorials and story scenes already shown
    public int trackDayRound;      // endless mode: next generated round
    public int trackDayBest;
    public final Map<String, Integer> carNumbers = new LinkedHashMap<>();  // vehicle -> 0..99 racing number
    public final Map<String, Integer> carStripes = new LinkedHashMap<>();  // vehicle -> 0 none, 1 racing, 2 checkered, 3 lightning
    public final Map<String, Map<String, String>> ghostBuilds = new LinkedHashMap<>(); // "vehicle|track" -> previous equipped map
    public boolean mixParts;       // Cross-Fit Brick Mix: allow snapping owned parts across cars
    public boolean fastAnim;       // 1.6x fast animation mode for brisk retries
    public final Set<String> ownedChassisBlocks = new LinkedHashSet<>();
    public final Map<String, List<String>> chassisLayout = new LinkedHashMap<>(); // vehicle -> 6 slot block IDs
    public final Map<String, int[]> carGearbox = new LinkedHashMap<>();           // vehicle -> {driveTeeth, wheelTeeth}
    public final Set<String> ownedTrackPieces = new LinkedHashSet<>();
    public final List<CustomTrack> customTracks = new ArrayList<>();
    public final Map<String, Integer> cupTrophies = new LinkedHashMap<>();        // cupId -> best place (1=Gold, 2=Silver, 3=Bronze)

    // settings
    public boolean sound = true, music = true;
    public String playerName = "Player";
    public String partnerName = "Grandma";
    public String pin = "";        // parent PIN, set on first visit to Parent Settings
    public String closingTime = "OFF"; // OFF, MIN20, MIN30, LEVELS5
    public long closedUntilDay = -1;   // "Shop Closing Time": closed until this local day number
    public long sessionDay = -1;       // persisted daily session tracker for Shop Closing Time
    public long sessionMillis;
    public int sessionLevels;
    public boolean debugUnlock;        // parent testing: every level and puzzle open

    // in-progress board (saved after every settled move)
    public Map<String, Object> inProgress; // {level, together, turnPlayer, board}

    public Map<String, Object> toJson() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("version", (long) VERSION);
        m.put("stars", (long) stars);
        m.put("starsEarned", (long) starsEarned);
        m.put("coins", (long) coins);
        m.put("won", new ArrayList<Object>(won));
        m.put("best", new LinkedHashMap<String, Object>(best));
        m.put("attempts", new LinkedHashMap<String, Object>(attempts));
        m.put("repairs", new ArrayList<Object>(repairs));
        m.put("ownedDesigns", new ArrayList<Object>(ownedDesigns));
        m.put("fixtureChoice", new LinkedHashMap<String, Object>(fixtureChoice));
        m.put("ownedParts", new ArrayList<Object>(ownedParts));
        Map<String, Object> eq = new LinkedHashMap<>();
        for (Map.Entry<String, Map<String, String>> e : equipped.entrySet()) eq.put(e.getKey(), new LinkedHashMap<String, Object>(e.getValue()));
        m.put("equipped", eq);
        m.put("medals", new LinkedHashMap<String, Object>(medals));
        m.put("bestTimes", new LinkedHashMap<String, Object>(bestTimes));
        List<Object> t = new ArrayList<>();
        for (int x : tools) t.add((long) x);
        m.put("tools", t);
        m.put("seen", new ArrayList<Object>(seen));
        m.put("trackDayRound", (long) trackDayRound);
        m.put("trackDayBest", (long) trackDayBest);
        m.put("carNumbers", new LinkedHashMap<String, Object>(carNumbers));
        m.put("carStripes", new LinkedHashMap<String, Object>(carStripes));
        Map<String, Object> gb = new LinkedHashMap<>();
        for (Map.Entry<String, Map<String, String>> e : ghostBuilds.entrySet()) gb.put(e.getKey(), new LinkedHashMap<String, Object>(e.getValue()));
        m.put("ghostBuilds", gb);
        m.put("mixParts", mixParts);
        m.put("fastAnim", fastAnim);
        m.put("ownedChassisBlocks", new ArrayList<Object>(ownedChassisBlocks));
        Map<String, Object> cl = new LinkedHashMap<>();
        for (Map.Entry<String, List<String>> e : chassisLayout.entrySet()) cl.put(e.getKey(), new ArrayList<Object>(e.getValue()));
        m.put("chassisLayout", cl);
        Map<String, Object> gb2 = new LinkedHashMap<>();
        for (Map.Entry<String, int[]> e : carGearbox.entrySet()) {
            List<Object> pair = new ArrayList<>();
            pair.add((long) e.getValue()[0]);
            pair.add((long) e.getValue()[1]);
            gb2.put(e.getKey(), pair);
        }
        m.put("carGearbox", gb2);
        m.put("ownedTrackPieces", new ArrayList<Object>(ownedTrackPieces));
        List<Object> ctList = new ArrayList<>();
        for (CustomTrack ct : customTracks) {
            Map<String, Object> cm = new LinkedHashMap<>();
            cm.put("name", ct.name);
            cm.put("segments", new ArrayList<Object>(ct.segments));
            ctList.add(cm);
        }
        m.put("customTracks", ctList);
        m.put("cupTrophies", new LinkedHashMap<String, Object>(cupTrophies));
        m.put("sound", sound);
        m.put("music", music);
        m.put("playerName", playerName);
        m.put("partnerName", partnerName);
        m.put("pin", pin);
        m.put("closingTime", closingTime);
        m.put("closedUntilDay", closedUntilDay);
        m.put("sessionDay", sessionDay);
        m.put("sessionMillis", sessionMillis);
        m.put("sessionLevels", (long) sessionLevels);
        m.put("debugUnlock", debugUnlock);
        m.put("inProgress", inProgress);
        return m;
    }

    @SuppressWarnings("unchecked")
    public static Profile fromJson(Map<String, Object> m) {
        Profile p = new Profile();
        p.stars = Json.getInt(m, "stars", 0);
        p.starsEarned = Json.getInt(m, "starsEarned", 0);
        p.coins = Json.getInt(m, "coins", 0);
        for (Object o : Json.getList(m, "won")) p.won.add((String) o);
        for (Map.Entry<String, Object> e : Json.getMap(m, "best").entrySet()) p.best.put(e.getKey(), ((Number) e.getValue()).doubleValue());
        for (Map.Entry<String, Object> e : Json.getMap(m, "attempts").entrySet()) p.attempts.put(e.getKey(), ((Number) e.getValue()).intValue());
        for (Object o : Json.getList(m, "repairs")) p.repairs.add((String) o);
        for (Object o : Json.getList(m, "ownedDesigns")) p.ownedDesigns.add((String) o);
        for (Map.Entry<String, Object> e : Json.getMap(m, "fixtureChoice").entrySet()) p.fixtureChoice.put(e.getKey(), (String) e.getValue());
        for (Object o : Json.getList(m, "ownedParts")) p.ownedParts.add((String) o);
        for (Map.Entry<String, Object> e : Json.getMap(m, "equipped").entrySet()) {
            Map<String, String> slots = new LinkedHashMap<>();
            for (Map.Entry<String, Object> s : ((Map<String, Object>) e.getValue()).entrySet()) slots.put(s.getKey(), (String) s.getValue());
            p.equipped.put(e.getKey(), slots);
        }
        for (Map.Entry<String, Object> e : Json.getMap(m, "medals").entrySet()) p.medals.put(e.getKey(), ((Number) e.getValue()).intValue());
        for (Map.Entry<String, Object> e : Json.getMap(m, "bestTimes").entrySet()) p.bestTimes.put(e.getKey(), ((Number) e.getValue()).doubleValue());
        List<Object> t = Json.getList(m, "tools");
        for (int k = 0; k < 3 && k < t.size(); k++) p.tools[k] = ((Number) t.get(k)).intValue();
        for (Object o : Json.getList(m, "seen")) p.seen.add((String) o);
        p.trackDayRound = Json.getInt(m, "trackDayRound", 0);
        p.trackDayBest = Json.getInt(m, "trackDayBest", 0);
        for (Map.Entry<String, Object> e : Json.getMap(m, "carNumbers").entrySet()) p.carNumbers.put(e.getKey(), ((Number) e.getValue()).intValue());
        for (Map.Entry<String, Object> e : Json.getMap(m, "carStripes").entrySet()) p.carStripes.put(e.getKey(), ((Number) e.getValue()).intValue());
        for (Map.Entry<String, Object> e : Json.getMap(m, "ghostBuilds").entrySet()) {
            Map<String, String> slots = new LinkedHashMap<>();
            for (Map.Entry<String, Object> s : ((Map<String, Object>) e.getValue()).entrySet()) slots.put(s.getKey(), (String) s.getValue());
            p.ghostBuilds.put(e.getKey(), slots);
        }
        p.mixParts = Json.getBool(m, "mixParts", false);
        p.fastAnim = Json.getBool(m, "fastAnim", false);
        for (Object o : Json.getList(m, "ownedChassisBlocks")) p.ownedChassisBlocks.add((String) o);
        for (Map.Entry<String, Object> e : Json.getMap(m, "chassisLayout").entrySet()) {
            List<String> list = new ArrayList<>();
            for (Object item : (List<Object>) e.getValue()) list.add(item == null ? "" : (String) item);
            p.chassisLayout.put(e.getKey(), list);
        }
        for (Map.Entry<String, Object> e : Json.getMap(m, "carGearbox").entrySet()) {
            List<Object> pair = (List<Object>) e.getValue();
            if (pair.size() >= 2) p.carGearbox.put(e.getKey(), new int[]{((Number) pair.get(0)).intValue(), ((Number) pair.get(1)).intValue()});
        }
        for (Object o : Json.getList(m, "ownedTrackPieces")) p.ownedTrackPieces.add((String) o);
        for (Object o : Json.getList(m, "customTracks")) {
            Map<String, Object> cm = (Map<String, Object>) o;
            CustomTrack ct = new CustomTrack();
            ct.name = Json.getString(cm, "name", "My Track");
            for (Object so : Json.getList(cm, "segments")) ct.segments.add((String) so);
            if (!ct.segments.isEmpty()) p.customTracks.add(ct);
        }
        for (Map.Entry<String, Object> e : Json.getMap(m, "cupTrophies").entrySet()) p.cupTrophies.put(e.getKey(), ((Number) e.getValue()).intValue());
        p.sound = Json.getBool(m, "sound", true);
        p.music = Json.getBool(m, "music", true);
        p.playerName = Json.getString(m, "playerName", "Player");
        p.partnerName = Json.getString(m, "partnerName", "Grandma");
        p.pin = Json.getString(m, "pin", "");
        p.closingTime = Json.getString(m, "closingTime", "OFF");
        p.closedUntilDay = Json.getLong(m, "closedUntilDay", -1);
        p.sessionDay = Json.getLong(m, "sessionDay", -1);
        p.sessionMillis = Json.getLong(m, "sessionMillis", 0);
        p.sessionLevels = Json.getInt(m, "sessionLevels", 0);
        p.debugUnlock = Json.getBool(m, "debugUnlock", false);
        Object ip = m.get("inProgress");
        p.inProgress = ip instanceof Map ? (Map<String, Object>) ip : null;
        return p;
    }
}
