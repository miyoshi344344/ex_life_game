package life.servlet;

import java.io.IOException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import life.beans.Player;
import life.dao.DataSelect;
import life.dao.DataTile;
import life.dao.Tile;

@WebServlet("/maingame")
public class MaingameServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // プレイヤー情報を取得
        List<Player> players = DataSelect.selectALL(getServletContext());

        // マス目情報を取得
        List<Tile> tiles = DataTile.getTiles();

        // JSPに渡す
        request.setAttribute("players", players);
        request.setAttribute("tiles", tiles);

        request.getRequestDispatcher("/jsp/maingame.jsp").forward(request, response);
    }
}