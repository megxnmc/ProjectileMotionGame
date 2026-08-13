import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;

/**
 * Player.java
 * Megan McMullin
 * 2026-08-05
 * Description:
 *  Represents one player in the Projectile Motion game: their name,
 *  current x-coordinate on the battlefield, the power/angle values they
 *  used on their last shot.
 */
public abstract class Player {

  // ---- Tank drawing dimensions, shared by every Player instance ----
  private static final int TANK_BARREL_LENGTH = 30;
  private static final int TANK_BARREL_WIDTH = 8;
  private static final int TANK_BODY_WIDTH = 42;
  private static final int TANK_BODY_HEIGHT = 16;
  private static final int TANK_TURRET_RADIUS = 10;
  private static final int TANK_WHEEL_RADIUS = 6;
  private static final double DEFAULT_DISPLAY_ANGLE = 45; // shown before this player has typed/fired anything

  private String name;
  private double xPosition;
  private double lastPower;
  private double lastAngle;
  private double lastLandingX;
  private boolean hasFired;

  // ---- Appearance ----
  private Color color = Color.GRAY;
  private double displayAngle = DEFAULT_DISPLAY_ANGLE;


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
  /**
   * @return the x-coordinate where this player's last shot landed. Only
   *         meaningful once hasFired() is true.
   */
  public double getLastLandingX() {
    return lastLandingX;
  }

  /** @return true once this player has fired at least one shot this game */
  public boolean hasFired() {
    return hasFired;
  }

  public Color getColor() {
    return color;
  }

  /**
   * Sets the color this player's tank is drawn in on the battlefield
   */
  public void setColor(Color color) {
    this.color = color;
  }

  public double getDisplayAngle() {
    return displayAngle;
  }

  /**
   * Sets the angle this player's tank barrel should currently be shown at.
   * Used for live preview while a player is typing into the angle
   * field, before they've actually fired. Clamped to 0-180 so a mid-typed
   * or out-of-range number doesn't spin the barrel somewhere not possible.
   */
  public void setDisplayAngle(double angleDegrees) {
    this.displayAngle = Math.max(0, Math.min(180, angleDegrees));
  }

  /**
   * Records the power and angle used for this player's most recent shot,
   * so the GUI can pre-fill those values the next time it is their turn.
   * Also locks the tank's displayed barrel angle to match, so it holds
   * that pose until this player's next shot.
   */
  public void recordShot(double power, double angle, double landingX) {
    this.lastPower = power;
    this.lastAngle = angle;
    this.lastLandingX = landingX;
    this.hasFired = true;
    setDisplayAngle(angle);
  }

  /**
   * Used only when reconstructing a Player from a saved game file.
   */
  public void loadState(double xPosition, double lastPower, double lastAngle, boolean hasFired) {
    this.xPosition = xPosition;
    this.lastPower = lastPower;
    this.lastAngle = lastAngle;
    this.hasFired = hasFired;
    setDisplayAngle(hasFired ? lastAngle : DEFAULT_DISPLAY_ANGLE);
  }

  /**
   * Draws this player as a tank: a hull on treads sitting on the ground,
   * a turret on top, and a barrel rotated to match displayAngle (0-180
   * degrees from the horizontal). The rotation mirrors the actual
   * physics formula exactly: x = cos(angle), y = sin(angle), with no
   * left/right flip - angles under 90 point the barrel toward +x, angles
   * over 90 point it toward -x, regardless of which player is firing.
   *
   * @param g2      the graphics context to draw with
   * @param screenX the panel-relative pixel x this tank's hull is centered on
   * @param groundY the panel-relative pixel y of the ground line
   */
  public void draw(Graphics2D g2, int screenX, int groundY) {
    // ---- Hull ----
    int hullTop = groundY - TANK_BODY_HEIGHT;
    int hullLeft = screenX - TANK_BODY_WIDTH / 2;
    g2.setColor(color);
    g2.fillRoundRect(hullLeft, hullTop, TANK_BODY_WIDTH, TANK_BODY_HEIGHT, 6, 6);
    g2.setColor(Color.BLACK);
    g2.drawRoundRect(hullLeft, hullTop, TANK_BODY_WIDTH, TANK_BODY_HEIGHT, 6, 6);

    // ---- Treads: a dark strip along the bottom of the hull, with a
    // few wheels drawn on top of it for detail ----
    int treadHeight = 6;
    int treadTop = groundY - treadHeight;
    g2.setColor(Color.DARK_GRAY);
    g2.fillRoundRect(hullLeft, treadTop, TANK_BODY_WIDTH, treadHeight, 4, 4);

    g2.setColor(Color.BLACK);
    int wheelY = treadTop + treadHeight / 2;
    for (int wheelX = hullLeft + 8; wheelX <= hullLeft + TANK_BODY_WIDTH - 8; wheelX += 10) {
      g2.fillOval(wheelX - TANK_WHEEL_RADIUS / 2, wheelY - TANK_WHEEL_RADIUS / 2,
              TANK_WHEEL_RADIUS, TANK_WHEEL_RADIUS);
    }

    // ---- Turret + barrel, pivoting from the center of the turret ----
    int turretCenterY = hullTop;

    double angleRadians = Math.toRadians(displayAngle);
    double dirX = Math.cos(angleRadians);
    double dirY = Math.sin(angleRadians); // positive = up, in math terms
    double screenRotation = Math.atan2(-dirY, dirX); // flip y for screen coords

    AffineTransform originalTransform = g2.getTransform();
    g2.translate(screenX, turretCenterY);
    g2.rotate(screenRotation);
    g2.setColor(color.darker());
    g2.fillRoundRect(0, -TANK_BARREL_WIDTH / 2, TANK_BARREL_LENGTH, TANK_BARREL_WIDTH, 3, 3);
    g2.setTransform(originalTransform);

    g2.setColor(color.darker());
    g2.fillOval(screenX - TANK_TURRET_RADIUS, turretCenterY - TANK_TURRET_RADIUS,
            TANK_TURRET_RADIUS * 2, TANK_TURRET_RADIUS * 2);
    g2.setColor(Color.BLACK);
    g2.drawOval(screenX - TANK_TURRET_RADIUS, turretCenterY - TANK_TURRET_RADIUS,
            TANK_TURRET_RADIUS * 2, TANK_TURRET_RADIUS * 2);

    g2.drawString(name, screenX - 20, groundY + 14);
  }

  @Override
  public String toString() {
    return name + " (x = " + xPosition + ")";
  }
}
