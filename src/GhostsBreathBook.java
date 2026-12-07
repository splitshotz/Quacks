import java.util.ArrayList;

// Set 4: purple chips let you trade a chip in your pot for a bigger one of the same color
//   1 purple: a 1-chip for a 2-chip, 2 purple: a 2-chip for a 4-chip, 3 or more: a 1-chip for a 4-chip
// You can always use a lower action instead.
public class GhostsBreathBook extends IngredientBook {

	private static final ChipColor[] TRADEABLE = { ChipColor.GREEN, ChipColor.BLUE, ChipColor.RED, ChipColor.YELLOW };

	public GhostsBreathBook() {
		super(ChipColor.PURPLE, "Ghost's Breath", 3, 11, 0, 0);
	}

	public void onEvaluate(GameState game, Player player) {
		int purples = player.getPot().count(ChipColor.PURPLE);
		if (purples == 0) {
			return;
		}
		PendingDecision d = new PendingDecision(PendingDecision.PURPLE_CHIPS, player, "Ghost's Breath",
				"Purple chips in your pot: " + purples + ". Pick a chip in your pot to trade up, it goes straight into your bag.");
		for (ChipColor color : TRADEABLE) {
			addTrade(game, player, d, color, 1, 2);
			if (purples >= 2) {
				addTrade(game, player, d, color, 2, 4);
			}
			if (purples >= 3) {
				addTrade(game, player, d, color, 1, 4);
			}
		}
		if (d.getChipOptionCount() == 0) {
			return;
		}
		d.addOption("Skip");
		game.ask(d);
	}

	private void addTrade(GameState game, Player player, PendingDecision d, ChipColor color, int from, int to) {
		if (!game.isUnlocked(color) || !game.getSupply().has(color, to)) {
			return;
		}
		for (Chip c : player.getPot().getChips()) {
			if (c.is(color, from)) {
				d.addChipOption(color.getLabel() + " " + from + " > " + to, c, new Chip(color, to));
				return;
			}
		}
	}
}
