import java.util.ArrayList;

// Set 4: for each green chip on the last or next to last spot, you may pay 1 ruby to move your droplet
public class GardenSpiderBook extends IngredientBook {

	public GardenSpiderBook() {
		super(ChipColor.GREEN, "Garden Spider", 1, 4, 8, 14);
	}

	public void onEvaluate(GameState game, Player player) {
		ArrayList<Chip> chips = player.getPot().getChips();
		int greens = 0;
		for (int i = Math.max(0, chips.size() - 2); i < chips.size(); i++) {
			if (chips.get(i).getColor() == ChipColor.GREEN) {
				greens++;
			}
		}
		int most = Math.min(greens, player.getRubies());
		if (most == 0) {
			return;
		}
		PendingDecision d = new PendingDecision(PendingDecision.GREEN_CHIPS, player, "Garden Spider",
				"Green chips at the end of your pot: " + greens + ". Pay 1 ruby for each space you want to move your droplet.");
		d.addOption("Pay 1 ruby");
		if (most == 2) {
			d.addOption("Pay 2 rubies");
		}
		d.addOption("Skip");
		game.ask(d);
	}
}
