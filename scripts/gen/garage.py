"""Generates content/garage.json. Edit this script, not the JSON (same rule as AALOPP generators)."""
import json, os

def fixture(fid, name, repair, designs):
    return {"id": fid, "name": name, "repair": repair,
            "designs": [{"id": f"{fid}-{i}", "name": n, "price": p} for i, (n, p) in enumerate(designs)]}

bays = [
  {"id": "bay1", "name": "Classic Pit Bay", "vehicle": "comet",
   "intro": "Grandpa Bo's old pit bay. Dusty, quiet, and full of good ideas.",
   "outro": "The Comet sits on the lift, gleaming. Bay 1 is back in business!",
   "repairs": [
     {"id": "b1-r1", "name": "Sweep out the pit bay", "stars": 1, "unlocksSlot": "CHASSIS,WHEELS",
      "desc": "Clear the dust and roll the Comet's chassis onto the lift.",
      "story": "Under the dust sheet: a brick rally chassis. Bo smiles. \"I started her in '78. Never finished.\""},
     {"id": "b1-r2", "name": "Fix the hydraulic lift", "stars": 2, "unlocksSlot": "ENGINE",
      "desc": "Get the lift pumping so we can fit an engine.",
      "story": "Juno wants to bash the pump. Bo listens to it first. \"Hear that hiss? A loose valve, not a broken pump.\""},
     {"id": "b1-r3", "name": "Rebuild the paint booth", "stars": 3, "unlocksSlot": "COLOR",
      "desc": "A clean booth means a clean coat of bricks.",
      "story": "Sprocket trots past with a golden 2x4 brick in his mouth. Again."},
     {"id": "b1-r4", "name": "Hang the tool wall", "stars": 4, "unlocksSlot": "AERO",
      "desc": "Every tool in its place, every spoiler within reach.",
      "story": "\"Measure twice, snap once,\" says Bo. Juno groans, then measures twice."},
     {"id": "b1-r5", "name": "Raise the bay door and light the sign", "stars": 5, "unlocksSlot": "UTILITY",
      "desc": "Open the big door and switch on the neon BRICKYARD sign.",
      "story": "The sign flickers on. People across the street stop and look."}],
   "fixtures": [
     fixture("b1-floor", "Floor", "b1-r1", [("Oil-Stained Concrete", 0), ("Checkered Tiles", 20), ("Studded Baseplate Floor", 40)]),
     fixture("b1-bench", "Workbench", "b1-r2", [("Old Oak Bench", 0), ("Red Steel Bench", 22), ("Brick-Built Bench", 45)]),
     fixture("b1-wall", "Tool Wall", "b1-r4", [("Pegboard", 0), ("Rolling Tool Chest", 22), ("Magnet Rail", 45)])]},
  {"id": "bay2", "name": "Off-Road & Rescue Rig Bay", "vehicle": "trailblazer",
   "intro": "The heavy bay. Mud on the floor, a crane in the roof, and a big job ahead.",
   "outro": "The Trailblazer rumbles off the ramp, ready for any hill.",
   "repairs": [
     {"id": "b2-r1", "name": "Dig out the heavy bay", "stars": 1, "unlocksSlot": "CHASSIS,WHEELS",
      "desc": "Shovel the mud and find the crawler chassis.",
      "story": "Bo tells a long story about a rally in the rain. Juno almost leaves. Then he says: \"...so we let the tyres down a little for grip.\""},
     {"id": "b2-r2", "name": "Restart the winch crane", "stars": 2, "unlocksSlot": "ENGINE",
      "desc": "Lift a big engine into the Trailblazer.",
      "story": "The crane hook is stuck. Sprocket is sitting on the lever. Of course."},
     {"id": "b2-r3", "name": "Repaint the rescue stripes", "stars": 3, "unlocksSlot": "COLOR",
      "desc": "Bright stripes so everyone can see the rescue rig.",
      "story": "Juno paints fast. Bo paints slow. Bo's stripes are straighter. Juno notices."},
     {"id": "b2-r4", "name": "Patch the roof skylights", "stars": 4, "unlocksSlot": "AERO",
      "desc": "Let the light in and keep the rain out.",
      "story": "\"Some jobs you can't rush,\" says Bo, holding the ladder. \"Glass is one of them.\""},
     {"id": "b2-r5", "name": "Fire up the floodlight tower", "stars": 5, "unlocksSlot": "UTILITY",
      "desc": "Light the yard for night rescues.",
      "story": "The floodlights snap on. The whole yard glows like a stadium."}],
   "fixtures": [
     fixture("b2-lift", "Vehicle Lift", "b2-r1", [("Two-Post Lift", 0), ("Scissor Lift", 22), ("Rescue Ramp", 50)]),
     fixture("b2-crane", "Crane", "b2-r2", [("Hand Winch", 0), ("Yellow Gantry", 24), ("Brick Crane", 50)]),
     fixture("b2-shelves", "Parts Shelves", "b2-r4", [("Wooden Crates", 0), ("Wire Racks", 20), ("Stacked Brick Bins", 45)])]},
  {"id": "bay3", "name": "Aero Prototype Lab", "vehicle": "apex",
   "intro": "Bo's secret lab. A wind tunnel, a dyno, and a covered shape on a stand.",
   "outro": "The Apex rolls onto the Car Show stage. The crowd goes quiet, then cheers.",
   "repairs": [
     {"id": "b3-r1", "name": "Dust off the wind tunnel", "stars": 1, "unlocksSlot": "CHASSIS,WHEELS",
      "desc": "Uncover the hypercar prototype.",
      "story": "Under the cover: the Apex. Bo's best design, never built. \"I needed someone fast with ideas,\" he says, \"and someone slow with checks.\""},
     {"id": "b3-r2", "name": "Rewire the dyno", "stars": 2, "unlocksSlot": "ENGINE",
      "desc": "Test engines on the rolling road.",
      "story": "Juno spots a crossed wire Bo missed. Bo grins. \"Fast eyes. Good.\""},
     {"id": "b3-r3", "name": "Seal the clean-room paint bay", "stars": 3, "unlocksSlot": "COLOR",
      "desc": "Dust-free paint for a perfect finish.",
      "story": "Sprocket is banned from the clean room. He watches through the window, very sad."},
     {"id": "b3-r4", "name": "Spin up the big tunnel fan", "stars": 4, "unlocksSlot": "AERO",
      "desc": "Test wings and nose cones in real wind.",
      "story": "Smoke streams over the Apex. \"See where it swirls?\" says Bo. \"That's drag. Fix that, win races.\""},
     {"id": "b3-r5", "name": "Light the Car Show stage", "stars": 5, "unlocksSlot": "UTILITY",
      "desc": "Build the stage for the town Car Show.",
      "story": "Show night. Three cars, one team, and a very proud dog."}],
   "fixtures": [
     fixture("b3-fan", "Tunnel Fan", "b3-r1", [("Two-Blade Fan", 0), ("Three-Blade Fan", 22), ("Turbo Ring Fan", 50)]),
     fixture("b3-dyno", "Dyno Rollers", "b3-r2", [("Steel Rollers", 0), ("Striped Rollers", 24), ("Glow Rollers", 50)]),
     fixture("b3-stand", "Showcase Plinth", "b3-r3", [("Brick Plinth", 0), ("Turntable", 22), ("Spotlight Stage", 50)])]},
  {"id": "bay4", "name": "Heavy Construction & Crane Bay", "vehicle": "titan",
   "intro": "Steel girders, frost on the quarry door, and a six-wheel hauler waiting under the crane.",
   "outro": "The Titan thunders down the quarry haul with its dump bed piled high!",
   "repairs": [
     {"id": "b4-r1", "name": "Thaw the quarry bay door", "stars": 1, "unlocksSlot": "CHASSIS,WHEELS",
      "desc": "Chip off the frost and roll the Titan's 6x6 chassis onto the pads.",
      "story": "Six axles, heavy steel crossbeams. Bo taps a tire. \"Built for ice, rocks, and big loads.\""},
     {"id": "b4-r2", "name": "Anchor the overhead crane", "stars": 2, "unlocksSlot": "ENGINE",
      "desc": "Bolt down the gantry so we can drop the big block engine in.",
      "story": "Juno cranks the chain winch. Sprocket wears a tiny yellow hard hat and supervises."},
     {"id": "b4-r3", "name": "Paint the safety chevrons", "stars": 3, "unlocksSlot": "COLOR",
      "desc": "Bright quarry yellow so the whole yard sees the Titan coming.",
      "story": "Crisp stripes down every beam. \"You can spot good work from across town,\" says Bo."},
     {"id": "b4-r4", "name": "Weld the heavy dump bed", "stars": 4, "unlocksSlot": "AERO",
      "desc": "Reinforce the bed and add a cab visor for heavy hauls.",
      "story": "The bed tips smoothly on its twin rams. Not a single rattle!"},
     {"id": "b4-r5", "name": "Fire up the floodlight mast", "stars": 5, "unlocksSlot": "UTILITY",
      "desc": "Light up the quarry ramp for winter haul runs.",
      "story": "Warm amber beams cut through the frost. Bay 4 is ready to roll!"}],
   "fixtures": [
     fixture("b4-gantry", "Overhead Crane", "b4-r1", [("Steel Beam", 0), ("Yellow Hoist", 22), ("Dual Trolley Crane", 48)]),
     fixture("b4-silo", "Parts Hopper", "b4-r2", [("Open Crate", 0), ("Steel Chute", 24), ("Sorting Tower", 48)]),
     fixture("b4-door", "Quarry Door", "b4-r4", [("Roll Gate", 0), ("Chevron Shutter", 22), ("Armoured Blast Door", 50)])]},
  {"id": "bay5", "name": "Speed Lab & Rocket Strip", "vehicle": "volt",
   "intro": "Twin-jet telemetry, glowing magnet coils, and a rocket strip built for looping.",
   "outro": "The Volt blasts through the rocket loop and steals the show!",
   "repairs": [
     {"id": "b5-r1", "name": "Power up the telemetry wall", "stars": 1, "unlocksSlot": "CHASSIS,WHEELS",
      "desc": "Boot the screens and reveal the Volt's twin-jet dragster frame.",
      "story": "Sleek, low, and narrow. Juno whistles. \"That's not a car, Bo — that's a brick rocket!\""},
     {"id": "b5-r2", "name": "Install the thruster mounts", "stars": 2, "unlocksSlot": "ENGINE",
      "desc": "Bolt twin rocket nacelles behind the cockpit.",
      "story": "Every bolt torqued in order. Bo checks twice; Juno checks the alignment laser."},
     {"id": "b5-r3", "name": "Coat the heat-shield bricks", "stars": 3, "unlocksSlot": "COLOR",
      "desc": "High-visibility lab colors built for high-speed runs.",
      "story": "Sprocket tries to race the laser pointer across the freshly polished nose cone."},
     {"id": "b5-r4", "name": "Calibrate the rocket wing", "stars": 4, "unlocksSlot": "AERO",
      "desc": "Dial in downforce so the Volt sticks upside-down in the loop.",
      "story": "\"Too little wing and you fly off. Too much and you slow down,\" Bo explains."},
     {"id": "b5-r5", "name": "Light the launch countdown tree", "stars": 5, "unlocksSlot": "UTILITY",
      "desc": "Red, amber, amber, green — open the Brickyard Speed Lab!",
      "story": "Three lights drop to green. Five bays glowing, five cars ready, one unbeatable team."}],
   "fixtures": [
     fixture("b5-desk", "Telemetry Wall", "b5-r1", [("CRT Monitor", 0), ("Dual LCD Console", 24), ("Holo Race Deck", 52)]),
     fixture("b5-ramp", "Blast Deflector", "b5-r2", [("Concrete Wall", 0), ("Steel Louvers", 24), ("Cooling Jet Gate", 52)]),
     fixture("b5-tree", "Launch Tree", "b5-r4", [("Bulb Post", 0), ("Pro Strip Tree", 22), ("Laser Start Arch", 50)])]},
]

