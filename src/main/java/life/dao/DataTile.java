
package life.dao;

import java.util.ArrayList;
import java.util.List;

public class DataTile {

    public static List<Tile> getTiles() {

        List<Tile> tiles = new ArrayList<>();

        tiles.add(new Tile(0, "START", "start", 0));
        tiles.add(new Tile(1, "通常", "normal", 0));
        tiles.add(new Tile(2, "お金発生", "money", 10000));
        tiles.add(new Tile(3, "通常", "normal", 0));
        tiles.add(new Tile(4, "イベント", "event", 0));
        tiles.add(new Tile(5, "通常", "normal", 0));
        tiles.add(new Tile(6, "お金発生", "money", -5000));
        tiles.add(new Tile(7, "通常", "normal", 0));
        tiles.add(new Tile(8, "イベント", "event", 0));
        tiles.add(new Tile(9, "通常", "normal", 0));
        tiles.add(new Tile(10, "お金発生", "money", 20000));
        tiles.add(new Tile(11, "通常", "normal", 0));
        tiles.add(new Tile(12, "イベント", "event", 0));
        tiles.add(new Tile(13, "通常", "normal", 0));
        tiles.add(new Tile(14, "お金発生", "money", -10000));
        tiles.add(new Tile(15, "通常", "normal", 0));
        tiles.add(new Tile(16, "イベント", "event", 0));
        tiles.add(new Tile(17, "通常", "normal", 0));
        tiles.add(new Tile(18, "お金発生", "money", 30000));
        tiles.add(new Tile(19, "GOAL", "goal", 0));

        return tiles;
    }
}
