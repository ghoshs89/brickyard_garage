package com.brickyard.engine.contraptions;

import com.brickyard.engine.util.Json;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * A Shop Contraption logic puzzle: route rolling steel & heavy iron balls through chutes,
 * removable pins, flip switches, and heavy-ball pressure gates into the Goal Bucket(s)
 * while avoiding Oil Pit / Crusher hazards.
 *
 * Grid legend (one char per cell):
 *   '.' open chute air        '#' solid steel wall
 *   'S' steel ball spawn      'H' heavy iron ball spawn (triggers pressure plates!)
 *   'B' goal bucket           'X' hazard trap (oil pit)
 *   '/' ramp sliding left     '\\' ramp sliding right
 *   'P' pullable pin (toggle pulled/blocking)
 *   'L' flip switch pointing left   'R' flip switch pointing right
 *   '1','2' pressure plate for channel 1/2 (heavy ball opens linked gates)
 *   'a','b' closed gate for channel 1/2 (opens when plate 1/2 is stepped on by H)
 */
public final class ContraptionPuzzle {
    public String id;
    public int index;
    public int bay = 1;
    public String title = "";
    public String prompt = "";
    public String boNote = "";
    public String lesson = "";
    public String hintConcept = "";
    public int rows, cols;
    public char[] grid;
    public int rewardCoins = 20;
    public int rewardTool = -1;
    public List<Integer> witnessPins = new ArrayList<>();     // cell indices to pull
    public List<Integer> witnessSwitches = new ArrayList<>(); // cell indices to flip

    public int idx(int r, int c) {
        return r * cols + c;
    }

    public boolean inside(int r, int c) {
        return r >= 0 && r < rows && c >= 0 && c < cols;
    }

    public List<Integer> pins() {
        List<Integer> out = new ArrayList<>();
        for (int i = 0; i < grid.length; i++) if (grid[i] == 'P') out.add(i);
        return out;
    }

    public List<Integer> switches() {
        List<Integer> out = new ArrayList<>();
        for (int i = 0; i < grid.length; i++) if (grid[i] == 'L' || grid[i] == 'R') out.add(i);
        return out;
    }

    public int bucketGoalCount() {
        int balls = 0;
        for (char ch : grid) if (ch == 'S' || ch == 'H') balls++;
        return balls;
    }

    public static ContraptionPuzzle parse(String json) {
        Map<String, Object> m = Json.parseObject(json);
        ContraptionPuzzle p = new ContraptionPuzzle();
        p.id = Json.getString(m, "id", null);
        if (p.id == null) throw new IllegalArgumentException("contraption missing id");
        p.index = Json.getInt(m, "index", 0);
        p.bay = Json.getInt(m, "bay", 1);
        p.title = Json.getString(m, "title", "");
        p.prompt = Json.getString(m, "prompt", "");
        p.boNote = Json.getString(m, "boNote", "");
        p.lesson = Json.getString(m, "lesson", "");
        p.hintConcept = Json.getString(m, "hintConcept", "");
        p.rewardCoins = Json.getInt(m, "rewardCoins", 20);
        String tool = Json.getString(m, "rewardTool", "");
        p.rewardTool = tool.equals("WRENCH") ? 0 : tool.equals("CLAW") ? 1 : tool.equals("BROOM") ? 2 : -1;
        List<Object> rowsList = Json.getList(m, "grid");
        p.rows = rowsList.size();
        if (p.rows == 0) throw new IllegalArgumentException(p.id + ": empty grid");
        p.cols = ((String) rowsList.get(0)).length();
        p.grid = new char[p.rows * p.cols];
        for (int r = 0; r < p.rows; r++) {
            String row = (String) rowsList.get(r);
            if (row.length() != p.cols) throw new IllegalArgumentException(p.id + ": ragged grid");
            for (int c = 0; c < p.cols; c++) p.grid[p.idx(r, c)] = row.charAt(c);
        }
        for (Object o : Json.getList(m, "witnessPins")) p.witnessPins.add(((Number) o).intValue());
        for (Object o : Json.getList(m, "witnessSwitches")) p.witnessSwitches.add(((Number) o).intValue());
        return p;
    }
}