vehicles = [
  {"id": "comet", "name": "The Comet", "nickname": "Brick Rally Coupe", "bay": "bay1", "speed": 3, "grip": 3, "boost": 2, "weight": 4},
  {"id": "trailblazer", "name": "The Trailblazer", "nickname": "4x4 Off-Road Brick Crawler", "bay": "bay2", "speed": 2, "grip": 4, "boost": 3, "weight": 6},
  {"id": "apex", "name": "The Apex", "nickname": "Hypercar Prototype", "bay": "bay3", "speed": 4, "grip": 2, "boost": 3, "weight": 3},
  {"id": "titan", "name": "The Titan", "nickname": "6x6 Monster Brick Hauler", "bay": "bay4", "speed": 2, "grip": 5, "boost": 3, "weight": 8},
  {"id": "volt", "name": "The Volt", "nickname": "Twin-Jet Rocket Dragster", "bay": "bay5", "speed": 5, "grip": 2, "boost": 4, "weight": 2},
]

# (slot, [(name, price, speed, grip, boost, source)])  first entry is the free starter
P = {
 "comet": {
  "CHASSIS": [("Rally Frame", 0, 1, 1, 0, "starter"), ("Lightweight Frame", 14, 2, 0, 0, "shop"), ("Rally Roll Cage", 34, 1, 2, 1, "shop")],
  "WHEELS":  [("Street Wheels", 0, 0, 1, 0, "starter"), ("Gravel Tyres", 12, 0, 2, 0, "shop"), ("Slick Racers", 30, 2, 1, 0, "shop")],
  "ENGINE":  [("Flat-Four Engine", 0, 1, 0, 1, "starter"), ("Twin-Turbo Engine", 18, 2, 0, 2, "shop"), ("Golden Piston V6", 0, 2, 0, 3, "blueprint")],
  "AERO":    [("Short Spoiler", 0, 0, 1, 0, "starter"), ("Rally Spoiler", 12, 1, 1, 0, "shop"), ("Swan-Neck Wing", 30, 1, 2, 1, "shop")],
  "UTILITY": [("Fog Lamps", 0, 0, 0, 1, "starter"), ("Roof Light Bar", 12, 0, 1, 1, "shop"), ("Nitro Bottles", 0, 1, 0, 2, "gear")],
  "COLOR":   [("Rally Red", 0, 0, 0, 0, "starter"), ("Ocean Blue", 12, 0, 0, 0, "shop"), ("Gold Stud", 28, 0, 0, 0, "shop")]},
 "trailblazer": {
  "CHASSIS": [("Ladder Frame", 0, 0, 1, 1, "starter"), ("Lifted Frame", 14, 0, 2, 0, "shop"), ("Rescue Cage", 34, 1, 2, 1, "shop")],
  "WHEELS":  [("All-Terrain Tyres", 0, 0, 1, 0, "starter"), ("Mud Paddles", 12, 0, 3, 0, "shop"), ("Rock Crawlers", 32, 0, 3, 1, "shop")],
  "ENGINE":  [("Diesel Thumper", 0, 0, 0, 1, "starter"), ("Torque Monster V8", 18, 1, 0, 2, "shop"), ("Clockwork Hybrid", 0, 1, 1, 2, "blueprint")],
  "AERO":    [("Roof Rack", 0, 0, 0, 0, "starter"), ("Snorkel", 12, 0, 1, 1, "shop"), ("Air Dam", 28, 1, 1, 0, "shop")],
  "UTILITY": [("Tow Hook", 0, 0, 1, 0, "starter"), ("Front Winch", 12, 0, 1, 1, "shop"), ("Floodlight Bar", 0, 0, 1, 2, "gear")],
  "COLOR":   [("Rescue Orange", 0, 0, 0, 0, "starter"), ("Forest Green", 12, 0, 0, 0, "shop"), ("Desert Sand", 26, 0, 0, 0, "shop")]},
 "apex": {
  "CHASSIS": [("Carbon Tub", 0, 1, 0, 1, "starter"), ("Featherweight Tub", 14, 2, 0, 1, "shop"), ("Ground-Effect Tub", 36, 1, 2, 1, "shop")],
  "WHEELS":  [("Sport Wheels", 0, 0, 1, 0, "starter"), ("Grip Slicks", 12, 0, 2, 0, "shop"), ("Aero Discs", 32, 2, 1, 0, "shop")],
  "ENGINE":  [("Electric Twin Motors", 0, 1, 0, 1, "starter"), ("Quad Motor Pack", 20, 2, 0, 2, "shop"), ("Fusion Prototype Core", 0, 2, 0, 3, "blueprint")],
  "AERO":    [("Nose Cone", 0, 1, 0, 0, "starter"), ("Twin-Plane Wing", 14, 1, 1, 0, "shop"), ("Active Air Brake", 32, 1, 2, 1, "shop")],
  "UTILITY": [("Light Strip", 0, 0, 0, 1, "starter"), ("Rear Thruster", 14, 1, 0, 2, "shop"), ("Boost Capacitor", 0, 1, 0, 3, "gear")],
  "COLOR":   [("Silver Arrow", 0, 0, 0, 0, "starter"), ("Midnight Purple", 12, 0, 0, 0, "shop"), ("Lime Lightning", 26, 0, 0, 0, "shop")]},
 "titan": {
  "CHASSIS": [("Steel 6x6 Frame", 0, 0, 1, 0, "starter"), ("Heavy Truss Frame", 14, 1, 2, 0, "shop"), ("Quarry Armor Rig", 34, 1, 3, 1, "shop")],
  "WHEELS":  [("Dual-Axle Tyres", 0, 0, 1, 0, "starter"), ("Ice Cleat Treads", 12, 0, 3, 0, "shop"), ("Monster Paddle 6x6", 32, 1, 3, 1, "shop")],
  "ENGINE":  [("Heavy Diesel I6", 0, 1, 0, 1, "starter"), ("Twin-Scroll V12", 18, 2, 1, 2, "shop"), ("Crane-Torque Core", 0, 2, 2, 2, "blueprint")],
  "AERO":    [("Dump Bed Shell", 0, 0, 1, 0, "starter"), ("Cab Snow Visor", 12, 1, 1, 1, "shop"), ("Active Crane Boom", 30, 1, 2, 2, "shop")],
  "UTILITY": [("Hazard Beacon", 0, 0, 0, 1, "starter"), ("Front Snow Plow", 12, 0, 2, 1, "shop"), ("Mega Floodlight", 0, 1, 2, 2, "gear")],
  "COLOR":   [("Quarry Yellow", 0, 0, 0, 0, "starter"), ("Arctic White", 12, 0, 0, 0, "shop"), ("Steel Orange", 26, 0, 0, 0, "shop")]},
 "volt": {
  "CHASSIS": [("Arrowhead Tub", 0, 1, 0, 1, "starter"), ("Hollow-Stud Spine", 14, 2, 1, 1, "shop"), ("Rocket Rail Frame", 36, 2, 1, 2, "shop")],
  "WHEELS":  [("Drag Skinny Fronts", 0, 1, 0, 0, "starter"), ("Wide Grip Slicks", 12, 1, 2, 0, "shop"), ("Magnetic Lev Discs", 32, 2, 2, 1, "shop")],
  "ENGINE":  [("Single-Jet Pack", 0, 1, 0, 1, "starter"), ("Twin Afterburners", 20, 2, 0, 2, "shop"), ("Hyper-Flux Drive", 0, 3, 1, 3, "blueprint")],
  "AERO":    [("Speed Fin", 0, 0, 1, 0, "starter"), ("Loop Wing", 14, 1, 2, 0, "shop"), ("Jet Canards", 32, 2, 2, 1, "shop")],
  "UTILITY": [("Chute Brake", 0, 0, 0, 1, "starter"), ("Ion Booster Pod", 14, 1, 0, 2, "shop"), ("Star-Pulse Core", 0, 2, 1, 2, "gear")],
  "COLOR":   [("Electric Cyan", 0, 0, 0, 0, "starter"), ("Solar Magenta", 12, 0, 0, 0, "shop"), ("Rocket Chrome", 28, 0, 0, 0, "shop")]},
}
BLURB = {"CHASSIS": "The frame everything snaps onto.", "WHEELS": "Grip for mud, speed for straights.",
         "ENGINE": "More power for ramps and hills.", "AERO": "Air pushes the car down so it grips.",
         "UTILITY": "Handy extras for big jobs.", "COLOR": "A fresh coat of bricks."}

