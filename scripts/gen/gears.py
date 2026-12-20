"""Generates content/gears/*.json. Edit here, then run:
  ./gradlew :tools:run --args="gears content"   (proves each puzzle and records a witness)
Coordinates are half-units on the pegboard. Radius in half-units = teeth / 8.
Belts join fixed gears by their index among the non-axle fixed gears.
"""
import json, os
OUT = os.path.join(os.path.dirname(__file__), "..", "..", "content", "gears")

def g(x, y, teeth, role="fixed", wantDir="", wantSpeed=0, label="", layer=0, ratchet=""):
    d = {"x": x, "y": y, "teeth": teeth, "role": role}
    if wantDir: d["wantDir"] = wantDir
    if wantSpeed: d["wantSpeed"] = wantSpeed
    if label: d["label"] = label
    if layer: d["layer"] = layer
    if ratchet: d["ratchet"] = ratchet
    return d

P = []
def puzzle(k, bay, title, prompt, lesson, bo, fixed, tray, maxPlace, belts=(), blocked=(), w=18, h=10,
           tool=None, coins=15, allowStack=False, hintConcept=""):
    d = {"id": f"gear-{k:02d}", "index": k, "bay": bay, "title": title, "prompt": prompt, "lesson": lesson,
         "boNote": bo, "w": w, "h": h, "fixed": fixed, "tray": list(tray), "maxPlace": maxPlace,
         "belts": [{"a": a, "b": b, "crossed": c} for a, b, c in belts],
         "blocked": [list(r) for r in blocked], "rewardCoins": coins}
    if allowStack: d["allowStack"] = True
    if hintConcept: d["hintConcept"] = hintConcept
    P.append(d)

puzzle(1, 1, "First Gear", "Make the lift wheel turn the SAME way as the motor.",
       "Gears that touch turn opposite ways. One gear in between makes the wheel match the motor.",
       "Every machine in this garage starts with one gear touching another.",
       [g(3, 5, 16, "motor", label="Motor"), g(11, 5, 16, "output", "CW", label="Lift wheel")], (2, 1, 0), 2)

puzzle(2, 1, "Turn It Around", "Make the wheel turn the OPPOSITE way to the motor.",
       "Each gear in the chain flips the direction. Count the flips!",
       "A big gear can bridge the gap, but which way will the wheel turn then?",
       [g(3, 5, 16, "motor", label="Motor"), g(13, 5, 16, "output", "CCW", label="Paint fan")], (1, 1, 1), 2)

puzzle(3, 1, "Twice as Fast", "Pick a gear for the empty axle so it spins TWICE as fast as the motor.",
       "A small gear driven by a bigger one spins faster. 16 teeth driving 8 teeth = twice as fast.",
       "Count the teeth. The motor has 16.",
       [g(3, 5, 16, "motor", label="Motor"), g(10, 5, 8, "axle", wantSpeed=2, label="Sign spinner")], (1, 1, 1), 2)

puzzle(4, 2, "Slow and Strong", "Pick a gear for the winch axle so it turns at HALF the motor's speed.",
       "A big gear driven by a small one turns slower but stronger. That's how a winch lifts an engine.",
       "Heavy jobs want slow, strong gears. Fast is not always better.",
       [g(3, 5, 8, "motor", label="Motor"), g(10, 5, 8, "axle", wantSpeed=0.5, label="Winch drum")], (1, 2, 1), 2)

puzzle(5, 2, "Around the Block", "The toolbox is in the way. Get the drive around it to the crane.",
       "When the straight path is blocked, a chain of gears can go around. Direction still flips at every gear.",
       "I once spent a whole afternoon on this. Then I tried going underneath.",
       [g(3, 2, 16, "motor", label="Motor"), g(15, 2, 16, "output", label="Crane hook")], (2, 4, 1), 4,
       blocked=[(6, 0, 12, 4)])

puzzle(6, 2, "Crossed Belt", "The belt is crossed. Connect the motor and the floodlight so the light turns CLOCKWISE.",
       "A straight belt keeps the direction. A crossed belt flips it, just like a gear.",
       "Belts are like gears that can reach far away.",
       [g(3, 5, 16, "motor", label="Motor"), g(7, 2, 8, "fixed", label="Pulley A"), g(12, 2, 8, "fixed", label="Pulley B"),
        g(15, 6, 16, "output", "CW", label="Floodlight")], (2, 2, 1), 3, belts=[(1, 2, True)])

puzzle(7, 3, "Diagonal Teeth", "Gears can mesh on a slant too. Reach the dyno roller.",
       "Gears mesh when their centres are exactly the sum of their sizes apart, even on a diagonal (3 across, 4 up makes 5).",
       "Straight lines aren't the only lines. Try a slant.",
       [g(3, 3, 16, "motor", label="Motor"), g(14, 10, 16, "output", label="Dyno roller")], (2, 2, 2), 3,
       blocked=[(5, 0, 18, 4)], h=12)

