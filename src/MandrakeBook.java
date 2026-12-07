// Set 4: the 1st, 2nd and 3rd yellow chip move 1, 2 and 3 extra spaces
public class MandrakeBook extends IngredientBook {

	public MandrakeBook() {
		super(ChipColor.YELLOW, "Mandrake", 2, 8, 12, 18);
	}

	public int bonusMove(Pot pot, Chip chip) {
		if (chip.getColor() != ChipColor.YELLOW) {
			return 0;
		}
		int alreadyPlaced = pot.count(ChipColor.YELLOW);
		return alreadyPlaced < 3 ? alreadyPlaced + 1 : 0;
	}
}