parts = []
for v, slots in P.items():
    for slot, items in slots.items():
        for i, (name, price, s, g, b, src) in enumerate(items):
            pid = f"{v}-{slot.lower()}-{i}"
            parts.append({"id": pid, "name": name, "slot": slot, "vehicle": v, "price": price,
                          "speed": s, "grip": g, "boost": b, "source": "starter" if src == "starter" else src,
                          "starter": src == "starter", "blurb": BLURB[slot]})

tracks = [
  {"id": "pit-lane-sprint", "name": "Pit Lane Sprint", "vehicle": "comet",
   "segments": [{"type": "ramp", "length": 18}, {"type": "straight", "length": 40}, {"type": "mud", "length": 12}, {"type": "hill", "length": 16}, {"type": "straight", "length": 30}]},
  {"id": "mud-mountain", "name": "Mud Mountain", "vehicle": "trailblazer",
   "segments": [{"type": "straight", "length": 20}, {"type": "mud", "length": 24}, {"type": "hill", "length": 24}, {"type": "ramp", "length": 16}, {"type": "mud", "length": 14}]},
  {"id": "wind-tunnel-strip", "name": "Wind Tunnel Strip", "vehicle": "apex",
   "segments": [{"type": "straight", "length": 50}, {"type": "ramp", "length": 20}, {"type": "straight", "length": 40}, {"type": "hill", "length": 12}, {"type": "mud", "length": 8}]},
  {"id": "quarry-haul", "name": "Quarry Haul", "vehicle": "titan",
   "segments": [{"type": "straight", "length": 24}, {"type": "ice", "length": 26}, {"type": "hill", "length": 24}, {"type": "mud", "length": 18}, {"type": "ice", "length": 20}]},
  {"id": "rocket-loop", "name": "Rocket Loop", "vehicle": "volt",
   "segments": [{"type": "straight", "length": 32}, {"type": "boost", "length": 44}, {"type": "loop", "length": 42}, {"type": "boost", "length": 36}, {"type": "ice", "length": 18}, {"type": "straight", "length": 30}]},
]

