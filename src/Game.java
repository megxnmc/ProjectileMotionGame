import java.util.ArrayList;
import java.util.List;
import java.util.Random;
/**
 * Game.java
 * Megan McMullin
 * 2026-08-05
 * Description:
 *  Holds the state of one Projectile Motion match: the two Player objects,
 *  the turn number, and whose turn it currently is. Also contains the
 *  projectile-motion math (ported from the console version in
 *  ProjectileMotion.java, Assignment 2)
 */
public class Game {

  static final double GRAVITY = 9.81;
  static final double TIME_STEP = 0.01;
  static final double MAX_POWER = 1000;
  static final double MAX_ANGLE = 180;
  static final int MAX_START_POSITION = 121;
  static final double HIT_RADIUS = 1;


  // Minimum starting distance apart, in game x-units, so the two
  // players' tanks (each ~42 pixels wide on screen) never overlap or
  // spawn on top of each other, however the battlefield gets scaled.
  static final double MIN_START_SEPARATION = 15;

  private Player[] players;
  private int turnNumber;
  private int currentPlayerIndex;
  private Player winner;


  /**
   * @param vsComputer true to make Player 2 a ComputerPlayer, false to
   *                    make Player 2 a second HumanPlayer
   */
  public Game(boolean vsComputer, String player1Name, String player2Name) {
    Random random = new Random();
    double player1Start = random.nextInt(MAX_START_POSITION); // 0-120
    double player2Start;
    do {
      player2Start = random.nextInt(MAX_START_POSITION); // 0-120
    } while (Math.abs(player2Start - player1Start) < MIN_START_SEPARATION);

    Player player2 = vsComputer
            ? new ComputerPlayer(player2Name, player2Start)
            : new HumanPlayer(player2Name, player2Start);

    players = new Player[]{
            new HumanPlayer(player1Name, player1Start),
            player2
    };
    turnNumber = 1;
    currentPlayerIndex = 0;
    winner = null;
  }

  public Player[] getPlayers() {
    return players;
  }

  public Player getCurrentPlayer() {
    return players[currentPlayerIndex];
  }

  public Player getOpponent() {
    return players[(currentPlayerIndex + 1) % players.length];
  }

  public int getTurnNumber() {
    return turnNumber;
  }

  /**
   * Overwrites the turn number. Used when restoring a saved game.
   */
  public void setTurnNumber(int turnNumber) {
    this.turnNumber = turnNumber;
  }

  public int getCurrentPlayerIndex() {
    return currentPlayerIndex;
  }

  /**
   * Overwrites whose turn it is. Used when restoring a saved game.
   */
  public void setCurrentPlayerIndex(int currentPlayerIndex) {
    this.currentPlayerIndex = currentPlayerIndex;
  }

  public boolean isGameOver() {
    return winner != null;
  }

  public Player getWinner() {
    return winner;
  }

  /**
   * The playable width of the battlefield, based on how far apart the
   * two players currently are. Used both to size the battlefield panel
   * and to decide whether a shot has flown out of bounds. Computed on
   * demand rather than stored, so it stays correct even after a loaded
   * game changes a player's position.
   */
  public double getWorldWidth() {
    double furthestPlayerX = Math.max(players[0].getXPosition(), players[1].getXPosition());
    return Math.max(200, furthestPlayerX * 1.3);
  }

  /**
   * @return true if the given x-coordinate falls outside the playable
   *         battlefield (behind x = 0, or past the far edge)
   */
  public boolean isOutOfBounds(double x) {
    return x < 0 || x > getWorldWidth();
  }

  /**
   * Simulates the flight of a shot fired by the current player, in small
   * time steps until it lands (y <= 0), then returns where it landed on
   * the x-axis. Same formulas as ProjectileMotion.getShot() from the
   * console version of this game.
   */
  public double getShot(double power, double angleDegrees) {
    double angleRadians = Math.toRadians(angleDegrees);
    double startingX = getCurrentPlayer().getXPosition();

    double t = 0.0;
    double y;
    do {
      t += TIME_STEP;
      y = (power * Math.sin(angleRadians) * t) - (0.5 * GRAVITY * Math.pow(t, 2));
    } while (y > 0);

    return (power * Math.cos(angleRadians) * t) + startingX;
  }

  /**
   * Applies a completed shot to the game state: records it against the
   * current player, checks whether it hit the opponent, and - if not -
   * advances to the next player's turn.
   * @return true if this shot hit the opponent and ended the game
   */
  public boolean applyShot(double power, double angle, double landingX) {
    getCurrentPlayer().recordShot(power, angle, landingX);

    boolean hit = Math.abs(landingX - getOpponent().getXPosition()) < HIT_RADIUS;
    if (hit) {
      winner = getCurrentPlayer();
      return true;
    }

    currentPlayerIndex = (currentPlayerIndex + 1) % players.length;
    if (currentPlayerIndex == 0) {
      turnNumber++;
    }
    return false;
  }
}
