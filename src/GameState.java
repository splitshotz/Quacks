import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Random;

// The master class. Screens never change the game themselves, they ask GameState to do it
// and then read its getters to know what to draw.
public class GameState {

	public static final int LAST_ROUND = 9;

	// evaluation steps, in the same order as the tabs on the evaluation screen
	public static final int BONUS_DIE = 0;
	public static final int CHIP_ACTIONS = 1;
	public static final int RUBIES = 2;
	public static final int POINTS = 3;
	public static final int FINISHED = 4;

	private static final ChipColor[] BOOK_COLORS = { ChipColor.GREEN, ChipColor.BLUE, ChipColor.RED, ChipColor.YELLOW };

	private QuacksFrame frame;
	private Random rand = new Random();
	private ArrayList<Player> players = new ArrayList<>();
	private int round;
	private int startPlayer;
	private Phase phase = Phase.MENU;
	private Queue<PendingDecision> decisions = new LinkedList<>();
	private HashMap<ChipColor, IngredientBook> books = new HashMap<>();
	private Supply supply;
	private FortuneDeck deck;
	private FortuneCard card;
	private BonusDie die;

	private boolean finishingBrew;
	private int evalStep;
	private Queue<Player> rollers = new LinkedList<>();
	private Player lastRoller;
	private int lastRoll = -1;

	private int shopTurn;
	private ArrayList<Chip> cart = new ArrayList<>();

	public void setFrame(QuacksFrame frame) {
		this.frame = frame;
	}

	public void setScreen(String name) {
		if (frame != null) {
			frame.setScreen(name);
		}
	}

	public void setupGame(String[] names, PlayerColor[] colors) {
		supply = new Supply();
		deck = new FortuneDeck(rand);
		die = new BonusDie(rand);
		decisions.clear();

		books.clear();
		addBook(new PumpkinBook());
		addBook(new CrowSkullBook());
		addBook(new ToadstoolBook());
		addBook(new GardenSpiderBook());
		addBook(new MandrakeBook());
		addBook(new GhostsBreathBook());
		addBook(new HawkmothBook());

		players.clear();
		for (int i = 0; i < names.length; i++) {
			Player p = new Player(names[i], colors[i], rand);
			for (int j = 0; j < 4; j++) {
				give(p, ChipColor.WHITE, 1);
			}
			give(p, ChipColor.WHITE, 2);
			give(p, ChipColor.WHITE, 2);
			give(p, ChipColor.WHITE, 3);
			give(p, ChipColor.ORANGE, 1);
			give(p, ChipColor.GREEN, 1);
			players.add(p);
		}

		startPlayer = 0;
		round = 0;
		startTurn();
	}

	private void addBook(IngredientBook book) {
		books.put(book.getColor(), book);
	}

	private void startTurn() {
		round++;
		phase = Phase.ROUND_START;
		finishingBrew = false;
		for (Player p : players) {
			p.startRound();
		}

		if (round == 2) {
			ask(notice(null, "Round 2", "The Mandrake (yellow) book is open. Yellow chips can be bought from now on."));
		} else if (round == 3) {
			ask(notice(null, "Round 3", "The Ghost's Breath (purple) book is open. Purple chips can be bought from now on."));
		} else if (round == 6) {
			for (Player p : players) {
				give(p, ChipColor.WHITE, 1);
			}
			ask(notice(null, "Round 6", "Everyone puts one more white 1-chip into their bag."));
		} else if (round == LAST_ROUND) {
			ask(notice(null, "Last Round", "Stir! Everyone draws one chip at a time. Press Stop to reveal nothing and end your round. No shopping after this round."));
		}

		card = deck.draw();
		placeRats();
		setScreen("StartRound");
		if (!card.isBlue()) {
			playCard();
		}
	}

