// Set 4: a blue chip on a ruby space is worth 1, 2 or 4 points right away
public class CrowSkullBook extends IngredientBook {

	public CrowSkullBook() {
		super(ChipColor.BLUE, "Crow Skull", 1, 5, 10, 19);
	}

	public void onPlaced(GameState game, Player player, Chip chip, int space) {
		if (PotTrack.hasRuby(space)) {
			player.addScore(chip.getValue());
		}
	}
}
