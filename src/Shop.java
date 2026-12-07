import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;

public class Shop extends GameScreen {

	private static final int CARD_WIDTH = 186;
	private static final int CARD_HEIGHT = 199;
	private static final ChipColor[] CARD_COLORS = { ChipColor.ORANGE, ChipColor.BLUE, ChipColor.RED, ChipColor.GREEN,
			ChipColor.YELLOW, ChipColor.PURPLE, ChipColor.BLACK };
	private static final int[] CARD_LEFT = { 27, 227, 427, 627, 27, 227, 427 };
	private static final int[] CARD_TOP = { 117, 117, 117, 117, 337, 337, 337 };
	private static final int[] VALUE_OFFSET = { 13, 71, 130 };
	private static final int[] VALUES = { 1, 2, 4 };

	private Button helpButton = new Button(1193, 1262, 5, 74);
	private Button buyButton = new Button(860, 1232, 467, 523);
	private Button clearButton = new Button(27, 399, 613, 699);
	private Button doneButton = new Button(840, 1252, 614, 699);
	private Button dropletButton = new Button(639, 797, 420, 463);
	private Button flaskButton = new Button(639, 797, 477, 519);
	private Button[] cartSlots = { new Button(860, 1232, 187, 286), new Button(860, 1232, 300, 399) };

	// one button for every chip you can buy, with the color and value it buys
	private ArrayList<Button> chipButtons = new ArrayList<>();
	private ArrayList<ChipColor> chipColors = new ArrayList<>();
	private ArrayList<Integer> chipValues = new ArrayList<>();

	public Shop(GameState game) {
		super(game, "shop.png");
		buttonList.add(helpButton);
		buttonList.add(buyButton);
		buttonList.add(clearButton);
		buttonList.add(doneButton);
		buttonList.add(dropletButton);
		buttonList.add(flaskButton);

		for (int i = 0; i < CARD_COLORS.length; i++) {
			int left = CARD_LEFT[i];
			int top = CARD_TOP[i];
			// pumpkin, ghost and hawkmoth only come in one size, so the whole card is the button
			if (CARD_COLORS[i] == ChipColor.ORANGE || CARD_COLORS[i] == ChipColor.PURPLE || CARD_COLORS[i] == ChipColor.BLACK) {
				Button card = new Button(left, left + CARD_WIDTH, top, top + CARD_HEIGHT);
				card.setCorner(0);
				addChipButton(card, CARD_COLORS[i], 1);
			} else {
				for (int v = 0; v < 3; v++) {
					int x = left + VALUE_OFFSET[v];
					addChipButton(new Button(x, x + 54, top + 153, top + 180), CARD_COLORS[i], VALUES[v]);
				}
			}
		}
	}

	private void addChipButton(Button b, ChipColor color, int value) {
		chipButtons.add(b);
		chipColors.add(color);
		chipValues.add(value);
		buttonList.add(b);
	}

	protected void updateButtons() {
		boolean hasCart = game.getCart().size() > 0;
		buyButton.setEnabled(hasCart);
		clearButton.setEnabled(hasCart);
		for (int i = 0; i < chipButtons.size(); i++) {
			ChipColor color = chipColors.get(i);
			boolean open = game.isUnlocked(color) && game.getSupply().has(color, chipValues.get(i));
			chipButtons.get(i).setEnabled(open);
		}
		// the cart slots aren't in buttonList because they shouldn't gray out, but only the
		// chips that are still in the cart (not ones already bought) can be clicked off
		int bought = game.getShopper().getBought().size();
		for (int slot = 0; slot < 2; slot++) {
			int index = slot - bought;
			cartSlots[slot].setEnabled(index >= 0 && index < game.getCart().size());
		}
	}