	private void placeRats() {
		if (round == 1) {
			return;
		}
		int leader = getLeaderScore();
		for (Player p : players) {
			int tails = ScoringTrack.countRatTails(p.getScore(), leader);
			if (card == FortuneCard.RAT_INFESTATION) {
				tails *= 2;
			}
			p.getPot().setRats(tails);
		}
	}

	// Purple cards happen right away, before anyone starts brewing
	private void playCard() {
		String title = card.getTitle();
		switch (card) {
			case A_GOOD_START:
				for (Player p : turnOrder()) {
					int rats = p.getPot().getRats();
					if (rats > 0) {
						PendingDecision d = new PendingDecision(PendingDecision.GOOD_START, p, title,
								"You have " + rats + " rat tails. Use them, or give some up for the same number of rubies.");
						d.addOption("Use my rat tails");
						for (int i = 1; i <= Math.min(3, rats); i++) {
							d.addOption("Take " + i + (i == 1 ? " ruby" : " rubies"));
						}
						ask(d);
					}
				}
				break;
			case OPPORTUNE_MOMENT:
				for (Player p : turnOrder()) {
					opportuneMoment(p);
				}
				break;
			case RAT_INFESTATION:
				ask(notice(null, title, "Rat tails are doubled this round."));
				break;
			case CHOOSE_WISELY:
				for (Player p : turnOrder()) {
					if (canGive(ChipColor.PURPLE, 1)) {
						PendingDecision d = new PendingDecision(PendingDecision.CHOOSE_WISELY, p, title, card.getText());
						d.addOption("Move droplet 2 spaces");
						d.addOption("Take a purple chip");
						ask(d);
					} else {
						p.getPot().moveDroplet(2);
					}
				}
				if (!canGive(ChipColor.PURPLE, 1)) {
					ask(notice(null, title, "Purple chips aren't out yet, so everyone moves their droplet 2 spaces."));
				}
				break;
			case CHOOSE_ONE:
				for (Player p : turnOrder()) {
					PendingDecision d = new PendingDecision(PendingDecision.CHOOSE_ONE, p, title, card.getText());
					addChipChoice(d, ChipColor.BLACK, 1);
					for (ChipColor color : BOOK_COLORS) {
						addChipChoice(d, color, 2);
					}
					d.addOption("Take 3 rubies");
					ask(d);
				}
				break;
			case ROLL_THE_DIE:
				String rolls = "";
				for (Player p : turnOrder()) {
					rolls += p.getName() + " rolled " + BonusDie.describe(rollFor(p)) + ".  ";
				}
				ask(notice(null, title, rolls));
				break;
			case BEGINNERS_BONUS:
				int fewestPoints = Integer.MAX_VALUE;
				for (Player p : players) {
					fewestPoints = Math.min(fewestPoints, p.getScore());
				}
				String got = "";
				for (Player p : turnOrder()) {
					if (p.getScore() == fewestPoints && give(p, ChipColor.GREEN, 1)) {
						got += p.getName() + " ";
					}
				}
				ask(notice(null, title, "A green 1-chip goes to: " + got));
				break;
			case RATS_ARE_FRIENDS:
				for (Player p : turnOrder()) {
					PendingDecision d = new PendingDecision(PendingDecision.RAT_FRIENDS, p, title, card.getText());
					for (ChipColor color : BOOK_COLORS) {
						addChipChoice(d, color, 4);
					}
					int rats = p.getPot().getRats();
					d.addOption("Take " + rats + (rats == 1 ? " point" : " points"));
					ask(d);
				}
				break;
			case WHEEL_AND_DEAL:
				for (Player p : turnOrder()) {
					if (p.getRubies() > 0) {
						PendingDecision d = new PendingDecision(PendingDecision.WHEEL_AND_DEAL, p, title,
								"Trade 1 ruby for any one 1-chip (not purple or black)?");
						addChipChoice(d, ChipColor.ORANGE, 1);
						for (ChipColor color : BOOK_COLORS) {
							addChipChoice(d, color, 1);
						}
						d.addOption("No trade");
						ask(d);
					}
				}
				break;
			case LESS_IS_MORE:
				lessIsMore();
				break;
			case JUST_IN_TIME:
				for (Player p : turnOrder()) {
					PendingDecision d = new PendingDecision(PendingDecision.JUST_IN_TIME, p, title, card.getText());
					d.addOption("Take 4 points");
					if (p.getBag().contains(ChipColor.WHITE, 1)) {
						d.addOption("Remove a white 1-chip");
					}
					ask(d);
				}
				break;
			case POT_FILLING_UP:
				for (Player p : players) {
					p.getPot().moveDroplet(1);
				}
				ask(notice(null, title, "Everyone moves their droplet 1 space forward."));
				break;
			case CHARITY:
				int fewestRubies = Integer.MAX_VALUE;
				for (Player p : players) {
					fewestRubies = Math.min(fewestRubies, p.getRubies());
				}
				String names = "";
				for (Player p : turnOrder()) {
					if (p.getRubies() == fewestRubies) {
						p.addRubies(1);
						names += p.getName() + " ";
					}
				}
				ask(notice(null, title, "A ruby goes to: " + names));
				break;
			default:
				break;
		}
	}

