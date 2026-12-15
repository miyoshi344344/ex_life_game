package life.dao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;

public class DataRoulette {
	
	public static void update(String id, int tile) {
		
		Connection conn = null;
		PreparedStatement ps = null;
		ResultSet rs = null;
		
		try {
			conn = DatabaseManager.createConnection();
			
			String sql = "SELECT tile_id, money FROM players WHERE id = ?";
			ps = conn.prepareStatement(sql);
			ps.setInt(1, Integer.parseInt(id));
			
			rs = ps.executeQuery();
			
			if(!rs.next()) {
				System.out.println("プレイヤーが見つかりません");
				return;
			}
			
			int currentTile = rs.getInt("tile_id");
			int currentMoney = rs.getInt("money");
			
			rs.close();
			ps.close();
			
			int nextTile = currentTile + tile;
			
//			ここは最大目のマス目を越えないようにする設定
			if (nextTile > 19) {
				nextTile = 19;
				}
			
			List<Tile> tiles = DataTile.getTiles();
			Tile landingTile = tiles.get(nextTile);
			
			String eventType = landingTile.getEventType();
			int eventMoney = landingTile.getMoney();
			
			if (eventType.equals("money")) {
				currentMoney += eventMoney;
				}
			
			sql = "UPDATE players SET tile_id = ?, money = ? ,turn = turn + 1 WHERE id = ?";
			ps = conn.prepareStatement(sql);
			
			ps.setInt(1, nextTile);
			ps.setInt(2, currentMoney);
			ps.setInt(3, Integer.parseInt(id));
			
			int num = ps.executeUpdate();
			
			System.out.println(num + " record was updated.");
			System.out.println("移動先：" + landingTile.getTileName());
			System.out.println("現在の所持金：" + currentMoney);
			
		} catch (Exception ex) {
			ex.printStackTrace();
			
	    } finally {
	    	DatabaseManager.destroy(rs);
			DatabaseManager.destroy(ps);
			DatabaseManager.destroy(conn);
		}
	}
	
	public static String getNextPlayer() {
		Connection conn = null;
		PreparedStatement ps = null;
		ResultSet rs = null;
		
		String id = null;
		try {
			conn = DatabaseManager.createConnection();
			
			String sql = "SELECT id FROM players ORDER BY turn ASC, id ASC LIMIT 1";
			
			ps = conn.prepareStatement(sql);
			rs = ps.executeQuery();
			
			if (rs.next()) {
				id = rs.getString("id");
				}
			} catch (Exception ex) {
				ex.printStackTrace();
			} finally {
				DatabaseManager.destroy(rs);
				DatabaseManager.destroy(ps);
				DatabaseManager.destroy(conn);
		}
		return id;
	}
}