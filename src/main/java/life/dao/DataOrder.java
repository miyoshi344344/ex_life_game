package life.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ThreadLocalRandom;



public class DataOrder {
	
	public static List<PlayerOrder> decidePrder() throws SQLException{
		
		List<PlayerOrder> result = new ArrayList<>();
		
		Map<Integer, List<PlayerOrder>> groups = 
				new TreeMap<>(Collections.reverseOrder());
		
		try(Connection conn = DatabaseManager.createConnection()){
			
			conn.setAutoCommit(false);
			
			try {
				String selectSql =  "SELECT id , name FROM Players";
				
				try(PreparedStatement ps = conn.prepareStatement(selectSql);
					ResultSet rs = ps.executeQuery()){
					
					while(rs.next()){
						
						int id = rs.getInt("id");
						String name = rs.getString("name");
						int dice = ThreadLocalRandom.current()
                                .nextInt(1, 7);

                        PlayerOrder player =
                                new PlayerOrder(id, name, dice);

                        // 出目ごとにグループ分け
                        groups.computeIfAbsent(
                                dice, k -> new ArrayList<>()
                        ).add(player);
                    }
                }

                int order = 1;

                // 出目が大きいグループから順番を決める
                for (List<PlayerOrder> group : groups.values()) {

                    // 同じ数字の人だけランダムに並べ替える
                    Collections.shuffle(group);

                    for (PlayerOrder player : group) {

                        player.setOrderNumber(order);

                        String updateSql =
                                "UPDATE players SET order_dice = ?, "
                                + "order_number = ? WHERE id = ?";

                        try (PreparedStatement ps =
                                     conn.prepareStatement(updateSql)) {

                            ps.setInt(1, player.getDice());
                            ps.setInt(2, order);
                            ps.setInt(3, player.getId());

                            ps.executeUpdate();
                        }

                        result.add(player);
                        order++;
                    }
                }

                conn.commit();

            } catch (Exception e) {

                conn.rollback();

                if (e instanceof SQLException) {
                    throw (SQLException) e;
                }

                throw new SQLException(e);
            }
        }

        return result;
    }

    // プレイヤーの情報を保持するクラス
    public static class PlayerOrder {

        private int id;
        private String name;
        private int dice;
        private int orderNumber;

        public PlayerOrder(int id, String name, int dice) {
            this.id = id;
            this.name = name;
            this.dice = dice;
        }

        public int getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public int getDice() {
            return dice;
        }

        public int getOrderNumber() {
            return orderNumber;
        }

        public void setOrderNumber(int orderNumber) {
            this.orderNumber = orderNumber;
        }
    }
}