	private void opportuneMoment(Player p) {
		ArrayList<Chip> drawn = p.getBag().draw(4);
		PendingDecision d = new PendingDecision(PendingDecision.OPPORTUNE_MOMENT, p, card.getTitle(),
				"You drew " + listChips(drawn) + ". You may trade one of them for the next bigger chip of the same color.");
		ArrayList<String> seen = new ArrayList<>();
		for (Chip c : drawn) {
			int next = c.getValue() == 1 ? 2 : 4;
			IngredientBook book = books.get(c.getColor());
			if (c.getValue() < 4 && book != null && book.sells(next) && canGive(c.getColor(), next) && !seen.contains(c.toString())) {
				seen.add(c.toString());
				d.addChipOption("Trade " + c + " for " + c.getColor().getLabel() + " " + next, c, new Chip(c.getColor(), next));
			}
		}
		p.getBag().addAll(drawn);
		if (d.getChipOptionCount() == 0) {
			give(p, ChipColor.GREEN, 1);
			ask(notice(p, card.getTitle(), "You drew " + listChips(drawn) + ". Nothing could be traded, so you get a green 1-chip."));
		} else {
			d.addOption("No trade");
			ask(d);
		}
	}

	private void lessIsMore() {
		int[] sums = new int[players.size()];
		int lowest = Integer.MAX_VALUE;
		for (int i = 0; i < players.size(); i++) {
			ArrayList<Chip> drawn = players.get(i).getBag().draw(5);
			for (Chip c : drawn) {
				sums[i] += c.getValue();
			}
			players.get(i).getBag().addAll(drawn);
			lowest = Math.min(lowest, sums[i]);
		}
		String result = "";
		for (int i = 0; i < players.size(); i++) {
			Player p = players.get(i);
			if (sums[i] == lowest) {
				give(p, ChipColor.BLUE, 2);
				result += p.getName() + " drew " + sums[i] + " and gets a blue 2-chip.  ";
			} else {
				p.addRubies(1);
				result += p.getName() + " drew " + sums[i] + " and gets a ruby.  ";
			}
		}
		ask(notice(null, card.getTitle(), result));
	}

	private void addChipChoice(PendingDecision d, ChipColor color, int value) {
		if (canGive(color, value)) {
			d.addChipOption(color.getLabel() + " " + value + "-chip", new Chip(color, value), null);
		}
	}

	public void startBrewing() {
		if (phase != Phase.ROUND_START || hasDecision()) {
			return;
		}
		phase = Phase.BREWING;
		setScreen("Brewing");
	}

	public boolean canDraw(Player p) {
		if (phase != Phase.BREWING || finishingBrew || hasDecision() || p.isDone()) {
			return false;
		}
		return !(round == LAST_ROUND && p.hasRevealed());
	}

