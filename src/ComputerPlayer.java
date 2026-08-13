import java.util.Random;

/**
 * ComputerPlayer.java
 * Megan McMullin
 * 2026-08-13
 *
 * Description:
 *  A player controlled by simple AI logic instead of GUI input. Adds one
 *  new capability beyond Player: chooseShot(), which works out a
 *  power/angle to fire without any human typing into a text field.
 *
 *  Strategy: on the first shot, pick a random angle in whichever
 *  direction the opponent actually is (so it's never firing the wrong
 *  way), and a random power across the whole valid range. After that,
 *  use where the PREVIOUS shot actually landed to narrow down a
 *  "too low / too high" power range, and guess randomly within
 *  whatever's left of it - the same idea as a number-guessing game
 *  that tells you "higher" or "lower" after each guess. The angle
 *  chosen on the first shot is kept for the rest of the game; only
 *  power gets narrowed down.
 */
public class ComputerPlayer extends Player {

  // Starting upper bound for how far a shot might need to travel.
  // Based on the maximum starting separation between players (see
  // Game.MAX_START_POSITION), with some margin, rather than the full
  // theoretical range at max power - which would make the very first
  // few guesses wildly, uselessly overshoot.
  private static final double INITIAL_DISTANCE_UPPER_BOUND = Game.MAX_START_POSITION * 1.5;

  private final Random random = new Random();

  private boolean hasChosenDirection = false;
  private double lockedAngle;
  private double distanceLowerBound = 0;
  private double distanceUpperBound = INITIAL_DISTANCE_UPPER_BOUND;

  public ComputerPlayer(String name, double xPosition) {
    super(name, xPosition);
  }

  /**
   * Works out a power and angle to fire at.
   *
   * @param opponentX the x-position of the player being aimed at
   * @return a two-element array: {power, angle}
   */
  public double[] chooseShot(double opponentX) {
    boolean opponentIsToRight = opponentX > getXPosition();

    if (!hasChosenDirection) {
      // First shot of the game: pick a random angle, but constrained to
      // whichever half (0-90 or 90-180) actually fires toward the
      // opponent. Avoiding the very ends (near 0/90/180) sidesteps
      // degenerate near-flat or near-vertical shots.
      double randomAcuteAngle = 5 + random.nextDouble() * 80; // somewhere in (5, 85)
      lockedAngle = opponentIsToRight ? randomAcuteAngle : (180 - randomAcuteAngle);
      hasChosenDirection = true;
    } else {
      narrowDistanceRange(opponentX);
    }

    double guessedDistance = distanceLowerBound
            + random.nextDouble() * (distanceUpperBound - distanceLowerBound);
    double power = distanceToPower(guessedDistance, lockedAngle);
    power = Math.max(1, Math.min(Game.MAX_POWER, power));

    return new double[] { power, lockedAngle };
  }

  /**
   * Looks at how far the previous shot actually travelled (based on
   * getLastLandingX(), from the recordShot() update in Player) versus
   * how far it needed to go, and tightens whichever bound was wrong.
   * Working in distance, not power, matters here: since distance scales
   * with power SQUARED, narrowing power directly would let a single
   * "too high" guess still leave the remaining range absurdly wide in
   * distance terms.
   */
  private void narrowDistanceRange(double opponentX) {
    double targetDistance = Math.abs(opponentX - getXPosition());
    double previousDistance = Math.abs(getLastLandingX() - getXPosition());

    if (previousDistance < targetDistance) {
      distanceLowerBound = previousDistance; // undershot - raise the floor
    } else {
      distanceUpperBound = previousDistance; // overshot - lower the ceiling
    }
  }

  /**
   * Converts a desired travel distance into the power needed to achieve
   * it at lockedAngle, using the projectile range formula solved for v:
   *   distance = v^2 * sin(2*angle) / g   =>   v = sqrt(distance * g / sin(2*angle))
   * lockedAngle might be past 90 (firing leftward), where sin(2*angle)
   * is negative - its acute mirror (180 - angle) gives the same-sized
   * magnitude with a valid positive sine, since direction is handled
   * separately by which angle actually gets fired.
   */
  private double distanceToPower(double distance, double angleDegrees) {
    double acuteAngle = angleDegrees <= 90 ? angleDegrees : (180 - angleDegrees);
    double sin2theta = Math.sin(Math.toRadians(2 * acuteAngle));
    if (sin2theta <= 0) {
      sin2theta = 0.01; // guard against divide-by-zero at the extremes
    }
    return Math.sqrt(distance * Game.GRAVITY / sin2theta);
  }
}
