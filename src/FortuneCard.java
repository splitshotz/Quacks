// The 24 Fortune Teller cards. Purple cards happen right away at the start of the round,
// blue cards change the rules for the whole round. GameState does what each card says.
public enum FortuneCard {
	A_GOOD_START("A Good Start", "Use your rat tails OR trade 1-3 of them for that many rubies.", false),
	OPPORTUNE_MOMENT("An Opportune Moment", "Draw 4 chips. Trade 1 for the next bigger chip of its color. If you can't, take a Green 1.", false),
	RAT_INFESTATION("Rat Infestation", "Rat tails x2 this round.", false),
	CHOOSE_WISELY("Choose Wisely", "Droplet +2 OR take a purple chip.", false),
	CHOOSE_ONE("You Only Get to Choose One", "Take a Black 1 OR any 2-chip OR 3 rubies.", false),
	ROLL_THE_DIE("Roll the Die", "Everyone rolls the bonus die once.", false),
	BEGINNERS_BONUS("Beginner's Bonus", "Fewest points gets a Green 1.", false),
	RATS_ARE_FRIENDS("Rats are your Friends", "Take any 4-chip OR 1 point per rat tail.", false),
	WHEEL_AND_DEAL("Wheel and Deal", "Trade 1 ruby for a 1-chip (not purple or black).", false),
	LESS_IS_MORE("Less is More", "Everyone draws 5 chips. Lowest total gets a Blue 2. Everyone else gets 1 ruby.", false),
	JUST_IN_TIME("Just in Time", "Take 4 points OR remove a White 1 from your bag.", false),
	POT_FILLING_UP("The Pot is Filling Up", "Droplet +1.", false),
	CHARITY("Charity", "Fewest rubies gets 1 ruby.", false),
	POT_IS_FULL("The Pot is Full", "Roll the bonus die twice.", true),
	WELL_STIRRED("Well Stirred", "You can put your first white chip back.", true),
	LIVING_IN_LUXURY("Living in Luxury", "White limit is 9.", true),
	SECOND_CHANCE("A Second Chance", "After 5 chips, keep going OR start over.", true),
	STRONG_INGREDIENT("Strong Ingredient", "If you stopped safe, draw 5 chips and place 1.", true),
	SEASONED_PERFECTLY("Seasoned Perfectly", "Whites at exactly 7: droplet +1.", true),
	SCHADENFREUDE("Schadenfreude", "If you explode, the player on your left gets a 2-chip.", true),
	EXTRA_BRIGHT("It's Shining Extra Bright", "Ruby spaces give 2 rubies.", true),
	LUCKY_DEVIL("Lucky Devil", "Ruby spaces give 2 extra points, even if you explode.", true),
	PUMPKIN_PARTY("Pumpkin Patch Party", "Orange chips move 1 extra space.", true),
	MAGIC_POTION("Magic Potion", "All flasks refill at the end of the round.", true);

	private final String title;
	private final String text;
	private final boolean blue;

	FortuneCard(String title, String text, boolean blue) {
		this.title = title;
		this.text = text;
		this.blue = blue;
	}

	public String getTitle() {
		return title;
	}

	public String getText() {
		return text;
	}

	public boolean isBlue() {
		return blue;
	}
}