	public boolean canStop(Player p) {
		return phase == Phase.BREWING && !finishingBrew && !hasDecision() && !p.isDone();
	}

	public boolean canUseFlask(Player p) {
		Chip last = p.getPot().getLastChip();
		return canStop(p) && p.isFlaskFull() && last != null && last.getColor() == ChipColor.WHITE;
	}

	public void drawChip(Player p) {
		if (!canDraw(p)) {
			return;
		}
		placeChip(p, p.getBag().draw());
		if (round == LAST_ROUND) {
			p.setRevealed(true);
			checkStirWave();
		}
	}

	public void stopDrawing(Player p) {
		if (!canStop(p)) {
			return;
		}
		p.stop();
		if (round == LAST_ROUND) {
			checkStirWave();
		}
	}

	public void useFlask(Player p) {
		if (!canUseFlask(p)) {
			return;
		}
		p.getBag().add(p.getPot().removeLast());
		p.setFlaskFull(false);
	}

	private void placeChip(Player p, Chip chip) {
		Pot pot = p.getPot();
		int move = chip.getValue();
		for (IngredientBook book : books.values()) {
			move += book.bonusMove(pot, chip);
		}
		if (chip.getColor() == ChipColor.ORANGE && card == FortuneCard.PUMPKIN_PARTY) {
			move++;
		}
		int space = pot.place(chip, move);

		IngredientBook book = books.get(chip.getColor());
		if (book != null) {
			book.onPlaced(this, p, chip, space);
		}
		if (pot.getWhiteTotal() > getWhiteLimit()) {
			p.explode();
		}

		if (card == FortuneCard.WELL_STIRRED && chip.getColor() == ChipColor.WHITE && !p.hasReturnedWhite()) {
			p.setReturnedWhite();
			PendingDecision d = new PendingDecision(PendingDecision.WELL_STIRRED, p, card.getTitle(),
					"You drew your first white chip (" + chip + "). Put it back into your bag?");
			d.addOption("Put it back");
			d.addOption("Keep it");
			ask(d);
		}
		if (card == FortuneCard.SECOND_CHANCE && !p.usedSecondChance() && pot.getChips().size() == 5) {
			p.setUsedSecondChance();
			PendingDecision d = new PendingDecision(PendingDecision.SECOND_CHANCE, p, card.getTitle(),
					"You placed your first 5 chips. Keep going, or put them all back and start over?");
			d.addOption("Keep going");
			d.addOption("Start over");
			ask(d);
		}
	}

	// In the last round everyone reveals one chip at a time.
	// Once every player still brewing has revealed, the next chip can be drawn.
	private void checkStirWave() {
		for (Player p : players) {
			if (!p.isDone() && !p.hasRevealed()) {
				return;
			}
		}
		for (Player p : players) {
			p.setRevealed(false);
		}
	}

	public boolean isBrewingOver() {
		for (Player p : players) {
			if (!p.isDone()) {
				return false;
			}
		}
		return phase == Phase.BREWING;
	}

	public void finishBrewing() {
		if (!isBrewingOver() || hasDecision() || finishingBrew) {
			return;
		}
		finishingBrew = true;
		if (card == FortuneCard.STRONG_INGREDIENT) {
			for (Player p : turnOrder()) {
				if (!p.isExploded() && !p.getPot().isFull() && p.getBag().size() > 0) {
					ArrayList<Chip> drawn = p.getBag().draw(5);
					PendingDecision d = new PendingDecision(PendingDecision.STRONG_INGREDIENT, p, card.getTitle(),
							"You stopped in time, so you drew 5 more chips. You may place one of them in your pot.");
					for (Chip c : drawn) {
						d.addChipOption("Place " + c, c, null);
					}
					d.addOption("Place none");
					p.getBag().addAll(drawn);
					ask(d);
				}
			}
		}
		if (!hasDecision()) {
			startEvaluation();
		}
	}

