public abstract class IngredientBook {

	private ChipColor color;
	private String name;
	private int unlockRound;
	private int[] prices;

	public IngredientBook(ChipColor color, String name, int unlockRound, int oneChip, int twoChip, int fourChip) {
		this.color = color;
		this.name = name;
		this.unlockRound = unlockRound;
		prices = new int[] { 0, oneChip, twoChip, 0, fourChip };
	}

	public ChipColor getColor() {
		return color;
	}

	public String getName() {
		return name;
	}

	public boolean isUnlocked(int round) {
		return round >= unlockRound;
	}

	public int getUnlockRound() {
		return unlockRound;
	}

	public boolean sells(int value) {
		return value >= 1 && value <= 4 && prices[value] > 0;
	}

	public int getPrice(int value) {
		return sells(value) ? prices[value] : -1;
	}

	public int bonusMove(Pot pot, Chip chip) {
		return 0;
	}

	public void onPlaced(GameState game, Player player, Chip chip, int space) {
	}

	public void onEvaluate(GameState game, Player player) {
	}
}