import math
def seg_speed(t, s, g, b, w=5, drive=16, wheel=16):
    ratio = drive / float(wheel)
    log_r = math.log(ratio) / math.log(2.0)
    high_m = max(0.76, min(1.26, 1.0 + 0.13 * log_r))
    low_m = max(0.75, min(1.28, 1.0 - 0.15 * log_r))
    light = (5 - w) * 0.25
    if t == "ramp": return max(4.0, (5.0 + 1.6*s + 0.8*b + light) * (0.5 + 0.5*high_m))
    if t == "mud": return max(3.0, (2.5 + 1.5*g + 0.2*s) * low_m)
    if t == "hill": return max(3.0, (2.5 + 1.2*b + 0.6*g) * low_m)
    if t == "ice": return max(3.0, 2.8 + 1.45*g + 0.42*w)
    if t == "boost": return max(8.0, (9.0 + 2.2*b + 1.6*s + light) * high_m)
    if t == "loop": return max(4.5, (5.0 + 1.5*s + 1.3*b) * high_m)
    return max(5.0, (6.0 + 2.4*s + 0.3*b + light) * high_m)

def run_time(track, stats, w=5):
    s, g, b = (max(1, min(10, x)) for x in stats)
    w = max(1, min(10, w))
    return round(sum(seg["length"] / seg_speed(seg["type"], s, g, b, w) for seg in track["segments"]), 1)