	private void startEvaluation() {
		finishingBrew = false;
		phase = Phase.EVALUATION;
		evalStep = BONUS_DIE;
		lastRoller = null;
		lastRoll = -1;
		rollers.clear();

		int best = -1;
		for (Player p : players) {
			p.setScoringSpace(p.getPot().getScoringSpace());
			if (!p.isExploded()) {
				best = Math.max(best, p.getScoringSpace());
			}
		}
		for (Player p : turnOrder()) {
			if (!p.isExploded() && p.getScoringSpace() == best) {
				rollers.add(p);
				if (card == FortuneCard.POT_IS_FULL) {
					rollers.add(p);
				}
			}
		}

		setScreen("Evaluation");
		if (rollers.isEmpty()) {
			runChipActions();
		}
	}

	public void rollDie() {
		if (phase != Phase.EVALUATION || evalStep != BONUS_DIE || rollers.isEmpty() || hasDecision()) {
			return;
		}
		lastRoller = rollers.remove();
		lastRoll = rollFor(lastRoller);
		if (rollers.isEmpty()) {
			runChipActions();
		}
	}

	private int rollFor(Player p) {
		int face = die.roll();
		if (face == BonusDie.TWO_POINTS) {
			p.addScore(2);
		} else if (face == BonusDie.DROPLET) {
			p.getPot().moveDroplet(1);
		} else if (face == BonusDie.RUBY) {
			p.addRubies(1);
		} else if (face == BonusDie.PUMPKIN) {
			give(p, ChipColor.ORANGE, 1);
		} else {
			p.addScore(1);
		}
		return face;
	}

	private void runChipActions() {
		evalStep = CHIP_ACTIONS;
		for (Player p : turnOrder()) {
			books.get(ChipColor.BLACK).onEvaluate(this, p);
			books.get(ChipColor.GREEN).onEvaluate(this, p);
			books.get(ChipColor.PURPLE).onEvaluate(this, p);

			if (card == FortuneCard.SCHADENFREUDE && p.isExploded()) {
				Player left = getLeftOf(p);
				PendingDecision d = new PendingDecision(PendingDecision.SCHADENFREUDE, left, card.getTitle(),
						p.getName() + "'s pot exploded, so you get any one 2-chip.");
				for (ChipColor color : BOOK_COLORS) {
					addChipChoice(d, color, 2);
				}
				if (d.getChipOptionCount() > 0) {
					ask(d);
				}
			}
		}
		if (!hasDecision()) {
			scoreRubies();
		}
	}

	private void scoreRubies() {
		evalStep = RUBIES;
		for (Player p : players) {
			if (PotTrack.hasRuby(p.getScoringSpace())) {
				p.addRubies(card == FortuneCard.EXTRA_BRIGHT ? 2 : 1);
				if (card == FortuneCard.LUCKY_DEVIL) {
					p.addScore(2);
				}
			}
			if (card == FortuneCard.SEASONED_PERFECTLY && p.getPot().getWhiteTotal() == 7) {
				p.getPot().moveDroplet(1);
			}
		}
		scorePoints();
	}

	// Safe pots get points and coins. Exploded pots have to pick one on the evaluation screen.
	private void scorePoints() {
		evalStep = POINTS;
		for (Player p : players) {
			if (!p.isExploded()) {
				p.addScore(PotTrack.getPoints(p.getScoringSpace()));
				p.setCoins(PotTrack.getCoins(p.getScoringSpace()));
				p.chooseReward(true);
			}
		}
		checkPointsDone();
	}

	public void chooseExplodedReward(Player p, boolean points) {
		if (phase != Phase.EVALUATION || evalStep != POINTS || !p.isExploded() || p.hasChosenReward()) {
			return;
		}
		if (points) {
			p.addScore(PotTrack.getPoints(p.getScoringSpace()));
		} else {
			p.setCoins(PotTrack.getCoins(p.getScoringSpace()));
		}
		p.chooseReward(points);
		checkPointsDone();
	}

