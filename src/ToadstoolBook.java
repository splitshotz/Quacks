// Set 4: once a red chip is in the pot, every white 1-chip drawn after it moves 2 spaces
public class ToadstoolBook extends IngredientBook {

	public ToadstoolBook() {
		super(ChipColor.RED, "Toadstool", 1, 7, 11, 17);
	}

	public int bonusMove(Pot pot, Chip chip) {
		if (chip.is(ChipColor.WHITE, 1) && pot.count(ChipColor.RED) > 0) {
			return 1;
		}
		return 0;
	}
}