# Medal times are calibrated from real builds: starter parts earn bronze, the best shop
# parts earn silver, and gold needs the best parts including reward parts.
vbase = {v["id"]: (v["speed"], v["grip"], v["boost"], v["weight"]) for v in vehicles}
for t in tracks:
    v = t["vehicle"]
    def total(pick):
        s, g, b, w = vbase[v]
        for slot, items in P[v].items():
            name, price, ps, pg, pb, src = pick(items)
            s += ps; g += pg; b += pb
        return (s, g, b), w
    s3, g3, b3, w3 = vbase[v]
    for slot in ("CHASSIS", "WHEELS"):
        it = P[v][slot][0]
        s3 += it[2]; g3 += it[3]; b3 += it[4]
    starter = run_time(t, (s3, g3, b3), w3)
    bs_stats, bw = total(lambda items: max([x for x in items if x[5] in ("starter", "shop")], key=lambda x: x[2]+x[3]+x[4]))
    ba_stats, aw = total(lambda items: max(items, key=lambda x: x[2]+x[3]+x[4]))
    best_shop = run_time(t, bs_stats, bw)
    best_all = run_time(t, ba_stats, aw)
    t["medals"] = [round(best_all + 0.1, 1), round(best_shop + 0.1, 1), round(starter + 0.2, 1)]
    t["calibration"] = {"starter": starter, "bestShop": best_shop, "bestAll": best_all}