	private void checkPointsDone() {
		for (Player p : players) {
			if (!p.hasChosenReward()) {
				return;
			}
		}
		evalStep = FINISHED;
		if (card == FortuneCard.MAGIC_POTION) {
			for (Player p : players) {
				p.setFlaskFull(true);
			}
		}
	}

	public void finishEvaluation() {
		if (phase != Phase.EVALUATION || evalStep != FINISHED || hasDecision()) {
			return;
		}
		if (round == LAST_ROUND) {
			endGame();
		} else {
			phase = Phase.SHOP;
			shopTurn = 0;
			cart.clear();
			setScreen("Shop");
		}
	}

	public Player getShopper() {
		return players.get((startPlayer + shopTurn) % players.size());
	}

	// returns why the chip can't be added, or null if it worked
	public String addToCart(ChipColor color, int value) {
		Player p = getShopper();
		IngredientBook book = books.get(color);
		if (phase != Phase.SHOP || book == null || !book.sells(value)) {
			return null;
		}
		if (!book.isUnlocked(round)) {
			return "The " + book.getName() + " book opens in round " + book.getUnlockRound() + ".";
		}
		if (cart.size() + p.getBought().size() >= 2) {
			return "You can only buy 2 chips each round.";
		}
		if (p.getBought().contains(color)) {
			return "You already bought a " + color.getLabel().toLowerCase() + " chip. Your 2 chips have to be different colors.";
		}
		for (Chip c : cart) {
			if (c.getColor() == color) {
				return "Your 2 chips have to be different colors.";
			}
		}
		if (!supply.has(color, value)) {
			return "There are no " + color.getLabel().toLowerCase() + " " + value + "-chips left.";
		}
		if (getCartTotal() + book.getPrice(value) > p.getCoins()) {
			return "You don't have enough coins for that.";
		}
		cart.add(new Chip(color, value));
		return null;
	}

	public void removeFromCart(int index) {
		if (index >= 0 && index < cart.size()) {
			cart.remove(index);
		}
	}

	public void clearCart() {
		cart.clear();
	}

	public void buyCart() {
		Player p = getShopper();
		for (Chip c : cart) {
			Chip bought = supply.take(c.getColor(), c.getValue());
			if (bought != null) {
				p.setCoins(p.getCoins() - books.get(c.getColor()).getPrice(c.getValue()));
				p.getBag().add(bought);
				p.getBought().add(c.getColor());
			}
		}
		cart.clear();
	}

	public String moveDropletWithRubies() {
		Player p = getShopper();
		if (p.getRubies() < 2) {
			return "Moving your droplet costs 2 rubies.";
		}
		p.addRubies(-2);
		p.getPot().moveDroplet(1);
		return null;
	}

	public String refillFlaskWithRubies() {
		Player p = getShopper();
		if (p.isFlaskFull()) {
			return "Your flask is already full.";
		}
		if (p.getRubies() < 2) {
			return "Refilling your flask costs 2 rubies.";
		}
		p.addRubies(-2);
		p.setFlaskFull(true);
		return null;
	}

	public void finishShopping() {
		if (phase != Phase.SHOP) {
			return;
		}
		buyCart();
		shopTurn++;
		if (shopTurn >= players.size()) {
			endTurn();
		} else {
			setScreen("Shop");
		}
	}

	private void endTurn() {
		for (Player p : players) {
			p.getPot().emptyInto(p.getBag());
			p.setCoins(0);
		}
		startPlayer = (startPlayer + 1) % players.size();
		startTurn();
	}

