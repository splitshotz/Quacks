import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;

public class StartRound extends GameScreen {

	private static final ChipColor[] BOOK_ORDER = { ChipColor.ORANGE, ChipColor.BLACK, ChipColor.BLUE, ChipColor.RED,
			ChipColor.GREEN, ChipColor.YELLOW, ChipColor.PURPLE };

	// spots next to the drop icons that are already in the picture, in RED, BLUE, YELLOW, GREEN order
	private static final int[] SCORE_X = { 98, 278, 458, 638 };
	private static final int[][] RAT_SPOTS = { { 1085, 500 }, { 858, 500 }, { 858, 560 }, { 1085, 560 } };

	private Button helpButton = new Button(1193, 1262, 5, 74);
	private Button brewButton = new Button(774, 1252, 617, 699);

	public StartRound(GameState game) {
		super(game, "roundStart.png");
		buttonList.add(helpButton);
		buttonList.add(brewButton);
	}

	protected void updateButtons() {
		brewButton.setEnabled(!game.hasDecision());
	}

	protected void drawScreen(Graphics2D g) {
		int round = game.getRound();
		Theme.text(g, "ROUND " + round + " OF " + GameState.LAST_ROUND, 32, 72, 34);
		g.setColor(Color.WHITE);
		g.drawString("ROUND " + round + " OF " + GameState.LAST_ROUND, 30, 70);

		g.setFont(Theme.font(18));
		g.drawString("BOOKS OUT:", 330, 63);
		int x = 455;
		for (ChipColor color : BOOK_ORDER) {
			if (game.isUnlocked(color)) {
				g.setColor(Color.BLACK);
				g.fillOval(x + 2, 42, 26, 26);
				g.setColor(Theme.chipColor(color));
				g.fillOval(x, 40, 26, 26);
				x += 34;
			}
		}

		ScoreBoard.drawBoard(g, game, 0.384, 15, 111, 20);

		for (Player p : game.getPlayers()) {
			int i = p.getColor().ordinal();
			g.setColor(Color.BLACK);
			Theme.fitted(g, p.getName(), SCORE_X[i], 620, 18, 115);
			Theme.text(g, p.getScore() + " PTS", SCORE_X[i], 645, 18);
		}

		drawCard(g);
		drawRatTails(g);
	}

	private void drawCard(Graphics2D g) {
		FortuneCard card = game.getCard();
		if (card == null) {
			return;
		}
		g.setColor(Theme.CREAM);
		g.fillRect(803, 177, 422, 128);
		g.setColor(Color.BLACK);
		Theme.centered(g, card.getTitle().toUpperCase(), 1013, 205, 22);
		ArrayList<String> lines = Theme.wrap(g, card.getText(), 400, 17);
		int y = 233;
		for (String line : lines) {
			Theme.centered(g, line, 1013, y, 17);
			y += 22;
		}

		if (card.isBlue()) {
			g.setColor(new Color(20, 90, 200));
		} else {
			g.setColor(new Color(130, 40, 170));
		}
		g.setFont(Theme.font(20));
		g.drawString(card.isBlue() ? "LASTS ALL ROUND" : "HAPPENS RIGHT AWAY", 795, 355);
	}

	private void drawRatTails(Graphics2D g) {
		int leader = game.getLeaderScore();
		for (Player p : game.getPlayers()) {
			int[] spot = RAT_SPOTS[p.getColor().ordinal()];
			String text;
			if (game.getRound() == 1) {
				text = "NONE YET";
			} else if (p.getScore() == leader) {
				text = "LEADER";
			} else {
				int rats = p.getPot().getRats();
				text = "+" + rats + (rats == 1 ? " SPACE" : " SPACES");
			}
			g.setColor(Color.BLACK);
			Theme.fitted(g, text, spot[0], spot[1] + 8, 20, 150);
		}
	}

	protected void clicked(int x, int y) {
		if (helpButton.wasClicked(x, y)) {
			showRules();
		}
		if (brewButton.wasClicked(x, y)) {
			game.startBrewing();
		}
	}
}
