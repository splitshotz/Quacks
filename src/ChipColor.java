public enum ChipColor {
	WHITE("White"), ORANGE("Orange"), GREEN("Green"), BLUE("Blue"),
	RED("Red"), YELLOW("Yellow"), PURPLE("Purple"), BLACK("Black");

	private final String label;

	ChipColor(String label) {
		this.label = label;
	}

	public String getLabel() {
		return label;
	}
}
