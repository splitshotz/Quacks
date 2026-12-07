import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;

public class ScoreBoard extends GameScreen {

	// Center of every square on the scoring track (0 to 50) in the full size 1920x1080 picture.
	// The round start screen shows the same board smaller, so both screens use these.
	private static final int[][] TRACK = {
			{ 215, 930 }, { 303, 1020 }, { 303, 915 }, { 362, 835 }, { 305, 748 }, { 350, 670 },
			{ 298, 588 }, { 360, 505 }, { 292, 422 }, { 360, 340 }, { 288, 260 }, { 335, 170 },
			{ 290, 80 }, { 390, 80 }, { 490, 80 }, { 595, 80 }, { 690, 80 }, { 783, 80 }, { 880, 80 },
			{ 982, 80 }, { 1078, 80 }, { 1175, 80 }, { 1268, 80 }, { 1362, 80 }, { 1460, 80 },
			{ 1560, 80 }, { 1650, 80 }, { 1622, 170 }, { 1657, 258 }, { 1595, 335 }, { 1658, 418 },
			{ 1597, 502 }, { 1655, 578 }, { 1608, 655 }, { 1648, 732 }, { 1600, 815 }, { 1658, 893 },
			{ 1650, 1020 }, { 1562, 1020 }, { 1465, 1020 }, { 1365, 1020 }, { 1273, 1020 },
			{ 1180, 1020 }, { 1085, 1020 }, { 988, 1020 }, { 888, 1020 }, { 795, 1020 }, { 700, 1020 },
			{ 607, 1020 }, { 510, 1020 }, { 405, 1020 } };

	// where the candle flame of each round's lamp is, rounds 1 to 9
	private static final int[][] LAMPS = { { 612, 278 }, { 724, 465 }, { 822, 308 }, { 933, 450 }, { 1032, 270 },
			{ 1132, 480 }, { 1237, 270 }, { 1332, 450 }, { 1443, 338 } };

	private Button backButton = new Button(5, 143, 653, 699);

	public ScoreBoard(GameState game) {
		super(game, "Scoreboard.png");
		buttonList.add(backButton);
	}

	protected void drawScreen(Graphics2D g) {
		drawBoard(g, game, 2.0 / 3, 0, 0, 34);

		int y = 150;
		for (Player p : game.getStandings()) {
			ChipPainter.drawDrop(g, p.getColor(), 1140, y - 28, 36);
			g.setColor(Color.WHITE);
			Theme.fitted(g, p.getName(), 1180, y - 4, 18, 95);
			g.setColor(Theme.YELLOW);
			Theme.fitted(g, p.getScore() + " PTS", 1180, y + 20, 18, 95);
			y += 90;
		}
	}

	protected void clicked(int x, int y) {
		if (backButton.wasClicked(x, y)) {
			game.setScreen("Brewing");
		}
	}

	// Draws the flame on this round's lamp and everyone's marker on the track.
	// scale and the offsets move the 1920x1080 positions to wherever the board is on screen.
	public static void drawBoard(Graphics2D g, GameState game, double scale, int offsetX, int offsetY, int markerSize) {
		int round = Math.max(1, Math.min(game.getRound(), GameState.LAST_ROUND));
		int fx = (int) (LAMPS[round - 1][0] * scale) + offsetX;
		int fy = (int) (LAMPS[round - 1][1] * scale) + offsetY;
		drawFlame(g, fx, fy, (int) (90 * scale));

		ArrayList<Player> players = game.getPlayers();
		for (int i = 0; i < players.size(); i++) {
			Player p = players.get(i);
			int square = p.getScore();
			while (square > 50) {
				square -= 50;
			}
			// each color sits in its own corner of the square so nobody gets covered up
			int dx = (i % 2 == 0 ? -1 : 1) * markerSize * 2 / 5;
			int dy = (i < 2 ? -1 : 1) * markerSize * 2 / 5;
			int x = (int) (TRACK[square][0] * scale) + offsetX + dx;
			int y = (int) (TRACK[square][1] * scale) + offsetY + dy;
			g.setColor(new Color(0, 0, 0, 120));
			g.fillOval(x - markerSize / 2 + 2, y - markerSize / 2 + 3, markerSize, markerSize);
			ChipPainter.drawDrop(g, p.getColor(), x - markerSize / 2, y - markerSize / 2, markerSize);
		}
	}

	private static void drawFlame(Graphics2D g, int x, int y, int size) {
		g.setColor(new Color(255, 120, 0, 90));
		g.fillOval(x - size / 2, y - size / 2, size, size);
		int w = size / 3;
		int h = size / 2;
		int[] xs = { x, x + w / 2, x, x - w / 2 };
		int[] ys = { y - h / 2 - h / 3, y + h / 6, y + h / 2, y + h / 6 };
		g.setColor(new Color(255, 110, 0));
		g.fillPolygon(xs, ys, 4);
		g.fillOval(x - w / 2, y - h / 6, w, h * 2 / 3 + 1);
		g.setColor(new Color(255, 230, 80));
		g.fillOval(x - w / 4, y, w / 2, h / 3);
	}
}