puzzle(8, 3, "Two Wheels", "Drive BOTH wind-tunnel fans: the left one clockwise, the right one anticlockwise.",
       "One motor can drive many gears. Each branch flips direction on its own.",
       "Two jobs from one motor. Plan the branches.",
       [g(9, 5, 16, "motor", label="Motor"), g(2, 5, 8, "output", "CW", label="Left fan"),
        g(16, 5, 8, "output", "CCW", label="Right fan")], (2, 2, 2), 3)

puzzle(9, 3, "Grand Gearbox", "Make the show turntable spin THREE times as fast as the motor, clockwise.",
       "24 teeth driving 8 teeth is three times as fast. Idler gears in between flip direction but don't change speed.",
       "My last puzzle for you. Speed, direction and a tight squeeze, all at once.",
       [g(3, 5, 24, "motor", label="Motor"), g(13, 5, 8, "axle", "CW", 3, label="Turntable")], (2, 3, 2), 4,
       blocked=[(6, 0, 10, 4)], h=12)

# ============================================================ Bay 4 & 5: Compound Stacked & Ratchet Puzzles
puzzle(10, 4, "Stacked x4", "Make the winch axle spin FOUR times as fast as the motor using the upper layer.",
       "Two gears sharing one axle lock together! Big->small on Layer 0 (x2) stacked with Big->small on Layer 1 (x2) makes x4.",
       "When one gear stage isn't fast enough, stack another stage right on top of it!",
       [g(3, 5, 16, "motor", label="Motor"), g(6, 5, 8, "fixed", label="Stage 1", layer=0),
        g(9, 5, 8, "output", "CW", 4, label="Fast shaft", layer=1)],
       (1, 2, 0), 1, allowStack=True, coins=20,
       hintConcept="Stack a 16T gear on Layer 1 right on top of Stage 1 to multiply speed again!")

puzzle(11, 4, "Stacked x6", "Drive the quarry blower at SIX times motor speed!",
       "24T->8T gives x3. Stack a 16T on top driving an 8T (x2), and 3 x 2 = x6!",
       "Compound trains multiply their stages — small space, huge speed!",
       [g(3, 5, 24, "motor", label="Motor"), g(7, 5, 8, "fixed", label="Stage 1", layer=0),
        g(10, 5, 8, "output", "CW", 6, label="Blower", layer=1)],
       (1, 2, 1), 1, allowStack=True, coins=20,
       hintConcept="Drop a 16T gear on Layer 1 over the 8T Stage 1 gear.")

puzzle(12, 4, "Stacked x9", "Build a 9x overdrive! Spin the turbine nine times faster than the motor.",
       "Two 24T->8T stages in a row: 3 x 3 = 9 times faster!",
       "Nine spins of the turbine for every single turn of the motor. Pure clockwork magic.",
       [g(3, 5, 24, "motor", label="Motor"), g(7, 5, 8, "fixed", label="Stage 1", layer=0),
        g(11, 5, 8, "output", "CW", 9, label="Turbine", layer=1)],
       (1, 1, 2), 1, allowStack=True, coins=22,
       hintConcept="Stack a 24T gear on Layer 1 at Stage 1 so 3 x 3 reaches x9.")

puzzle(13, 4, "Quarter Torque", "Slow the crane drum down to ONE QUARTER (0.25x) motor speed for heavy lifts.",
       "8T->16T halves speed (0.5x). Stack another 8T->16T stage on Layer 1 for 0.5 x 0.5 = 0.25x!",
       "Four turns of the motor for one mighty turn of the crane drum.",
       [g(3, 5, 8, "motor", label="Motor"), g(6, 5, 16, "fixed", label="Stage 1", layer=0),
        g(9, 5, 16, "output", "CW", 0.25, label="Crane drum", layer=1)],
       (2, 1, 0), 1, allowStack=True, coins=22,
       hintConcept="Put an 8T gear on Layer 1 over Stage 1 to halve speed a second time.")

puzzle(14, 4, "Sixth Torque", "Reduce speed to 1/6x (~0.17x) to haul the Titan's dump bed.",
       "8T->24T makes 1/3x. Stack an 8T on Layer 1 driving 16T (1/2x) to get 1/6x torque.",
       "That's real gearbox engineering — slow enough to lift a mountain.",
       [g(3, 5, 8, "motor", label="Motor"), g(7, 5, 24, "fixed", label="Stage 1", layer=0),
        g(10, 5, 16, "output", "CW", 0.1666667, label="Bed ram", layer=1)],
       (2, 1, 1), 1, allowStack=True, coins=22,
       hintConcept="Stack an 8T gear on Layer 1 at Stage 1.")

puzzle(15, 4, "One-Way Ratchet", "Connect the motor to the CW ratchet drum without locking the pawl!",
       "A one-way ratchet ONLY turns the way its arrow points. Flip direction with the right number of gears!",
       "Count the flips carefully — one wrong mesh and the pawl locks solid.",
       [g(3, 5, 16, "motor", label="Motor"), g(11, 5, 16, "output", "CW", label="Ratchet", ratchet="CW")],
       (2, 2, 0), 1, coins=24,
       hintConcept="Two flips make CW -> CCW -> CW! Place one idler right between the motor and ratchet.")

