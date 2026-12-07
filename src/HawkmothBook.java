// 3-4 player book: more black chips than a neighbor moves your droplet, beating both also gives a ruby
public class HawkmothBook extends IngredientBook {

	public HawkmothBook() {
		super(ChipColor.BLACK, "Hawkmoth", 1, 10, 0, 0);
	}

	public void onEvaluate(GameState game, Player player) {
		int mine = player.getPot().count(ChipColor.BLACK);
		if (mine == 0) {
			return;
		}
		boolean beatsLeft = mine > game.getLeftOf(player).getPot().count(ChipColor.BLACK);
		boolean beatsRight = mine > game.getRightOf(player).getPot().count(ChipColor.BLACK);
		if (beatsLeft || beatsRight) {
			player.getPot().moveDroplet(1);
		}
		if (beatsLeft && beatsRight) {
			player.addRubies(1);
		}
	}
}
