import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

public class Evaluation extends GameScreen {

	private static final int[] CARD_X = { 28, 342, 654, 968 };
	private static final int CARD_TOP = 180;
	private static final int[] TAB_LEFT = { 27, 274, 520, 767 };

	private Button helpButton = new Button(1193, 1262, 5, 74);
	private Button rollButton = new Button(467, 619, 600, 665);
	private Button shopButton = new Button(664, 1256, 571, 695);
	private Button[] pointsButtons = new Button[4];
	private Button[] coinsButtons = new Button[4];

	// the picture has a normal card and an exploded card, so we copy whichever one each player needs
	private BufferedImage normalCard;
	private BufferedImage explodedCard;
	private ArrayList<Player> order = new ArrayList<>();

	public Evaluation(GameState game) {
		super(game, "evaluation.png");
		BufferedImage background = Theme.image("evaluation.png");
		normalCard = background.getSubimage(27, 179, 293, 362);
		explodedCard = background.getSubimage(653, 179, 294, 362);
		buttonList.add(helpButton);
		buttonList.add(rollButton);
		buttonList.add(shopButton);
		for (int i = 0; i < 4; i++) {
			pointsButtons[i] = new Button(CARD_X[i] + 20, CARD_X[i] + 271, 400, 452);
			coinsButtons[i] = new Button(CARD_X[i] + 20, CARD_X[i] + 271, 467, 519);
			buttonList.add(pointsButtons[i]);
			buttonList.add(coinsButtons[i]);
		}
	}

	// cards go left to right in turn order, starting with this round's start player
	public void onShow() {
		order.clear();
		for (Player p : game.turnOrder()) {
			order.add(p);
		}
	}

	protected void updateButtons() {
		boolean noPopup = !game.hasDecision();
		int step = game.getEvalStep();
		rollButton.setEnabled(noPopup && step == GameState.BONUS_DIE && game.getNextRoller() != null);
		shopButton.setEnabled(noPopup && step == GameState.FINISHED);
		for (int i = 0; i < 4; i++) {
			boolean canPick = false;
			if (i < order.size()) {
				Player p = order.get(i);
				canPick = noPopup && step == GameState.POINTS && p.isExploded() && !p.hasChosenReward();
			}
			pointsButtons[i].setEnabled(canPick);
			coinsButtons[i].setEnabled(canPick);
		}
	}

	protected void drawScreen(Graphics2D g) {
		g.setFont(Theme.font(36));
		g.setColor(Color.BLACK);
		g.drawString("ROUND " + game.getRound() + " RESULTS", 31, 68);
		g.setColor(Color.WHITE);
		g.drawString("ROUND " + game.getRound() + " RESULTS", 28, 65);

		int step = game.getEvalStep();
		for (int i = 0; i < 4; i++) {
			if (i < step) {
				g.setColor(new Color(0, 255, 98, 110));
			} else if (i == step) {
				g.setColor(new Color(242, 205, 55, 170));
			} else {
				continue;
			}
			g.fillRoundRect(TAB_LEFT[i], 102, 225, 46, 46, 46);
		}

		for (int i = 0; i < order.size(); i++) {
			drawCard(g, order.get(i), i);
		}
		drawDie(g);

		if (game.getRound() == GameState.LAST_ROUND) {
			Theme.pill(g, 667, 574, 581, 114, step == GameState.FINISHED ? Theme.GREEN : Theme.GRAY, "FINAL RESULTS", 64);
		}
	}

