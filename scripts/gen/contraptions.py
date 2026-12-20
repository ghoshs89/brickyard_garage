"""Generates content/contraptions/contraption-01..08.json.

After generating, run:
  ./gradlew :tools:run --args="contraptions content"
to verify every puzzle is solvable, non-trivial, and record its witness pin/switch bitmasks.
"""
import json, os

OUT = os.path.join(os.path.dirname(__file__), "..", "..", "content", "contraptions")


def c(k, bay, title, prompt, lesson, bo, hint_concept, grid, coins=20, tool="WRENCH"):
    return {
        "id": f"contraption-{k:02d}",
        "index": k,
        "bay": bay,
        "title": title,
        "prompt": prompt,
        "lesson": lesson,
        "boNote": bo,
        "hintConcept": hint_concept,
        "rewardCoins": coins,
        "rewardTool": tool,
        "grid": grid,
        "witnessPins": [],
        "witnessSwitches": [],
    }


PUZZLES = [
    c(1, 1, "First Pin Drop",
      "Pull the right pin so the steel ball lands safely in the bucket — not the oil pit!",
      "Trace straight down before you pull any pin.",
      "Every chute leads somewhere. Look to the bottom first.",
      "Pull the pin above the bucket (B), keep the oil-pit pin closed or route away.",
      [
          "#S..#.#",
          "#P..#.#",
          "#\\..#.#",
          "#.P.#.#",
          "#XB.#.#",
          "#######",
      ], coins=18, tool="WRENCH"),

    c(2, 1, "Flip the Switch",
      "Aim the chute switch so the steel ball rolls into the bucket.",
      "Tap a flip switch to toggle its arrow left or right.",
      "Switches steer rolling parts without wasting a move.",
      "Flip the switch to point toward the bucket column on the right.",
      [
          "#.S..#",
          "#.L..#",
          "#X.B.#",
          "######",
      ], coins=20, tool="CLAW"),

    c(3, 2, "Two-Ball Chute",
      "Pull pins to drop BOTH steel balls into the buckets and dodge the pit.",
      "One ball drops down the left, the other down the right — pull both safe pins.",
      "Double jobs are just two simple jobs side by side.",
      "Both balls need their own pins pulled, and the switch must steer away from the pit.",
      [
          "#S..S#",
          "#P..P#",
          "#\\..R#",
          "#.PXB#",
          "#.B.##",
          "######",
      ], coins=22, tool="BROOM"),

    c(4, 2, "Heavy Pressure Plate",
      "Drop the heavy iron ball onto Plate 1 to open Gate A for the steel ball!",
      "Only Heavy iron balls (amber rim) can trigger floor pressure plates.",
      "Use weight to unlock the path before dropping the light ball.",
      "Pull BOTH pins so the heavy ball crosses plate 1 and opens gate a.",
      [
          "#H.#S#",
          "#P.#P#",
          "#1.#a#",
          "#B.#B#",
          "######",
      ], coins=24, tool="WRENCH"),

    c(5, 3, "Switch and Gate",
      "Steer the heavy ball onto Plate 1 so the right-hand gate opens.",
      "Check which chute leads to the pressure plate before pulling pins.",
      "A switch can send heavy weight right where you need it.",
      "Flip the switch toward plate 1, then pull both pins.",
      [
          "##H.#S#",
          "##P.#P#",
          "#.R.#.#",
          "#X.1#a#",
          "###B#B#",
          "#######",
      ], coins=26, tool="CLAW"),

    c(6, 3, "Double Gate Rig",
      "Heavy ball opens Gate A, which clears the path for both balls to reach buckets.",
      "Map the chain reaction: Pin -> Plate 1 -> Gate A -> Bucket.",
      "That's how our garage doors interlock — one step frees the next.",
      "Pull the heavy ball pin and steel ball pin, flipping the right switch toward B.",
      [
          "#H.#S..#",
          "#P.#P..#",
          "#1.#a..#",
          "#B.#L..#",
          "###X.B.#",
          "########",
      ], coins=28, tool="BROOM"),

    c(7, 4, "Quarry Dual Plate",
      "Two heavy balls! Open both gates and steer past the oil pit.",
      "Each numbered plate opens only its matching gate (1 -> a, 2 -> b).",
      "In the quarry, every gate has its own latch. Match the numbers!",
      "Pull both upper pins and steer the center switch right toward bucket B.",
      [
          "#H.#H.#S#",
          "#P.#P.#P#",
          "#1.#2.#a#",
          "#B.#B.#b#",
          "###L..#.#",
          "##X.###B#",
          "#########",
      ], coins=30, tool="WRENCH"),

    c(8, 5, "Rocket Launch Rig",
      "Route the heavy iron core and steel ball past dual switches and traps into the buckets!",
      "Solve the heavy ball's route first, then align the steel ball's switches.",
      "Final contraption of the Brickyard — pure logic from top to bottom!",
      "Pull the pins above H and S, flip the left switch right for Plate 1, and flip the right switch left for B.",
      [
          "##H.#.S.#",
          "##P.#.P.#",
          "#.L.#.R.#",
          "#X.1#a#X#",
          "###B#B###",
          "#########",
      ], coins=35, tool="CLAW"),
]

os.makedirs(OUT, exist_ok=True)
for p in PUZZLES:
    path = os.path.join(OUT, p["id"] + ".json")
    with open(path, "w") as f:
        json.dump(p, f, indent=1)
        f.write("\n")
print(len(PUZZLES), "contraptions written")
