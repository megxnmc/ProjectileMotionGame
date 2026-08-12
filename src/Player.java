import java.awt.*;

/**
 * Player.java
 * Megan McMullin
 * 2026-08-05
 * Description:
 *  Represents one player in the Projectile Motion game: their name,
 *  current x-coordinate on the battlefield, the power/angle values they
 *  used on their last shot.
 */
public class Player {


  private String name;
  private double xPosition;
  private double lastPower;
  private double lastAngle;
  private boolean hasFired;


  public Player(String name, double xPosition) {
    this.name = name;
    this.xPosition = xPosition;
    this.lastPower = 0;
    this.lastAngle = 0;
    this.hasFired = false;
  }

  public String getName() {
    return name;
  }

  public double getXPosition() {
    return xPosition;
  }

  public double getLastPower() {
    return lastPower;
  }

  public double getLastAngle() {
    return lastAngle;
  }

  /** @return true once this player has fired at least one shot this game */
  public boolean hasFired() {
    return hasFired;
  }

  /**
   * Records the power and angle used for this player's most recent shot,
   * so the GUI can pre-fill those values the next time it is their turn.
   * Also locks the tank's displayed barrel angle to match, so it holds
   * that pose until this player's next shot.
   */
  public void recordShot(double power, double angle) {
    this.lastPower = power;
    this.lastAngle = angle;
    this.hasFired = true;
  }

  /**
   * Used only when reconstructing a Player from a saved game file.
   */
  public void loadState(double xPosition, double lastPower, double lastAngle, boolean hasFired) {
    this.xPosition = xPosition;
    this.lastPower = lastPower;
    this.lastAngle = lastAngle;
    this.hasFired = hasFired;
  }
}