	// On the last turn every 5 coins and every 2 rubies is worth 1 point
	private void endGame() {
		for (Player p : players) {
			p.addScore(p.getCoins() / 5 + p.getRubies() / 2);
			p.setCoins(p.getCoins() % 5);
			p.addRubies(-(p.getRubies() / 2) * 2);
		}
		phase = Phase.GAME_OVER;
		setScreen("GameOver");
	}

	// Highest score first. Ties go to whoever got further in their last pot.
	public ArrayList<Player> getStandings() {
		ArrayList<Player> order = new ArrayList<>(players);
		for (int i = 1; i < order.size(); i++) {
			Player p = order.get(i);
			int j = i - 1;
			while (j >= 0 && ranksAbove(p, order.get(j))) {
				order.set(j + 1, order.get(j));
				j--;
			}
			order.set(j + 1, p);
		}
		return order;
	}

	private boolean ranksAbove(Player a, Player b) {
		if (a.getScore() != b.getScore()) {
			return a.getScore() > b.getScore();
		}
		return a.getScoringSpace() > b.getScoringSpace();
	}

	public ArrayList<Player> getWinners() {
		ArrayList<Player> order = getStandings();
		ArrayList<Player> winners = new ArrayList<>();
		for (Player p : order) {
			if (!ranksAbove(order.get(0), p)) {
				winners.add(p);
			}
		}
		return winners;
	}

	public void ask(PendingDecision d) {
		decisions.add(d);
	}

	private PendingDecision notice(Player p, String title, String message) {
		PendingDecision d = new PendingDecision(PendingDecision.NOTICE, p, title, message);
		d.addOption("OK");
		return d;
	}

	public boolean hasDecision() {
		return !decisions.isEmpty();
	}

	public PendingDecision peekDecision() {
		return decisions.peek();
	}

	public void resolveDecision(int option) {
		PendingDecision d = decisions.poll();
		if (d == null) {
			return;
		}
		Player p = d.getPlayer();
		boolean pickedChip = option < d.getChipOptionCount();
		int lastOption = d.getOptions().size() - 1;

		switch (d.getType()) {
			case PendingDecision.GREEN_CHIPS:
				if (option < lastOption) {
					p.addRubies(-(option + 1));
					p.getPot().moveDroplet(option + 1);
				}
				break;
			case PendingDecision.PURPLE_CHIPS:
				if (pickedChip) {
					Chip old = d.getChip(option);
					Chip upgrade = d.getUpgrade(option);
					Chip removed = p.getPot().removeChip(old.getColor(), old.getValue());
					if (removed != null && give(p, upgrade.getColor(), upgrade.getValue())) {
						supply.giveBack(removed);
					} else if (removed != null) {
						p.getBag().add(removed);
					}
				}
				break;
			case PendingDecision.GOOD_START:
				p.getPot().setRats(p.getPot().getRats() - option);
				p.addRubies(option);
				break;
			case PendingDecision.OPPORTUNE_MOMENT:
				if (pickedChip) {
					Chip old = d.getChip(option);
					Chip upgrade = d.getUpgrade(option);
					Chip removed = p.getBag().remove(old.getColor(), old.getValue());
					if (removed != null) {
						supply.giveBack(removed);
						give(p, upgrade.getColor(), upgrade.getValue());
					}
				}
				break;
			case PendingDecision.CHOOSE_WISELY:
				if (option == 0) {
					p.getPot().moveDroplet(2);
				} else {
					give(p, ChipColor.PURPLE, 1);
				}
				break;
			case PendingDecision.CHOOSE_ONE:
				if (pickedChip) {
					give(p, d.getChip(option).getColor(), d.getChip(option).getValue());
				} else {
					p.addRubies(3);
				}
				break;
			case PendingDecision.RAT_FRIENDS:
				if (pickedChip) {
					give(p, d.getChip(option).getColor(), d.getChip(option).getValue());
				} else {
					p.addScore(p.getPot().getRats());
				}
				break;
			case PendingDecision.WHEEL_AND_DEAL:
				if (pickedChip && give(p, d.getChip(option).getColor(), 1)) {
					p.addRubies(-1);
				}
				break;
			case PendingDecision.JUST_IN_TIME:
				if (option == 0) {
					p.addScore(4);
				} else {
					Chip white = p.getBag().remove(ChipColor.WHITE, 1);
					if (white != null) {
						supply.giveBack(white);
					}
				}
				break;
			case PendingDecision.WELL_STIRRED:
				if (option == 0) {
					p.getBag().add(p.getPot().removeLast());
				}
				break;
			case PendingDecision.SECOND_CHANCE:
				if (option == 1) {
					p.getPot().returnChips(p.getBag());
					p.startBrewingOver();
				}
				break;
			case PendingDecision.STRONG_INGREDIENT:
				if (pickedChip) {
					Chip chip = p.getBag().remove(d.getChip(option).getColor(), d.getChip(option).getValue());
					if (chip != null) {
						placeChip(p, chip);
					}
				}
				break;
			case PendingDecision.SCHADENFREUDE:
				if (pickedChip) {
					give(p, d.getChip(option).getColor(), d.getChip(option).getValue());
				}
				break;
			default:
				break;
		}

		if (!hasDecision()) {
			if (finishingBrew) {
				startEvaluation();
			} else if (phase == Phase.EVALUATION && evalStep == CHIP_ACTIONS) {
				scoreRubies();
			}
		}
	}

