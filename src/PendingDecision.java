import java.util.ArrayList;

// A choice a player has to make before the game can keep going.
// The screen shows it as a pop-up, then calls GameState.resolveDecision with the option they picked.
public class PendingDecision {

	public static final int NOTICE = 0;
	public static final int GREEN_CHIPS = 1;
	public static final int PURPLE_CHIPS = 2;
	public static final int GOOD_START = 3;
	public static final int OPPORTUNE_MOMENT = 4;
	public static final int CHOOSE_WISELY = 5;
	public static final int CHOOSE_ONE = 6;
	public static final int RAT_FRIENDS = 7;
	public static final int WHEEL_AND_DEAL = 8;
	public static final int JUST_IN_TIME = 9;
	public static final int WELL_STIRRED = 10;
	public static final int SECOND_CHANCE = 11;
	public static final int STRONG_INGREDIENT = 12;
	public static final int SCHADENFREUDE = 13;

	private int type;
	private Player player;
	private String title;
	private String message;
	private ArrayList<String> options = new ArrayList<>();

	// Chip choices line up with the first options: chips.get(i) is traded or taken for option i,
	// and upgrades.get(i) is what it turns into (only used for trades)
	private ArrayList<Chip> chips = new ArrayList<>();
	private ArrayList<Chip> upgrades = new ArrayList<>();

	public PendingDecision(int type, Player player, String title, String message) {
		this.type = type;
		this.player = player;
		this.title = title;
		this.message = message;
	}

	public void addOption(String option) {
		options.add(option);
	}

	public void addChipOption(String option, Chip chip, Chip upgrade) {
		options.add(option);
		chips.add(chip);
		upgrades.add(upgrade);
	}

	public int getType() {
		return type;
	}

	public Player getPlayer() {
		return player;
	}

	public String getTitle() {
		return title;
	}

	public String getMessage() {
		return message;
	}

	public ArrayList<String> getOptions() {
		return options;
	}

	public int getChipOptionCount() {
		return chips.size();
	}

	public Chip getChip(int option) {
		return chips.get(option);
	}

	public Chip getUpgrade(int option) {
		return upgrades.get(option);
	}
}
