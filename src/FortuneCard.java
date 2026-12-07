public enum FortuneCard {
	A_GOOD_START("Use your rat tails OR trade 1-3 of them for that many rubies.", false),
	OPPORTUNE_MOMENT("Draw 4 chips. Trade 1 for the next bigger chip of its color. If you can't, take a Green 1.", false),
	RAT_INFESTATION("Rat tails x2 this round.", false),
	CHOOSE_WISELY("Droplet +2 OR take a purple chip.", false),
	CHOOSE_ONE("Take a Black 1 OR any 2-chip OR 3 rubies.", false),
	ROLL_THE_DIE("Everyone rolls the bonus die once.", false),
	BEGINNERS_BONUS("Fewest points gets a Green 1.", false),
	RATS_ARE_FRIENDS("Take any 4-chip OR 1 point per rat tail.", false),
	WHEEL_AND_DEAL("Trade 1 ruby for a 1-chip (not purple or black).", false),
	LESS_IS_MORE("Everyone draws 5 chips. Lowest total gets a Blue 2. Everyone else gets 1 ruby.", false),
	JUST_IN_TIME("Take 4 points OR remove a White 1 from your bag.", false),
	POT_FILLING_UP("Droplet +1.", false),
	CHARITY("Fewest rubies gets 1 ruby.", false),
	POT_IS_FULL("Roll the bonus die twice.", true),
	WELL_STIRRED("You can put your first white chip back.", true),
	LIVING_IN_LUXURY("White limit is 9.", true),
	SECOND_CHANCE("After 5 chips, keep going OR start over.", true),
	STRONG_INGREDIENT("If you stopped safe, draw 5 chips and place 1.", true),
	SEASONED_PERFECTLY("Whites at exactly 7: droplet +1.", true),
	SCHADENFREUDE("If you explode, the player on your left gets a 2-chip.", true),
	EXTRA_BRIGHT("Ruby spaces give 2 rubies.", true),
	LUCKY_DEVIL("Ruby spaces give 2 extra points, even if you explode.", true),
	PUMPKIN_PARTY("Orange chips move 1 extra space.", true),
	MAGIC_POTION("All flasks refill at the end of the round.", true);

	private final String text;
	private final boolean blue;

	FortuneCard(String text, boolean blue) {
		this.text = text;
		this.blue = blue;
	}

	public String getText() {
		return text;
	}

	public boolean isBlue() {
		return blue;
	}
}