	protected void drawScreen(Graphics2D g) {
		Player p = game.getShopper();
		if (p == null) {
			return;
		}

		ChipPainter.drawDrop(g, p.getColor(), 190, 30, 48);
		g.setFont(Theme.font(34));
		g.setColor(Color.BLACK);
		g.drawString(p.getName(), 250, 74);
		g.setColor(Color.WHITE);
		g.drawString(p.getName(), 248, 72);

		g.setColor(Color.BLACK);
		Theme.rightAligned(g, "" + p.getCoins(), 750, 74, 34);
		Theme.text(g, "" + p.getRubies(), 1010, 75, 38);

		// the spider card has a green border baked into the picture, so cover it up first
		g.setColor(Theme.YELLOW);
		g.setStroke(new BasicStroke(9));
		g.drawRect(631, 121, 177, 191);
		g.setStroke(new BasicStroke(1));

		drawCards(g, p);
		drawCart(g, p);

		g.setColor(Theme.YELLOW);
		g.fillRect(858, 412, 376, 44);
		g.setColor(Color.BLACK);
		Theme.text(g, "TOTAL: " + game.getCartTotal() + " COINS", 862, 446, 32);

		g.setColor(Color.WHITE);
		g.setFont(Theme.font(18));
		String droplet = "DROPLET: SPACE " + p.getPot().getDroplet() + "     FLASK: " + (p.isFlaskFull() ? "FULL" : "EMPTY");
		g.drawString(droplet, 845, 590);
	}

	private void drawCards(Graphics2D g, Player p) {
		for (int i = 0; i < CARD_COLORS.length; i++) {
			ChipColor color = CARD_COLORS[i];
			int left = CARD_LEFT[i];
			int top = CARD_TOP[i];

			if (color == ChipColor.PURPLE && game.isUnlocked(color)) {
				drawGhostCard(g, left, top);
			}
			if (!game.isUnlocked(color) && color != ChipColor.PURPLE) {
				IngredientBook book = game.getBook(color);
				g.setColor(new Color(90, 90, 90, 170));
				g.fillRect(left, top, CARD_WIDTH, CARD_HEIGHT);
				g.setColor(Color.WHITE);
				Theme.centered(g, "UNLOCKS IN", left + CARD_WIDTH / 2, top + 95, 22);
				Theme.centered(g, "ROUND " + book.getUnlockRound(), left + CARD_WIDTH / 2, top + 122, 22);
			}

			boolean inCart = false;
			for (Chip c : game.getCart()) {
				if (c.getColor() == color) {
					inCart = true;
				}
			}
			if (inCart) {
				Theme.outline(g, left + 3, top + 3, CARD_WIDTH - 6, CARD_HEIGHT - 6, Theme.DARK_GREEN, 7);
			} else if (p.getBought().contains(color)) {
				Theme.outline(g, left + 3, top + 3, CARD_WIDTH - 6, CARD_HEIGHT - 6, Theme.BLUE, 7);
			}
		}

		for (int i = 0; i < chipButtons.size(); i++) {
			ChipColor color = chipColors.get(i);
			if (game.isUnlocked(color) && !game.getSupply().has(color, chipValues.get(i))) {
				Button b = chipButtons.get(i);
				g.setColor(Theme.RED);
				g.setStroke(new BasicStroke(4));
				g.drawLine(b.getLeft() + 4, b.getTop() + 4, b.getLeft() + b.getWidth() - 4, b.getTop() + b.getHeight() - 4);
				g.setStroke(new BasicStroke(1));
			}
		}
	}

	// The picture shows the ghost card locked, so from round 3 on we draw it open like the others
	private void drawGhostCard(Graphics2D g, int left, int top) {
		g.setColor(Theme.YELLOW);
		g.fillRect(left, top, CARD_WIDTH, CARD_HEIGHT);
		g.setColor(Color.BLACK);
		g.fillOval(left + 17, top + 17, 60, 60);
		g.setColor(Theme.chipColor(ChipColor.PURPLE));
		g.fillOval(left + 13, top + 13, 60, 60);
		g.setColor(Color.BLACK);
		g.setStroke(new BasicStroke(3));
		g.drawOval(left + 13, top + 13, 60, 60);
		g.setStroke(new BasicStroke(1));
		Theme.text(g, "GHOST", left + 13, top + 115, 30);
		ChipPainter.drawChip(g, new Chip(ChipColor.PURPLE, 1), left + 26, top + 166, 12);
		Theme.text(g, "" + game.getBook(ChipColor.PURPLE).getPrice(1), left + 42, top + 175, 24);
	}

