package com.brickyard.engine.cars;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * A modular brick vehicle: base stats + snapped parts + optional Brick Chassis Lab blocks +
 * 2-gear transmission ratio (driveTeeth / wheelTeeth).
 *
 * Stats are shown as 1-10 bars (Speed, Grip, Boost, Weight) and drive deterministic Test Track,
 * Custom Track, and Championship Cup runs across 7 segment types:
 * straight, ramp, mud, hill, ice, boost, loop!
 */
public final class BrickVehicleModel {
    public final GarageCatalog.Vehicle vehicle;
    public final int speed, grip, boost, weight;
    public final int driveTeeth, wheelTeeth;
    public final double gearRatio; // driveTeeth / wheelTeeth (>1 = speed overdrive, <1 = hill/mud torque)

    public BrickVehicleModel(GarageCatalog catalog, String vehicleId, Map<String, String> equipped) {
        this(catalog, vehicleId, equipped, null, 16, 16);
    }

    public BrickVehicleModel(GarageCatalog catalog, String vehicleId, Map<String, String> equipped,
                             List<String> chassisBlockIds, int driveTeeth, int wheelTeeth) {
        this.vehicle = catalog.vehicles.get(vehicleId);
        if (vehicle == null) throw new IllegalArgumentException("unknown vehicle " + vehicleId);
        int s = vehicle.speed, g = vehicle.grip, b = vehicle.boost, w = vehicle.weight;
        if (equipped != null) for (String partId : equipped.values()) {
            GarageCatalog.Part p = catalog.parts.get(partId);
            if (p == null) continue;
            s += p.speed;
            g += p.grip;
            b += p.boost;
        }
        if (chassisBlockIds != null) for (String bid : chassisBlockIds) {
            if (bid == null || bid.isEmpty()) continue;
            GarageCatalog.ChassisBlock cb = catalog.chassisBlocks.get(bid);
            if (cb == null) continue;
            s += cb.speed;
            g += cb.grip;
            b += cb.boost;
            w += cb.weight;
        }
        this.speed = clamp(s);
        this.grip = clamp(g);
        this.boost = clamp(b);
        this.weight = clamp(w);
        this.driveTeeth = validTeeth(driveTeeth);
        this.wheelTeeth = validTeeth(wheelTeeth);
        this.gearRatio = this.driveTeeth / (double) this.wheelTeeth;
    }

    public BrickVehicleModel(GarageCatalog.Vehicle v, int speed, int grip, int boost) {
        this(v, speed, grip, boost, v != null ? v.weight : 5, 16, 16);
    }

    public BrickVehicleModel(GarageCatalog.Vehicle v, int speed, int grip, int boost, int weight, int driveTeeth, int wheelTeeth) {
        this.vehicle = v;
        this.speed = clamp(speed);
        this.grip = clamp(grip);
        this.boost = clamp(boost);
        this.weight = clamp(weight);
        this.driveTeeth = validTeeth(driveTeeth);
        this.wheelTeeth = validTeeth(wheelTeeth);
        this.gearRatio = this.driveTeeth / (double) this.wheelTeeth;
    }

    private static int validTeeth(int t) {
        return (t == 8 || t == 16 || t == 24) ? t : 16;
    }

    private static int clamp(int x) {
        return Math.max(1, Math.min(10, x));
    }

    // ------------------------------------------------------------------ Test Track

    public static final int NO_MEDAL = 0, BRONZE = 1, SILVER = 2, GOLD = 3;

    public static final class Run {
        public double totalSeconds;              // rounded to 0.1 s, as shown to him
        public final List<double[]> segments = new ArrayList<>(); // {start metres, length, seconds, speed m/s}
        public final List<float[]> keyframes = new ArrayList<>(); // {t, x metres, y metres, angle degrees}
        public int medal;
        public double topSpeed;                  // m/s, for the results card
    }

    /** Segment speed in metres per second from stats, weight, and gearbox ratio. */
    public double segmentSpeed(String type) {
        double logR = Math.log(gearRatio) / Math.log(2.0); // -1.58..+1.58
        double highGearMult = Math.max(0.76, Math.min(1.26, 1.0 + 0.13 * logR));
        double lowGearMult = Math.max(0.75, Math.min(1.28, 1.0 - 0.15 * logR));
        double lightBonus = (5 - weight) * 0.25; // light cars accelerate slightly quicker on flats/ramps
        switch (type) {
            case "ramp":
                return Math.max(4.0, (5.0 + 1.6 * speed + 0.8 * boost + lightBonus) * (0.5 + 0.5 * highGearMult));
            case "mud":
                return Math.max(3.0, (2.5 + 1.5 * grip + 0.2 * speed) * lowGearMult);
            case "hill":
                return Math.max(3.0, (2.5 + 1.2 * boost + 0.6 * grip) * lowGearMult);
            case "ice":
                // Heavy + grippy vehicles track straight on ice; light slippery cars lose time sliding!
                return Math.max(3.0, 2.8 + 1.45 * grip + 0.42 * weight);
            case "boost":
                return Math.max(8.0, (9.0 + 2.2 * boost + 1.6 * speed + lightBonus) * highGearMult);
            case "loop":
                return Math.max(4.5, (5.0 + 1.5 * speed + 1.3 * boost) * highGearMult);
            default:
                return Math.max(5.0, (6.0 + 2.4 * speed + 0.3 * boost + lightBonus) * highGearMult);
        }
    }