chassis_blocks = [
  {"id": "blk-light-frame", "name": "Hollow Beam", "color": "SILVER", "price": 15, "speed": 1, "grip": 0, "boost": 0, "weight": -1, "blurb": "Saves weight for faster launches."},
  {"id": "blk-iron-ballast", "name": "Iron Ballast", "color": "STEEL", "price": 18, "speed": 0, "grip": 1, "boost": 0, "weight": 2, "blurb": "Heavy steel holds firm on Frost Ice."},
  {"id": "blk-turbo-brick", "name": "Turbo Brick", "color": "RED", "price": 24, "speed": 1, "grip": 0, "boost": 1, "weight": 0, "blurb": "Adds punch on ramps and boost pads."},
  {"id": "blk-grip-pad", "name": "Studded Skid", "color": "YELLOW", "price": 20, "speed": 0, "grip": 2, "boost": 0, "weight": 1, "blurb": "Extra bite through mud and ice."},
  {"id": "blk-cell-pack", "name": "Power Cell", "color": "CYAN", "price": 26, "speed": 0, "grip": 0, "boost": 2, "weight": 1, "blurb": "High output for hills and loops."},
  {"id": "blk-carbon-plate", "name": "Aero Plate", "color": "BLUE", "price": 28, "speed": 2, "grip": 0, "boost": 0, "weight": -1, "blurb": "Featherweight speed plate."},
  {"id": "blk-snow-anchor", "name": "Quarry Anchor", "color": "ORANGE", "price": 30, "speed": 0, "grip": 2, "boost": 1, "weight": 2, "blurb": "Ultimate traction block for heavy bays."},
  {"id": "blk-nitro-can", "name": "Nitro Tank", "color": "MAGENTA", "price": 34, "speed": 1, "grip": 0, "boost": 2, "weight": 0, "blurb": "Blasts straight through stunt loops."},
]

