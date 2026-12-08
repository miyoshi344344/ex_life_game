package life.dao;

public class Tile {

    private int tileId;
    private String tileName;
    private String eventType;
    private int money;

    public Tile(int tileId, String tileName,
                String eventType, int money) {
        this.tileId = tileId;
        this.tileName = tileName;
        this.eventType = eventType;
        this.money = money;
    }

    public int getTileId() {
        return tileId;
    }

    public String getTileName() {
        return tileName;
    }

    public String getEventType() {
        return eventType;
    }

    public int getMoney() {
        return money;
    }
}