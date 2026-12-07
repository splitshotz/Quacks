import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;

// All four pots at once. Each player's quadrant matches the color they picked during setup.
public class Brewing extends GameScreen {

	// Center of each pot space (0 to 53) for the top left pot, measured on the 1920x1080 picture
	private static final int[][] SPACES = { { 242, 336 }, { 289, 353 }, { 326, 324 }, { 302, 283 }, { 250, 278 },
			{ 198, 291 }, { 168, 322 }, { 184, 360 }, { 225, 390 }, { 277, 397 }, { 329, 397 }, { 370, 370 },
			{ 385, 326 }, { 372, 280 }, { 346, 241 }, { 296, 220 }, { 242, 220 }, { 193, 235 }, { 158, 265 },
			{ 123, 295 }, { 115, 339 }, { 130, 380 }, { 164, 415 }, { 214, 436 }, { 261, 460 }, { 311, 460 },
			{ 359, 445 }, { 398, 416 }, { 420, 378 }, { 435, 328 }, { 428, 282 }, { 408, 234 }, { 368, 196 },
			{ 322, 178 }, { 274, 173 }, { 221, 177 }, { 172, 193 }, { 126, 215 }, { 92, 247 }, { 70, 285 },
			{ 61, 327 }, { 70, 373 }, { 88, 415 }, { 120, 451 }, { 156, 477 }, { 208, 493 }, { 260, 503 },
			{ 311, 501 }, { 359, 485 }, { 402, 468 }, { 434, 428 }, { 464, 390 }, { 480, 342 }, { 476, 271 } };

	private Button helpButton = new Button(1193, 1262, 5, 74);
	private Button scoresButton = new Button(980, 1172, 12, 67);
	private Button doneButton = new Button(767, 959, 12, 67);

	private Button[] drawButtons = new Button[4];
	private Button[] stopButtons = new Button[4];
	private Button[] flaskButtons = new Button[4];
	private Button[] bagButtons = new Button[4];

	public Brewing(GameState game) {
		super(game, "brewing.png");
		buttonList.add(helpButton);
		buttonList.add(scoresButton);
		buttonList.add(doneButton);
		for (int i = 0; i < 4; i++) {
			int ox = offsetX(i);
			int oy = offsetY(i);
			drawButtons[i] = new Button(364 + ox, 622 + ox, 277 + oy, 329 + oy);
			stopButtons[i] = new Button(364 + ox, 485 + ox, 340 + oy, 384 + oy);
			flaskButtons[i] = new Button(500 + ox, 622 + ox, 340 + oy, 384 + oy);
			bagButtons[i] = new Button(363 + ox, 622 + ox, 143 + oy, 263 + oy);
			buttonList.add(drawButtons[i]);
			buttonList.add(stopButtons[i]);
			buttonList.add(flaskButtons[i]);
			buttonList.add(bagButtons[i]);
		}
	}

	private int offsetX(int quadrant) {
		return (quadrant % 2) * 640;
	}

	private int offsetY(int quadrant) {
		return (quadrant / 2) * 321;
	}

	protected void updateButtons() {
		doneButton.setEnabled(game.isBrewingOver() && !game.hasDecision());
		for (int i = 0; i < 4; i++) {
			Player p = game.getPlayer(PlayerColor.values()[i]);
			drawButtons[i].setEnabled(p != null && game.canDraw(p));
			stopButtons[i].setEnabled(p != null && game.canStop(p));
			flaskButtons[i].setEnabled(p != null && game.canUseFlask(p));
			bagButtons[i].setEnabled(p != null);
		}
	}

	protected void drawScreen(Graphics2D g) {
		drawRoundInfo(g);
		for (Player p : game.getPlayers()) {
			drawPlayer(g, p, p.getColor().ordinal());
		}
	}

	private void drawRoundInfo(Graphics2D g) {
		int round = game.getRound();
		g.setColor(Color.BLACK);
		g.setFont(Theme.font(30));
		g.drawString("ROUND " + round, 22, 52);
		g.setColor(Color.WHITE);
		g.drawString("ROUND " + round, 20, 50);

		String info;
		if (round == GameState.LAST_ROUND) {
			info = "STIR! Everyone draws one chip at a time. Stop to reveal nothing and end your round.";
		} else if (game.getCard() != null && game.getCard().isBlue()) {
			info = game.getCard().getTitle() + ": " + game.getCard().getText();
		} else {
			info = "Draw chips until you stop or explode. Click your yellow card to see your bag.";
		}
		ArrayList<String> lines = Theme.wrap(g, info, 560, 15);
		int y = 30;
		for (int i = 0; i < lines.size() && i < 3; i++) {
			g.setColor(Color.BLACK);
			g.drawString(lines.get(i), 191, y + 1);
			g.setColor(Color.WHITE);
			g.drawString(lines.get(i), 190, y);
			y += 18;
		}
	}