track_pieces = [
  {"type": "straight", "name": "Straight", "length": 28, "price": 0, "starter": True, "blurb": "Fast flat tarmac."},
  {"type": "ramp", "name": "Jump Ramp", "length": 20, "price": 0, "starter": True, "blurb": "Launch high with Speed + Boost."},
  {"type": "mud", "name": "Mud Pit", "length": 18, "price": 0, "starter": True, "blurb": "Grip and low gears win here."},
  {"type": "hill", "name": "Steep Hill", "length": 18, "price": 0, "starter": True, "blurb": "Torque climbs it fastest."},
  {"type": "ice", "name": "Ice Sheet", "length": 24, "price": 25, "starter": False, "blurb": "Weight + Grip prevent sliding."},
  {"type": "boost", "name": "Boost Pad", "length": 26, "price": 30, "starter": False, "blurb": "Rocket strip for top speed."},
  {"type": "loop", "name": "Stunt Loop", "length": 36, "price": 45, "starter": False, "blurb": "Full 360 upside-down loop!"},
]

cups = [
  {"id": "cup-rally", "name": "Brickyard Rally Cup", "unlockBay": "b1-r5", "rewardCoins": 35,
   "tracks": ["pit-lane-sprint", "mud-mountain", "pit-lane-sprint"],
   "rivals": [
     {"name": "Bo", "vehicle": "comet", "speed": 4, "grip": 4, "boost": 3, "weight": 4, "driveTeeth": 16, "wheelTeeth": 16, "color": 0xFFD99528},
     {"name": "Juno", "vehicle": "apex", "speed": 5, "grip": 3, "boost": 3, "weight": 3, "driveTeeth": 24, "wheelTeeth": 16, "color": 0xFF2F8FE0},
     {"name": "Sprocket", "vehicle": "trailblazer", "speed": 3, "grip": 5, "boost": 3, "weight": 6, "driveTeeth": 16, "wheelTeeth": 24, "color": 0xFFF28C1B},
   ]},
  {"id": "cup-mud", "name": "Off-Road Torque Cup", "unlockBay": "b2-r5", "rewardCoins": 45,
   "tracks": ["mud-mountain", "quarry-haul", "mud-mountain"],
   "rivals": [
     {"name": "Bo", "vehicle": "trailblazer", "speed": 4, "grip": 6, "boost": 4, "weight": 6, "driveTeeth": 16, "wheelTeeth": 24, "color": 0xFFD99528},
     {"name": "Juno", "vehicle": "comet", "speed": 6, "grip": 4, "boost": 4, "weight": 4, "driveTeeth": 16, "wheelTeeth": 16, "color": 0xFF2F8FE0},
     {"name": "Sprocket", "vehicle": "titan", "speed": 3, "grip": 7, "boost": 4, "weight": 8, "driveTeeth": 8, "wheelTeeth": 24, "color": 0xFFF28C1B},
   ]},
  {"id": "cup-frost", "name": "Frost Quarry Cup", "unlockBay": "b4-r5", "rewardCoins": 60,
   "tracks": ["quarry-haul", "mud-mountain", "wind-tunnel-strip"],
   "rivals": [
     {"name": "Bo", "vehicle": "titan", "speed": 5, "grip": 7, "boost": 5, "weight": 8, "driveTeeth": 16, "wheelTeeth": 24, "color": 0xFFD99528},
     {"name": "Juno", "vehicle": "apex", "speed": 7, "grip": 5, "boost": 6, "weight": 4, "driveTeeth": 24, "wheelTeeth": 16, "color": 0xFF2F8FE0},
     {"name": "Sprocket", "vehicle": "trailblazer", "speed": 5, "grip": 7, "boost": 5, "weight": 6, "driveTeeth": 16, "wheelTeeth": 24, "color": 0xFFF28C1B},
   ]},
  {"id": "cup-rocket", "name": "Grand Rocket Cup", "unlockBay": "b5-r5", "rewardCoins": 80,
   "tracks": ["wind-tunnel-strip", "rocket-loop", "pit-lane-sprint"],
   "rivals": [
     {"name": "Bo", "vehicle": "apex", "speed": 8, "grip": 5, "boost": 7, "weight": 3, "driveTeeth": 24, "wheelTeeth": 16, "color": 0xFFD99528},
     {"name": "Juno", "vehicle": "volt", "speed": 9, "grip": 4, "boost": 8, "weight": 2, "driveTeeth": 24, "wheelTeeth": 8, "color": 0xFF2F8FE0},
     {"name": "Sprocket", "vehicle": "comet", "speed": 7, "grip": 6, "boost": 6, "weight": 4, "driveTeeth": 16, "wheelTeeth": 16, "color": 0xFFF28C1B},
   ]},
]

out = {"bays": bays, "vehicles": vehicles, "parts": parts, "tracks": tracks,
       "chassisBlocks": chassis_blocks, "trackPieces": track_pieces, "cups": cups}
path = os.path.join(os.path.dirname(__file__), "..", "..", "content", "garage.json")
with open(path, "w") as f:
    json.dump(out, f, indent=1)
print("parts", len(parts), "repair stars", sum(r["stars"] for b in bays for r in b["repairs"]))
for t in tracks: print(t["id"], t["medals"], t["calibration"])
