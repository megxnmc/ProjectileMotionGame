import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * BattlefieldPanel.java
 * Megan McMullin
 * 2026-08-13
 * Description:
 *  Drawn panel showing each player's tank on the ground, plus a marker
 *  for where the most recent shot landed. Each Player knows how to draw
 *  its own tank - this panel is only responsible for working out where
 *  on screen each player belongs and handing off to Player.draw(...).
 *  Extracted out of GUI.java since it's a fully self-contained component
 *  with no dependency on anything GUI-specific.
 */

public class BattlefieldPanel extends JPanel {

  private Double lastLandingX = null;
  private Player[] players = null;

  public BattlefieldPanel() {
    setPreferredSize(new Dimension(500, 300));
    setBackground(new Color(0xDD, 0xEE, 0xFF));
  }

  public void setState(Player[] players, Double lastLandingX) {
    this.players = players;
    this.lastLandingX = lastLandingX;
    repaint();
  }

  @Override
  protected void paintComponent(Graphics g) {
    super.paintComponent(g);
    Graphics2D g2 = (Graphics2D) g;
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

    int groundY = getHeight() - 40;
    g2.setColor(new Color(0x3A, 0x7D, 0x2C));
    g2.fillRect(0, groundY, getWidth(), getHeight() - groundY);

    if (players == null) {
      return; // no game started yet - nothing to draw
    }

    // The visible "world" is a fixed width based on how far apart the
    // players are; any x-coordinate (including negative landings, or
    // ones further than the world width) wraps around within it,
    // rather than being stopped at a boundary.
    double furthestPlayerX = Math.max(players[0].getXPosition(), players[1].getXPosition());
    double worldWidth = Math.max(200, furthestPlayerX * 1.3);
    double scale = (getWidth() - 40) / worldWidth;

    for (Player player : players) {
      int screenX = toScreenX(player.getXPosition(), scale, worldWidth);
      player.draw(g2, screenX, groundY);
    }

    if (lastLandingX != null) {
      int landingScreenX = toScreenX(lastLandingX, scale, worldWidth);
      drawImpact(g2, landingScreenX, groundY);
      g2.setColor(Color.BLACK);
      g2.drawString(String.format("shot: %.1f", lastLandingX), landingScreenX - 20, groundY - 28);
    }
  }

  /**
   * Converts a game x-coordinate into a panel-relative pixel x, wrapping
   * it around the world width first. This means a negative value (a
   * shot that flew past the left edge) or one larger than the world
   * width reappears on the opposite side, instead of being stopped at
   * a boundary.
   */
  private int toScreenX(double xPosition, double scale, double worldWidth) {
    double wrapped = xPosition % worldWidth;
    if (wrapped < 0) {
      wrapped += worldWidth; // Java's % can return a negative remainder
    }
    return 20 + (int) (wrapped * scale);
  }

  /** Draws a small starburst to mark where a shot landed. */
  private void drawImpact(Graphics2D g2, int screenX, int groundY) {
    g2.setColor(Color.ORANGE);
    g2.setStroke(new BasicStroke(2));
    int size = 8;
    g2.drawLine(screenX - size, groundY, screenX + size, groundY);
    g2.drawLine(screenX, groundY - size, screenX, groundY + size);
    g2.drawLine(screenX - size, groundY - size, screenX + size, groundY + size);
    g2.drawLine(screenX - size, groundY + size, screenX + size, groundY - size);
    g2.setStroke(new BasicStroke(1));
  }
}
