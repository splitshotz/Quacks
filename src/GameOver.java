import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;

public class GameOver extends GameScreen {

	private static final int[] ROW_Y = { 344, 451, 557, 664 };
	private static final String[] PLACES = { "1ST", "2ND", "3RD", "4TH" };

	private Button playAgainButton = new Button(787, 1105, 247, 465);
	private Button menuButton = new Button(787, 1105, 490, 582);
	private Button quitButton = new Button(787, 1105, 600, 692);

	public GameOver(GameState game) {
		super(game, "gameOver.png");
		buttonList.add(playAgainButton);
		buttonList.add(menuButton);
		buttonList.add(quitButton);
	}

	protected void drawScreen(Graphics2D g) {
		ArrayList<Player> winners = game.getWinners();
		if (winners.isEmpty()) {
			return;
		}

		String banner;
		if (winners.size() == 1) {
			banner = winners.get(0).getName() + " WINS!";
		} else {
			banner = "";
			for (int i = 0; i < winners.size(); i++) {
				if (i > 0) {
					banner += i == winners.size() - 1 ? " & " : ", ";
				}
				banner += winners.get(i).getName();
			}
			banner += " TIE!";
		}
		int dropX = 210;
		for (Player w : winners) {
			ChipPainter.drawDrop(g, w.getColor(), dropX, 60, 70);
			dropX += 30;
		}
		g.setColor(Color.BLACK);
		Theme.fitted(g, banner, 330, 135, 64, 740);
		Theme.text(g, winners.get(0).getScore() + " POINTS", 330, 190, 30);

		ArrayList<Player> standings = game.getStandings();
		int place = 0;
		for (int i = 0; i < standings.size(); i++) {
			Player p = standings.get(i);
			Player above = i > 0 ? standings.get(i - 1) : null;
			// players who tied on points and on their last pot share a place
			if (above != null && (above.getScore() != p.getScore() || above.getScoringSpace() != p.getScoringSpace())) {
				place = i;
			}
			int y = ROW_Y[i];
			g.setColor(Color.BLACK);
			Theme.text(g, PLACES[place], 186, y + 12, 28);
			ChipPainter.drawDrop(g, p.getColor(), 262, y - 26, 54);
			Theme.fitted(g, p.getName(), 328, y - 24, 30, 260);
			Theme.text(g, "" + p.getScoringSpace(), 495, y + 9, 24);
			Theme.rightAligned(g, p.getScore() + " PTS", 740, y + 14, 38);
		}
	}

	protected void clicked(int x, int y) {
		if (playAgainButton.wasClicked(x, y)) {
			game.setScreen("PlayerSetup");
		}
		if (menuButton.wasClicked(x, y)) {
			game.setScreen("MainMenu");
		}
		if (quitButton.wasClicked(x, y)) {
			System.exit(0);
		}
	}
}