	private void drawCard(Graphics2D g, Player p, int slot) {
		int x = CARD_X[slot];
		g.drawImage(p.isExploded() ? explodedCard : normalCard, x - 1, CARD_TOP - 1, null);

		int space = p.getScoringSpace();
		int points = PotTrack.getPoints(space);
		int coins = PotTrack.getCoins(space);
		boolean ruby = PotTrack.hasRuby(space);
		boolean extraBright = game.getCard() == FortuneCard.EXTRA_BRIGHT;

		ChipPainter.drawDrop(g, p.getColor(), x + 15, CARD_TOP + 14, 40);
		g.setColor(p.isExploded() ? Color.WHITE : Color.BLACK);
		Theme.fitted(g, p.getName(), x + 62, CARD_TOP + 45, 26, 215);

		if (!p.isExploded()) {
			g.setColor(Color.BLACK);
			Theme.text(g, "" + space, x + 112, 298, 32);
			Theme.centered(g, "" + points, x + 105, 402, 36);
			Theme.text(g, "" + coins, x + 150, 470, 36);

			g.setColor(Theme.YELLOW);
			g.fillRect(x + 66, 486, 220, 40);
			g.setColor(Color.BLACK);
			String rubyText = "NO RUBY";
			if (ruby) {
				rubyText = extraBright ? "+ 2 RUBIES" : "+ 1 RUBY";
			}
			Theme.text(g, rubyText, x + 70, 518, 28);
			return;
		}

		g.setColor(Color.WHITE);
		String rubyText = "NO RUBY";
		if (ruby) {
			rubyText = extraBright ? "+2 RUBIES" : "+1 RUBY";
		}
		g.setFont(Theme.font(18));
		g.drawString("SPACE " + space + "   " + rubyText, x + 20, CARD_TOP + 78);

		Color pointsColor = Theme.BLUE;
		Color coinsColor = Theme.GREEN;
		if (p.hasChosenReward()) {
			if (p.tookPoints()) {
				coinsColor = Theme.GRAY;
			} else {
				pointsColor = Theme.GRAY;
			}
		} else if (game.getEvalStep() != GameState.POINTS) {
			pointsColor = Theme.GRAY;
			coinsColor = Theme.GRAY;
		}
		Theme.pill(g, x + 19, 399, 254, 51, pointsColor, "+ " + points + " POINTS", 28);
		Theme.pill(g, x + 19, 466, 254, 51, coinsColor, coins + " COINS", 28);
	}

	private void drawDie(Graphics2D g) {
		int face = game.getLastRoll();
		if (face >= 0) {
			drawFace(g, face, 100, 633);
		}

		String line1;
		String line2 = "";
		Player next = game.getNextRoller();
		Player last = game.getLastRoller();
		if (last != null) {
			line1 = last.getName() + " ROLLED";
			line2 = BonusDie.describe(face);
			if (next != null) {
				line2 += "  -  " + next.getName() + " NEXT";
			}
		} else if (next != null) {
			line1 = next.getName() + " ROLLS";
			line2 = "FURTHEST SAFE POT";
		} else {
			line1 = "NOBODY ROLLS";
			line2 = "EVERY POT EXPLODED";
		}
		g.setColor(Color.BLACK);
		Theme.fitted(g, line1, 175, 657, 20, 285);
		Theme.fitted(g, line2, 175, 682, 16, 285);
	}

	private void drawFace(Graphics2D g, int face, int cx, int cy) {
		if (face == BonusDie.DROPLET) {
			ChipPainter.drawDrop(g, game.getLastRoller().getColor(), cx - 32, cy - 32, 64);
		} else if (face == BonusDie.RUBY) {
			int[] xs = { cx - 28, cx - 14, cx + 14, cx + 28, cx };
			int[] ys = { cy - 8, cy - 26, cy - 26, cy - 8, cy + 28 };
			g.setColor(new Color(220, 20, 60));
			g.fillPolygon(xs, ys, 5);
			g.setColor(Color.BLACK);
			g.drawPolygon(xs, ys, 5);
		} else if (face == BonusDie.PUMPKIN) {
			ChipPainter.drawChip(g, new Chip(ChipColor.ORANGE, 1), cx, cy, 30);
		} else {
			int amount = face == BonusDie.TWO_POINTS ? 2 : 1;
			g.setColor(Color.BLACK);
			Theme.centered(g, "+" + amount, cx, cy + 8, 44);
			Theme.centered(g, amount == 1 ? "POINT" : "POINTS", cx, cy + 36, 16);
		}
	}

	protected void clicked(int x, int y) {
		if (helpButton.wasClicked(x, y)) {
			showRules();
		}
		if (rollButton.wasClicked(x, y)) {
			game.rollDie();
		}
		if (shopButton.wasClicked(x, y)) {
			game.finishEvaluation();
		}
		for (int i = 0; i < order.size(); i++) {
			if (pointsButtons[i].wasClicked(x, y)) {
				game.chooseExplodedReward(order.get(i), true);
			}
			if (coinsButtons[i].wasClicked(x, y)) {
				game.chooseExplodedReward(order.get(i), false);
			}
		}
	}
}