	// Takes a chip from the supply and puts it in the player's bag, if its book is open and there are any left
	public boolean give(Player p, ChipColor color, int value) {
		if (!canGive(color, value)) {
			return false;
		}
		p.getBag().add(supply.take(color, value));
		return true;
	}

	private boolean canGive(ChipColor color, int value) {
		return isUnlocked(color) && supply.has(color, value);
	}

	public boolean isUnlocked(ChipColor color) {
		IngredientBook book = books.get(color);
		return book == null || book.isUnlocked(round);
	}

	private String listChips(ArrayList<Chip> chips) {
		String text = "";
		for (int i = 0; i < chips.size(); i++) {
			text += (i > 0 ? ", " : "") + chips.get(i);
		}
		return text.isEmpty() ? "nothing" : text;
	}

	public TurnOrder turnOrder() {
		return new TurnOrder(players, startPlayer);
	}

	// players sit in setup order, going clockwise
	public Player getLeftOf(Player p) {
		return players.get((players.indexOf(p) + 1) % players.size());
	}

	public Player getRightOf(Player p) {
		return players.get((players.indexOf(p) + players.size() - 1) % players.size());
	}

	public int getLeaderScore() {
		int best = 0;
		for (Player p : players) {
			best = Math.max(best, p.getScore());
		}
		return best;
	}

	public int getWhiteLimit() {
		return card == FortuneCard.LIVING_IN_LUXURY ? 9 : 7;
	}

	public int getCartTotal() {
		int total = 0;
		for (Chip c : cart) {
			total += books.get(c.getColor()).getPrice(c.getValue());
		}
		return total;
	}

	public ArrayList<Player> getPlayers() {
		return players;
	}

	public Player getPlayer(PlayerColor color) {
		for (Player p : players) {
			if (p.getColor() == color) {
				return p;
			}
		}
		return null;
	}

	public Player getStartPlayer() {
		return players.get(startPlayer);
	}

	public int getRound() {
		return round;
	}

	public Phase getPhase() {
		return phase;
	}

	public FortuneCard getCard() {
		return card;
	}

	public IngredientBook getBook(ChipColor color) {
		return books.get(color);
	}

	public Supply getSupply() {
		return supply;
	}

	public int getEvalStep() {
		return evalStep;
	}

	public Player getNextRoller() {
		return rollers.peek();
	}

	public Player getLastRoller() {
		return lastRoller;
	}

	public int getLastRoll() {
		return lastRoll;
	}

	public ArrayList<Chip> getCart() {
		return cart;
	}
}
