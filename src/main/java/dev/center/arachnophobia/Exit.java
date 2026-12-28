package dev.center.arachnophobia;

/** How a great spider goes: still seconds it still stands and sways, fall seconds it takes to come down, over: 0 flat on its belly, .5 on its side, 1 on its back; rear: how far it lifts its front before; lift: it rises first; twitch and curl: what the legs do afterwards. */
public record Exit(double still, double fall, double over, double rear, double sway, double lift, double twitch, double curl) {
	private static final Exit PLAIN = new Exit(0, .42, 1, 0, 0, 0, 1, 1);
	public static Exit of(Kind k) {
		return switch (k) {
			case EMPEROR -> new Exit(.7, .35, 0, -.5, .05, 0, .4, .3); case COLOSSUS -> new Exit(1.4, .7, .5, .1, .14, 0, .2, .5); case REAPER -> new Exit(.5, 1.1, 0, .7, 0, .5, 0, .1);
			case THOUSAND -> new Exit(.2, .3, 1, 0, .3, 0, 3, 1); case HIVE -> new Exit(1.1, .9, 0, -.2, .08, 0, .8, .2); case SKULLBACK -> new Exit(.9, .25, 0, .25, .2, 0, 0, 0);
			case BROODMOTHER -> new Exit(1.2, .5, 1, .8, .1, 0, 1.6, 1); case TWIN -> new Exit(1.3, .6, .5, 0, .34, 0, 1, .7); case ABYSS -> new Exit(.3, 1.6, 0, .3, .04, 1.1, .2, .9);
			case BONEKING -> new Exit(1.5, .3, 0, .45, .05, 0, 0, 0); case LEVIATHAN -> new Exit(1.0, 1.4, 1, .2, .1, .6, .3, .4); case SLEEPER -> new Exit(1.8, 1.2, 0, -.15, .02, 0, 0, .15);
			case VOIDMOTHER -> new Exit(1.4, 1.3, 1, .9, .16, 1.4, 2.2, 1); case ANTQUEEN -> new Exit(1.0, .5, .5, .5, .12, 0, 1.8, .8); case MANTISDRAGON -> new Exit(1.6, .45, .5, 1.0, .06, 0, .5, .3);
			default -> PLAIN;
		};
	}
	/** Ticks until it hits the ground, and until nothing is left of it. */
	public int hit() { return (int) ((still + fall * .8) * 20); }
	public int end() { return hit() + 52; }
}