	private void drawCart(Graphics2D g, Player p) {
		ArrayList<ChipColor> bought = p.getBought();
		ArrayList<Chip> cart = game.getCart();
		for (int slot = 0; slot < 2; slot++) {
			Button b = cartSlots[slot];
			int index = slot - bought.size();
			boolean used = slot < bought.size() || index < cart.size();
			if (!used) {
				continue;
			}
			if (slot == 1) {
				g.setColor(Theme.CREAM);
				g.fillRoundRect(b.getLeft(), b.getTop(), b.getWidth(), b.getHeight(), 20, 20);
				g.setColor(Color.BLACK);
				g.setStroke(new BasicStroke(3));
				g.drawRoundRect(b.getLeft(), b.getTop(), b.getWidth(), b.getHeight(), 20, 20);
				g.setStroke(new BasicStroke(1));
			}
			int cy = b.getTop() + b.getHeight() / 2;
			if (slot < bought.size()) {
				ChipColor color = bought.get(slot);
				g.setColor(Theme.chipColor(color));
				g.fillOval(b.getLeft() + 20, cy - 26, 52, 52);
				g.setColor(Color.BLACK);
				g.drawOval(b.getLeft() + 20, cy - 26, 52, 52);
				Theme.text(g, color.getLabel().toUpperCase(), b.getLeft() + 90, cy - 2, 28);
				Theme.text(g, "BOUGHT", b.getLeft() + 90, cy + 26, 20);
			} else {
				Chip chip = cart.get(index);
				ChipPainter.drawChip(g, chip, b.getLeft() + 46, cy, 26);
				Theme.text(g, chip.getColor().getLabel().toUpperCase() + " " + chip.getValue(), b.getLeft() + 90, cy - 2, 28);
				g.setColor(Color.BLACK);
				Theme.text(g, game.getBook(chip.getColor()).getPrice(chip.getValue()) + " COINS", b.getLeft() + 90, cy + 26, 20);
				g.setColor(Theme.GRAY);
				Theme.rightAligned(g, "CLICK TO REMOVE", b.getLeft() + b.getWidth() - 16, cy + 26, 14);
			}
		}
	}

	protected void clicked(int x, int y) {
		Player p = game.getShopper();
		if (helpButton.wasClicked(x, y)) {
			showRules();
		}
		for (int i = 0; i < chipButtons.size(); i++) {
			if (chipButtons.get(i).wasClicked(x, y)) {
				String problem = game.addToCart(chipColors.get(i), chipValues.get(i));
				if (problem != null) {
					showNotice("Can't Add That", problem);
				}
			}
		}
		for (int slot = 0; slot < 2; slot++) {
			if (cartSlots[slot].wasClicked(x, y)) {
				game.removeFromCart(slot - p.getBought().size());
			}
		}
		if (buyButton.wasClicked(x, y)) {
			game.buyCart();
		}
		if (clearButton.wasClicked(x, y)) {
			game.clearCart();
		}
		if (dropletButton.wasClicked(x, y)) {
			String problem = game.moveDropletWithRubies();
			if (problem != null) {
				showNotice("Not Enough Rubies", problem);
			}
		}
		if (flaskButton.wasClicked(x, y)) {
			String problem = game.refillFlaskWithRubies();
			if (problem != null) {
				showNotice("Can't Refill", problem);
			}
		}
		if (doneButton.wasClicked(x, y)) {
			game.finishShopping();
		}
	}
}