    public Run run(GarageCatalog.Track track) {
        Run run = new Run();
        double x = 0, t = 0, base = 0;
        for (GarageCatalog.Segment seg : track.segments) {
            double v = segmentSpeed(seg.type);
            double dt = seg.length / v;
            run.segments.add(new double[]{x, seg.length, dt, v});
            run.topSpeed = Math.max(run.topSpeed, v);
            int steps = Math.max(2, (int) Math.ceil(dt / 0.04));
            if (seg.type.equals("loop")) {
                // Smooth 360-degree vertical stunt loop inside this segment!
                double rLoop = 3.8;
                double cx = x + seg.length * 0.5;
                steps = Math.max(24, steps);
                for (int k = 0; k < steps; k++) {
                    double f = k / (double) steps;
                    double px, py, ang;
                    if (f < 0.18) {
                        double u = f / 0.18;
                        px = x + u * (seg.length * 0.5);
                        py = base;
                        ang = 0;
                    } else if (f <= 0.82) {
                        double u = (f - 0.18) / 0.64;
                        double theta = -Math.PI / 2.0 + u * Math.PI * 2.0; // bottom -> right -> top -> left -> bottom
                        px = cx + Math.cos(theta) * rLoop;
                        py = base + rLoop + Math.sin(theta) * rLoop;
                        ang = -360.0 * u; // smooth full rotation upside-down at the top
                    } else {
                        double u = (f - 0.82) / 0.18;
                        px = cx + u * (seg.length * 0.5);
                        py = base;
                        ang = 0;
                    }
                    run.keyframes.add(new float[]{(float) (t + f * dt), (float) px, (float) py, (float) ang});
                }
            } else {
                for (int k = 0; k < steps; k++) {
                    double f = k / (double) steps;
                    double px = x + f * seg.length, py = base, ang = 0;
                    if (seg.type.equals("ramp")) {
                        if (f < 0.6) { py = base + 2.0 * (f / 0.6); ang = -18; }
                        else {
                            double u = (f - 0.6) / 0.4;
                            double peak = 1.0 + 0.15 * boost;
                            py = base + 2.0 * (1 - u) + 4 * peak * u * (1 - u);
                            ang = -18 + 36 * u;
                        }
                    } else if (seg.type.equals("hill")) {
                        py = base + 6.0 * f;
                        ang = -20;
                    } else if (seg.type.equals("mud")) {
                        py = base - 0.15 * Math.abs(Math.sin(f * 40));
                    } else if (seg.type.equals("ice")) {
                        ang = Math.sin(f * 16) * Math.max(2.0, 12.0 - grip); // visible skid wobble if low grip!
                    }
                    run.keyframes.add(new float[]{(float) (t + f * dt), (float) px, (float) py, (float) ang});
                }
            }
            x += seg.length;
            t += dt;
            if (seg.type.equals("hill")) base += 6.0;
        }
        run.keyframes.add(new float[]{(float) t, (float) x, (float) base, 0});
        run.totalSeconds = Math.round(t * 10) / 10.0;
        run.medal = run.totalSeconds <= track.gold ? GOLD : run.totalSeconds <= track.silver ? SILVER
                : run.totalSeconds <= track.bronze ? BRONZE : NO_MEDAL;
        return run;
    }

    /** Auto-computes balanced Gold/Silver/Bronze par times for any player-built custom track. */
    public static GarageCatalog.Track buildCustomTrack(String id, String name, List<GarageCatalog.Segment> segs, GarageCatalog cat) {
        GarageCatalog.Track tr = new GarageCatalog.Track();
        tr.id = id;
        tr.name = name;
        tr.vehicle = "comet";
        tr.segments.addAll(segs);
        // Estimate par times from an average car vs. a strong tuned car
        double avg = new BrickVehicleModel(cat.vehicles.get("comet"), 5, 5, 5, 5, 16, 16).run(tr).totalSeconds;
        double fast = new BrickVehicleModel(cat.vehicles.get("comet"), 9, 8, 9, 6, 16, 16).run(tr).totalSeconds;
        tr.gold = Math.round(Math.max(1.0, fast + 0.2) * 10) / 10.0;
        tr.silver = Math.round((tr.gold + (avg - tr.gold) * 0.5) * 10) / 10.0;
        tr.bronze = Math.round((avg + 1.5) * 10) / 10.0;
        return tr;
    }
}
