// The 24 Fortune Teller cards. Purple cards happen right away at the start of the round,
// blue cards change the rules for the whole round. GameState does what each card says.
public enum FortuneCard {
	A_GOOD_START("A Good Start", "Use your rat stone normally OR pass up on 1-3 rat tails and take that many rubies instead.", false),
	OPPORTUNE_MOMENT("An Opportune Moment", "Draw 4 chips. You may trade 1 of them for the same color with the next higher value. If you can't, take a green 1-chip.", false),
	RAT_INFESTATION("Rat Infestation", "Double the number of rat tails in this round.", false),
	CHOOSE_WISELY("Choose Wisely", "Move your droplet 2 spaces forward OR take 1 purple chip.", false),
	CHOOSE_ONE("You Only Get to Choose One", "Take 1 black chip OR any one 2-chip OR 3 rubies.", false),
	ROLL_THE_DIE("Roll the Die", "Everyone rolls the bonus die once and gets the bonus shown.", false),
	BEGINNERS_BONUS("Beginner's Bonus", "The player(s) with the fewest victory points receive 1 green 1-chip.", false),
	RATS_ARE_FRIENDS("Rats are your Friends", "Take any one 4-chip OR 1 victory point for each rat tail you get this turn.", false),
	WHEEL_AND_DEAL("Wheel and Deal", "You can trade 1 ruby for any one 1-chip (not purple or black).", false),
	LESS_IS_MORE("Less is More", "All players draw 5 chips. The lowest total gets 1 blue 2-chip, everyone else gets 1 ruby.", false),
	JUST_IN_TIME("Just in Time", "Take 4 victory points OR remove 1 white 1-chip from your bag.", false),
	POT_FILLING_UP("The Pot is Filling Up", "Move your droplet 1 space forward.", false),
	CHARITY("Charity", "The player(s) with the fewest rubies receive 1 ruby.", false),
	POT_IS_FULL("The Pot is Full", "Any player who gets to roll the die this round rolls twice.", true),
	WELL_STIRRED("Well Stirred", "In this round, you may put the first white chip you draw back into the bag.", true),
	LIVING_IN_LUXURY("Living in Luxury", "The threshold for white chips is raised from 7 to 9 in this round.", true),
	SECOND_CHANCE("A Second Chance", "After your first 5 chips, choose to continue OR start the round over. Only once.", true),
	STRONG_INGREDIENT("Strong Ingredient", "If you stopped without exploding, draw up to 5 chips at the end. You may place 1 of them.", true),
	SEASONED_PERFECTLY("Seasoned Perfectly", "If your white chips total exactly 7 at the end of the round, move your droplet 1 space.", true),
	SCHADENFREUDE("Schadenfreude", "If your pot explodes this round, the player to your left gets any one 2-chip.", true),
	EXTRA_BRIGHT("It's Shining Extra Bright", "If you reach a scoring space with a ruby this round, you get an extra ruby.", true),
	LUCKY_DEVIL("Lucky Devil", "Reach a scoring space with a ruby and get 2 extra victory points, even if your pot exploded.", true),
	PUMPKIN_PARTY("Pumpkin Patch Party", "In this round, every orange chip is moved 1 extra space forward.", true),
	MAGIC_POTION("Magic Potion", "At the end of the round, all flasks get a free refill.", true);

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