puzzle(16, 5, "Counter Ratchet", "Spin the CCW ratchet hoist without jamming it.",
       "The motor turns CW. An even number of gears in between keeps the flip going to CCW!",
       "Listen for the click — if the arrow matches, it runs smooth as butter.",
       [g(3, 5, 16, "motor", label="Motor"), g(15, 5, 16, "output", "CCW", label="Hoist", ratchet="CCW")],
       (2, 2, 1), 2, coins=24,
       hintConcept="Place two 16T gears in a row across the gap (at 7 and 11) so the chain flips CW -> CCW -> CW -> CCW!")

puzzle(17, 5, "Safe Belt Ratchet", "Use the belt drive to unlock the rocket pump turning CCW.",
       "A crossed belt flips direction! Check what way Pulley B spins before linking the ratchet.",
       "Belts and ratchets together — double-check every flip.",
       [g(3, 3, 16, "motor", label="Motor"), g(11, 3, 16, "fixed", label="Pulley A"),
        g(11, 9, 16, "fixed", label="Pulley B"), g(19, 9, 16, "output", "CCW", label="Pump", ratchet="CCW")],
       (2, 2, 1), 2, belts=[(1, 2, True)], w=22, h=12, coins=24,
       hintConcept="Bridge both straight gaps with 16T gears (between Motor & Pulley A, and between Pulley B & Pump)!")

puzzle(18, 5, "Twin Output Stack", "Drive the top gauge at 4x CW AND the bottom rotor at 2x CCW.",
       "A single stacked axle can split power to two different layers at different speeds!",
       "One axle feeding two speeds. That's how a real transmission works.",
       [g(3, 5, 16, "motor", label="Motor"), g(6, 5, 8, "fixed", label="Hub", layer=0),
        g(9, 5, 8, "output", "CW", 4, label="Gauge", layer=1),
        g(6, 9, 8, "output", "CCW", 2, label="Rotor", layer=0)],
       (2, 2, 0), 2, allowStack=True, h=12, coins=25,
       hintConcept="Place a 16T on Layer 1 at Hub (for the Gauge), and an 8T on Layer 0 between Hub and Rotor!")

puzzle(19, 5, "Double Speed Ratchet", "Spin the CCW ratchet at TWICE motor speed.",
       "Hit 2x speed AND match the ratchet arrow at the same time!",
       "Speed AND direction — test your gears like a pro engineer.",
       [g(3, 5, 16, "motor", label="Motor"), g(11, 5, 16, "fixed", label="Idler"),
        g(14, 5, 8, "output", "CCW", 2, label="Ratchet", ratchet="CCW")],
       (1, 2, 1), 1, coins=25,
       hintConcept="Bridge Motor and Idler with a 16T gear at the centre (7,5)!")

puzzle(20, 5, "Compound Belt Drive", "Step up to 4x speed across the upper layer to spin the far turret CCW!",
       "Stack a 16T gear on Layer 1 to turn Stage 1's 2x speed into 4x at the Spinner!",
       "Stacked gears keep their speed until they mesh with a smaller tooth count.",
       [g(3, 5, 16, "motor", label="Motor"), g(6, 5, 8, "fixed", label="Stage 1", layer=0),
        g(10, 5, 16, "output", "CW", 2, label="Drive", layer=1),
        g(13, 5, 8, "output", "CCW", 4, label="Spinner", layer=1)],
       (1, 2, 1), 1, allowStack=True, coins=25,
       hintConcept="Stack a 16T gear on Layer 1 directly on top of Stage 1 (6,5)!")

puzzle(21, 5, "Grand Speed Lab", "Hit x9 speed on the CW ratchet turbine!",
       "Stack a 24T gear on Layer 1 to turn 3x into 9x, and keep the CW ratchet spinning free.",
       "Last gear puzzle of the Brickyard. Show us everything you learned!",
       [g(3, 5, 24, "motor", label="Motor"), g(7, 5, 8, "fixed", label="Stage 1", layer=0),
        g(11, 5, 8, "output", "CW", 9, label="Rocket", layer=1, ratchet="CW")],
       (1, 1, 2), 1, allowStack=True, coins=30,
       hintConcept="Stack a 24T gear on Layer 1 over Stage 1 (7,5) to multiply 3x by 3x = 9x CW!")

os.makedirs(OUT, exist_ok=True)
for p in P:
    path = os.path.join(OUT, p["id"] + ".json")
    if os.path.exists(path):
        old = json.load(open(path))
        if "witness" in old: p["witness"] = old["witness"]
    with open(path, "w") as f:
        json.dump(p, f, indent=1)
        f.write("\n")
print(len(P), "gear puzzles")