	private void drawPlayer(Graphics2D g, Player p, int quadrant) {
		int ox = offsetX(quadrant);
		int oy = offsetY(quadrant);
		Pot pot = p.getPot();

		g.setFont(Theme.font(24));
		g.setColor(Color.BLACK);
		g.drawString(p.getName(), 414 + ox, 122 + oy);
		g.setColor(Color.WHITE);
		g.drawString(p.getName(), 412 + ox, 120 + oy);
		if (p == game.getStartPlayer()) {
			g.setColor(Theme.YELLOW);
			Theme.rightAligned(g, "STARTS", 622 + ox, 120 + oy, 16);
		}

		g.setColor(Color.BLACK);
		Theme.text(g, "" + p.getRubies(), 418 + ox, 180 + oy, 24);
		Theme.text(g, p.isFlaskFull() ? "FULL" : "EMPTY", 418 + ox, 228 + oy, 20);
		g.setColor(p.isExploded() ? Theme.RED : Color.BLACK);
		Theme.centered(g, pot.getWhiteTotal() + "/" + game.getWhiteLimit(), 568 + ox, 222 + oy, 32);
		g.setColor(Color.BLACK);
		Theme.text(g, "" + p.getBag().size(), 588 + ox, 256 + oy, 22);

		drawPot(g, p, ox, oy);
		drawStatus(g, p, ox, oy);
	}

	private void drawPot(Graphics2D g, Player p, int ox, int oy) {
		Pot pot = p.getPot();

		// the rat stone sits in its bowl next to the pot when there are no rat tails this round
		int bowlX = 335 + ox;
		int bowlY = 98 + oy;
		g.setColor(new Color(120, 75, 35));
		g.fillOval(bowlX - 20, bowlY - 10, 40, 24);
		g.setColor(Color.BLACK);
		g.drawOval(bowlX - 20, bowlY - 10, 40, 24);
		if (pot.getRats() == 0) {
			drawRat(g, bowlX, bowlY - 2);
		} else {
			drawRat(g, spaceX(pot.getStart()) + ox, spaceY(pot.getStart()) + oy);
		}

		int dropSize = 24;
		ChipPainter.drawDrop(g, p.getColor(), spaceX(pot.getDroplet()) + ox - dropSize / 2,
				spaceY(pot.getDroplet()) + oy - dropSize / 2, dropSize);

		ArrayList<Chip> chips = pot.getChips();
		ArrayList<Integer> spaces = pot.getSpaces();
		for (int i = 0; i < chips.size(); i++) {
			int space = spaces.get(i);
			ChipPainter.drawChip(g, chips.get(i), spaceX(space) + ox, spaceY(space) + oy, 12);
		}

		if (p.isExploded()) {
			g.setColor(new Color(233, 60, 60, 80));
			g.fillOval(13 + ox, 90 + oy, 330, 276);
			g.setColor(Color.BLACK);
			Theme.centered(g, "BOOM!", 181 + ox, 246 + oy, 48);
			g.setColor(Theme.RED);
			Theme.centered(g, "BOOM!", 178 + ox, 243 + oy, 48);
		}
	}

	private void drawRat(Graphics2D g, int x, int y) {
		g.setColor(new Color(90, 90, 90));
		g.setStroke(new BasicStroke(2));
		g.drawLine(x + 8, y + 4, x + 18, y + 10);
		g.setStroke(new BasicStroke(1));
		g.setColor(new Color(170, 165, 160));
		g.fillOval(x - 10, y - 10, 20, 20);
		g.setColor(Color.BLACK);
		g.drawOval(x - 10, y - 10, 20, 20);
		Theme.centered(g, "R", x, y + 5, 13);
	}

	// When a player can't draw anymore, their Draw button shows why
	private void drawStatus(Graphics2D g, Player p, int ox, int oy) {
		String status = null;
		Color color = Theme.LIGHT_GRAY;
		if (p.isExploded()) {
			status = "EXPLODED";
			color = Theme.RED;
		} else if (p.getPot().isFull()) {
			status = "FULL POT";
			color = Theme.GREEN;
		} else if (p.hasStopped()) {
			status = "STOPPED";
			color = Theme.BLUE;
		} else if (p.getBag().size() == 0) {
			status = "BAG EMPTY";
		} else if (game.getRound() == GameState.LAST_ROUND && p.hasRevealed()) {
			status = "WAITING";
		}
		if (status != null) {
			Theme.pill(g, 363 + ox, 276 + oy, 259, 50, color, status, 30);
		}
	}

	private int spaceX(int space) {
		return SPACES[space][0] * 2 / 3;
	}

	private int spaceY(int space) {
		return SPACES[space][1] * 2 / 3;
	}

	protected void clicked(int x, int y) {
		if (helpButton.wasClicked(x, y)) {
			showRules();
		}
		if (scoresButton.wasClicked(x, y)) {
			game.setScreen("ScoreBoard");
		}
		if (doneButton.wasClicked(x, y)) {
			game.finishBrewing();
		}
		for (int i = 0; i < 4; i++) {
			Player p = game.getPlayer(PlayerColor.values()[i]);
			if (drawButtons[i].wasClicked(x, y)) {
				game.drawChip(p);
			}
			if (stopButtons[i].wasClicked(x, y)) {
				game.stopDrawing(p);
			}
			if (flaskButtons[i].wasClicked(x, y)) {
				game.useFlask(p);
			}
			if (bagButtons[i].wasClicked(x, y)) {
				showNotice(p.getName() + "'s Bag", bagContents(p));
			}
		}
	}

	private String bagContents(Player p) {
		String text = "";
		for (ChipColor color : ChipColor.values()) {
			for (int value = 1; value <= 4; value++) {
				int count = 0;
				for (Chip c : p.getBag().getChips()) {
					if (c.is(color, value)) {
						count++;
					}
				}
				if (count > 0) {
					if (!text.isEmpty()) {
						text += ",  ";
					}
					text += count + "x " + color.getLabel() + " " + value;
				}
			}
		}
		if (text.isEmpty()) {
			text = "The bag is empty.";
		}
		return p.getBag().size() + " chips in the bag:\n" + text;
	}
}
