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
