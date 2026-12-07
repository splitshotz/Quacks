import java.util.ArrayList;
import java.util.Random;

public class Player {

	private String name;
	private PlayerColor color;
	private Bag bag;
	private Pot pot = new Pot();
	private int score;
	private int rubies = 1;
	private boolean flaskFull = true;

	// reset every round
	private boolean stopped;
	private boolean exploded;
	private boolean revealed;
	private boolean whiteReturned;
	private boolean secondChanceUsed;
	private int scoringSpace;
	private int coins;
	private boolean rewardChosen;
	private boolean tookPoints;
	private ArrayList<ChipColor> bought = new ArrayList<>();

	public Player(String name, PlayerColor color, Random rand) {
		this.name = name;
		this.color = color;
		bag = new Bag(rand);
	}

	public void startRound() {
		stopped = false;
		exploded = false;
		revealed = false;
		whiteReturned = false;
		secondChanceUsed = false;
		rewardChosen = false;
		tookPoints = false;
		coins = 0;
		bought.clear();
	}

	public void startBrewingOver() {
		stopped = false;
		exploded = false;
	}

	public boolean isDone() {
		return stopped || exploded || pot.isFull() || bag.size() == 0;
	}

	public String getName() {
		return name;
	}

	public PlayerColor getColor() {
		return color;
	}

	public Bag getBag() {
		return bag;
	}

	public Pot getPot() {
		return pot;
	}

	public int getScore() {
		return score;
	}

	public void addScore(int amount) {
		score += amount;
	}

	public int getRubies() {
		return rubies;
	}

	public void addRubies(int amount) {
		rubies += amount;
	}

	public boolean isFlaskFull() {
		return flaskFull;
	}

	public void setFlaskFull(boolean full) {
		flaskFull = full;
	}

	public void stop() {
		stopped = true;
	}

	public boolean hasStopped() {
		return stopped;
	}

	public void explode() {
		exploded = true;
	}

	public boolean isExploded() {
		return exploded;
	}

	public boolean hasRevealed() {
		return revealed;
	}

	public void setRevealed(boolean revealed) {
		this.revealed = revealed;
	}

	public boolean hasReturnedWhite() {
		return whiteReturned;
	}

	public void setReturnedWhite() {
		whiteReturned = true;
	}

	public boolean usedSecondChance() {
		return secondChanceUsed;
	}

	public void setUsedSecondChance() {
		secondChanceUsed = true;
	}

	public int getScoringSpace() {
		return scoringSpace;
	}

	public void setScoringSpace(int space) {
		scoringSpace = space;
	}

	public int getCoins() {
		return coins;
	}

	public void setCoins(int coins) {
		this.coins = coins;
	}

	public boolean hasChosenReward() {
		return rewardChosen;
	}

	public boolean tookPoints() {
		return tookPoints;
	}

	public void chooseReward(boolean points) {
		rewardChosen = true;
		tookPoints = points;
	}

	public ArrayList<ChipColor> getBought() {
		return bought;
	}
}
