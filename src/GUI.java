import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.BadLocationException;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.io.*;

/**
 * GUI.java
 * Megan McMullin
 * 2026-08-05
 * Description:
 *  Swing GUI for the Projectile Motion final project (COSC 1200). Two
 *  players take turns entering a power and angle to fire a shot; shot
 *  landing positions are drawn on a battlefield panel, with each player
 *  represented as a tank that rotates its barrel to match the angle
 *  typed in. Game state and physics are delegated to Game.java and
 *  Player.java; this class is only responsible for the interface and
 *  wiring user actions (Start Game, Fire, Save Game, Load Game) to
 *  those classes.
 */
public class GUI extends JFrame {

  // How long the computer "thinks" before its shot fires automatically.
  private static final int COMPUTER_TURN_DELAY_MS = 3000;

  private Game game;
  private GameFileManager fileManager;

  // ---- UI components ----
  private BattlefieldPanel battlefieldPanel;

  private JTextField player1XField;
  private JTextField player2XField;
  private JTextField turnField;
  private JTextField currentPlayerField;
  private JTextField lastLandingField;

  private JTextField angleField;
  private JTextField powerField;

  private JButton startGameButton;
  private JButton fireButton;
  private JButton saveButton;
  private JButton loadButton;
  private JButton exitButton;

  private JTextPane messageArea;

  // The last round number a "Round N" header was printed for, so
  // fireShot() can tell when a new round has begun.
  private int lastDisplayedRound;

  public GUI() {
    // Basic window setup
    super("Projectile Tracker");
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setSize(820, 600);
    setLocationRelativeTo(null); // center the window on screen

    fileManager = new GameFileManager();

    setLayout(new BorderLayout(10, 10));
    buildStatusPanel();
    buildBattlefieldPanel();
    buildShotPanel();
    buildMessagePanel();

    setGameControlsEnabled(false);


    // Accessibility: pressing Enter anywhere in the window triggers
    // whichever button is set as the "default" one, without needing to
    // tab focus to it first. Before a game exists, that's Start Game;
    // startGame() switches it to Fire! once there's a game to play.
    getRootPane().setDefaultButton(startGameButton);
  }

  private void buildStatusPanel() {
    JPanel statusPanel = new JPanel(new GridLayout(1, 5, 8, 0));
    statusPanel.setBorder(BorderFactory.createTitledBorder("Game Status"));

    player1XField = addStatusField(statusPanel, "Player 1 X");
    player2XField = addStatusField(statusPanel, "Player 2 X");
    turnField = addStatusField(statusPanel, "Round #");
    currentPlayerField = addStatusField(statusPanel, "Current Player");
    lastLandingField = addStatusField(statusPanel, "Last Landing");

    add(statusPanel, BorderLayout.NORTH);
  }

  /** Creates a labeled, read-only JTextField and adds it to the given panel. */
  private JTextField addStatusField(JPanel panel, String label) {
    JPanel wrapper = new JPanel(new BorderLayout());
    wrapper.add(new JLabel(label), BorderLayout.NORTH);
    JTextField field = new JTextField();
    field.setEditable(false);
    wrapper.add(field, BorderLayout.CENTER);
    panel.add(wrapper);
    return field;
  }

  private void buildBattlefieldPanel() {
    battlefieldPanel = new BattlefieldPanel();
    battlefieldPanel.setBorder(BorderFactory.createTitledBorder("Battlefield"));
    add(battlefieldPanel, BorderLayout.CENTER);
  }

  private void buildShotPanel() {
    JPanel shotPanel = new JPanel(new BorderLayout(10, 10));

    JPanel inputPanel = new JPanel(new FlowLayout());
    inputPanel.add(new JLabel("Angle (0-180):"));
    angleField = new JTextField("0", 6);
    angleField.getDocument().addDocumentListener(new DocumentListener() {
      @Override
      public void insertUpdate(DocumentEvent e) { previewAngle(); }
      @Override
      public void removeUpdate(DocumentEvent e) { previewAngle(); }
      @Override
      public void changedUpdate(DocumentEvent e) { previewAngle(); }
    });
    inputPanel.add(angleField);

    inputPanel.add(new JLabel("Power (1-1000):"));
    powerField = new JTextField("0", 6);
    inputPanel.add(powerField);

    fireButton = new JButton("Fire!");
    fireButton.addActionListener(this::fireShot);
    inputPanel.add(fireButton);

    shotPanel.add(inputPanel, BorderLayout.NORTH);

    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
    startGameButton = new JButton("Start Game");
    saveButton = new JButton("Save Data");
    loadButton = new JButton("Load Data");
    exitButton = new JButton("Exit");

    // Accessibility: keyboard mnemonics let users trigger buttons with Alt+key
    // instead of requiring a mouse click. The underlined letter in the button
    // text shows which key to use.
    startGameButton.setMnemonic(KeyEvent.VK_P); // Alt+P triggers Start Game / start a new game
    fireButton.setMnemonic(KeyEvent.VK_F); // Alt+F triggers Fire
    saveButton.setMnemonic(KeyEvent.VK_S); // Alt+S triggers Save
    loadButton.setMnemonic(KeyEvent.VK_L); // Alt+L triggers Load
    exitButton.setMnemonic(KeyEvent.VK_X); // Alt+X triggers Exit

    // Accessibility: tooltips give extra context on hover, useful for
    // screen readers and users unfamiliar with the interface.
    startGameButton.setToolTipText("Start a new game with two randomly placed players (Alt+P)");
    fireButton.setToolTipText("Fire a shot at the entered angle and power (or just press Enter)");
    saveButton.setToolTipText("Save the current game state to a text file (Alt+S)");
    loadButton.setToolTipText("Load a previously saved game state from a text file (Alt+L");
    exitButton.setToolTipText("Close the application (Alt+X)");
    angleField.setToolTipText("Type in an angle between 0-180°");
    powerField.setToolTipText("Type in a power between 1-1000");
    player1XField.setToolTipText("Displays Player 1's X-Coordinate");
    player2XField.setToolTipText("Displays Player 2's X-Coordinate");
    turnField.setToolTipText("Displays Round");
    currentPlayerField.setToolTipText("Displays Current Player");
    lastLandingField.setToolTipText("Displays Last Landing");

    startGameButton.addActionListener(this::startGame);
    saveButton.addActionListener(e -> saveData());
    loadButton.addActionListener(e -> loadData());
    exitButton.addActionListener(e -> System.exit(0));

    buttonPanel.add(startGameButton);
    buttonPanel.add(saveButton);
    buttonPanel.add(loadButton);
    buttonPanel.add(exitButton);

    shotPanel.add(buttonPanel, BorderLayout.SOUTH);

    add(shotPanel, BorderLayout.SOUTH);
  }

  private void buildMessagePanel() {
    messageArea = new JTextPane();
    messageArea.setEditable(false);
    messageArea.setPreferredSize(new Dimension(220, 400));
    add(new JScrollPane(messageArea), BorderLayout.EAST);
  }

  /**
   * Appends text to messageArea in the given style, without disturbing
   * anything already there. JTextPane has no simple append(String) the
   * way JTextArea did, since each run of text can carry its own
   * formatting - this inserts directly into the underlying
   * StyledDocument instead.
   */
  private void appendMessage(String text, boolean bold, boolean italic) {
    StyledDocument doc = messageArea.getStyledDocument();
    SimpleAttributeSet attributes = new SimpleAttributeSet();
    StyleConstants.setBold(attributes, bold);
    StyleConstants.setItalic(attributes, italic);
    try {
      doc.insertString(doc.getLength(), text, attributes);
    } catch (BadLocationException ex) {
      // Only happens if the insert offset is invalid, which can't occur
      // here since we always insert at doc.getLength().
      ex.printStackTrace();
    }
  }

  private void appendPlain(String text) {
    appendMessage(text, false, false);
  }

  private void appendBold(String text) {
    appendMessage(text, true, false);
  }

  private void appendBoldItalic(String text) {
    appendMessage(text, true, true);
  }

  /**
   * Prints a "Round N" header (bold + italic) if this shot is the first
   * one of a round that hasn't been announced yet. Called at the start
   * of every shot, so a header appears right before the first shot that
   * belongs to it.
   */
  private void announceRoundIfNew() {
    int currentRound = game.getTurnNumber();
    if (currentRound != lastDisplayedRound) {
      lastDisplayedRound = currentRound;
      appendBoldItalic("Round " + currentRound + "\n");
    }
  }

  // ---- Button handlers ----

  private void startGame(ActionEvent e) {
    Boolean vsComputer = promptForGameMode();
    if (vsComputer == null) {
      return; // user closed the dialog without choosing - don't start a game
    }

    game = new Game(vsComputer);
    assignPlayerColors();
    setGameControlsEnabled(true);
    updateStatusFields();
    battlefieldPanel.setState(game.getPlayers(), null);

    messageArea.setText(""); // clear any previous game's log
    appendBold("-- New Game Started --\n");
    appendPlain(game.getPlayers()[0] + "\n");
    appendPlain(game.getPlayers()[1] + "\n");
    lastDisplayedRound = 0; // so the first shot fired prints "Round 1"

    // Now that a game is in progress, Enter should fire a shot instead
    // of starting a new game.
    getRootPane().setDefaultButton(fireButton);
  }

  /**
   * Asks the player to choose a game mode before starting.
   * @return true for Single Player, false for Multi-Player, or null if the
   *         player closed the dialog without choosing either
   */
  private Boolean promptForGameMode() {
    String[] options = { "Multi-Player (1v1)", "Single Player" };
    int choice = JOptionPane.showOptionDialog(this,
            "Choose a game mode:",
            "New Game",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            options,
            options[0]);

    if (choice == JOptionPane.CLOSED_OPTION) {
      return null;
    }
    return choice == 1; // index 1 = "Single Player"
  }

  /**
   * Gives each player a distinct tank color. Player objects don't pick
   * their own color, since that's a presentation detail the GUI decides,
   * not something the game model needs to know about.
   */
  private void assignPlayerColors() {
    game.getPlayers()[0].setColor(new Color(0x1B, 0x4F, 0xA0));
    game.getPlayers()[1].setColor(new Color(0xA0, 0x2A, 0x2A));
  }

  /**
   * Called on every keystroke in angleField. Rotates the current player's
   * tank barrel to match whatever angle is typed so far. Invalid or
   * incomplete input (e.g. a blank field, or mid-typing "1-") is simply
   * ignored rather than shown as an error - validation only happens when
   * the player actually clicks Fire.
   */
  private void previewAngle() {
    if (game == null || game.getCurrentPlayer() instanceof ComputerPlayer) {
      return;
    }
    try {
      double angle = Double.parseDouble(angleField.getText().trim());
      game.getCurrentPlayer().setDisplayAngle(angle);
      battlefieldPanel.repaint();
    } catch (NumberFormatException ex) {
      // Field doesn't hold a complete number yet - leave the tank as is.
    }
  }


  private void fireShot(ActionEvent e) {
    if (game == null || game.isGameOver()) {
      return;
    }

    Player shooter = game.getCurrentPlayer();
    Player opponent = game.getOpponent();

    double power;
    double angle;

    if (shooter instanceof ComputerPlayer computer) {
      // The computer decides its own shot instead of reading the GUI
      // fields - but the chosen values are still shown in those fields
      // afterward, so the player can see what it did.
      double[] shot = computer.chooseShot(opponent.getXPosition());
      power = shot[0];
      angle = shot[1];
      powerField.setText(String.format("%.1f", power));
      angleField.setText(String.format("%.1f", angle));
    } else {
      Double validatedPower = readValidatedField(powerField, 1, Game.MAX_POWER, "power");
      if (validatedPower == null) {
        return;
      }
      Double validatedAngle = readValidatedField(angleField, 0, Game.MAX_ANGLE, "angle");
      if (validatedAngle == null) {
        return;
      }
      power = validatedPower;
      angle = validatedAngle;
    }

    announceRoundIfNew();
    double landingX = game.getShot(power, angle);
    boolean hit = game.applyShot(power, angle, landingX);

    appendPlain(shooter.getName() + " fired!!!\n");
    appendPlain(String.format("    power=%.1f\n", power));
    appendPlain(String.format("    angle=%.1f\n", angle));

    if (game.isOutOfBounds(landingX)) {
      lastLandingField.setText("Out of bounds");
      appendPlain("shot went out of bounds!\n");
      battlefieldPanel.setState(game.getPlayers(), null);
      JOptionPane.showMessageDialog(this,
              shooter.getName() + "'s shot went out of bounds!",
              "Out of Bounds", JOptionPane.INFORMATION_MESSAGE);
    } else {
      lastLandingField.setText(String.format("%.2f", landingX));
      appendPlain(String.format("landed at x=%.2f\n", landingX));
      battlefieldPanel.setState(game.getPlayers(), landingX);
    }

    if (hit) {
      appendPlain(shooter.getName() + " hits " + opponent.getName() + " and wins!\n");
      JOptionPane.showMessageDialog(this,
              shooter.getName() + " wins the game!",
              "Game Over", JOptionPane.INFORMATION_MESSAGE);
      fireButton.setEnabled(false);
      saveButton.setEnabled(false);
    } else {
      appendPlain(shooter.getName() + " missed! " + game.getCurrentPlayer().getName()
              + "'s turn.\n");
    }

    updateStatusFields();
    scheduleComputerTurnIfNeeded();
  }

  /**
   * If it's now the computer's turn and the game isn't over, disables
   * Fire (so a human can't click ahead of it) and schedules the
   * computer's shot to happen automatically after a short delay, so it
   * doesn't fire the instant its turn starts. Swing's Timer callback
   * runs on the same thread as button clicks, so it's safe to call
   * fireShot(null) directly from it.
   */
  private void scheduleComputerTurnIfNeeded() {
    if (game.isGameOver() || !(game.getCurrentPlayer() instanceof ComputerPlayer)) {
      fireButton.setEnabled(!game.isGameOver());
      return;
    }

    fireButton.setEnabled(false); // prevent manual clicks while the computer "thinks"
    appendPlain(game.getCurrentPlayer().getName() + " is thinking...\n");

    Timer computerTurnTimer = new Timer(COMPUTER_TURN_DELAY_MS, event -> fireShot(null));
    computerTurnTimer.setRepeats(false);
    computerTurnTimer.start();
  }

  /**
   * Refreshes the read-only status fields, and pre-fills the angle/power
   * fields with the values the new current player used on their last
   * shot (blank if they have not fired yet).
   */
  private void updateStatusFields() {
    player1XField.setText(String.format("%.2f", game.getPlayers()[0].getXPosition()));
    player2XField.setText(String.format("%.2f", game.getPlayers()[1].getXPosition()));
    turnField.setText(String.valueOf(game.getTurnNumber()));
    currentPlayerField.setText(game.getCurrentPlayer().getName());

    Player current = game.getCurrentPlayer();
    if (current.hasFired()) {
      angleField.setText(String.valueOf(current.getLastAngle()));
      powerField.setText(String.valueOf(current.getLastPower()));
    } else {
      angleField.setText("");
      powerField.setText("");
    }

    // The computer chooses its own values - a human shouldn't be typing
    // into these fields while it's the computer's turn.
    boolean humanTurn = !(current instanceof ComputerPlayer);
    angleField.setEditable(humanTurn);
    powerField.setEditable(humanTurn);
  }

  /**
   * Reads a double from the given field and validates it falls within
   * [min, max]. Shows an error dialog and returns null if invalid.
   */
  private Double readValidatedField(JTextField field, double min, double max, String label) {
    try {
      double value = Double.parseDouble(field.getText().trim());
      if (value < min || value > max) {
        JOptionPane.showMessageDialog(this,
                "Please enter a " + label + " between " + min + " and " + max + ".",
                "Invalid Input", JOptionPane.WARNING_MESSAGE);
        return null;
      }
      return value;
    } catch (NumberFormatException ex) {
      JOptionPane.showMessageDialog(this,
              "\"" + field.getText() + "\" is not a valid number for " + label + ".",
              "Invalid Input", JOptionPane.WARNING_MESSAGE);
      return null;
    }
  }

  private void setGameControlsEnabled(boolean enabled) {
    fireButton.setEnabled(enabled);
    saveButton.setEnabled(enabled);
  }

  // ---- File I/O ----

  /**
   * Hands off to GameFileManager to show a save dialog and write out
   * the current field values.
   */
  private void saveData() {
    fileManager.saveData(this, player1XField, player2XField, turnField,
            currentPlayerField, lastLandingField, angleField, powerField);
  }

  /**
   * Hands off to GameFileManager to show a load dialog and read saved
   * values back into the fields.
   */
  private void loadData() {
    fileManager.loadData(this, player1XField, player2XField, turnField,
            currentPlayerField, lastLandingField, angleField, powerField);
    applyLoadedFieldsToGame();
  }

  /**
   * Copies the current text field values into the Game object. Player
   * positions go through loadState (0, reusing each player's existing
   * lastPower/lastAngle/hasFired so this doesn't wipe out their
   * shot history - only the position actually came from the save file.
   */
  private void applyLoadedFieldsToGame() {
    if (game == null) {
      // NOTE: the save file doesn't record whether the original game was
      // 2-Player or vs Computer, so there's no way to know which mode to
      // restore here. Defaulting to 2-Player (false) is the safer
      // assumption - it means a human stays in control of both players
      // rather than a shot silently coming from ComputerPlayer AI that
      // wasn't actually part of the saved game.
      game = new Game(false);
      assignPlayerColors();
    }

    try {
      Player[] players = game.getPlayers();

      double player1X = Double.parseDouble(player1XField.getText());
      double player2X = Double.parseDouble(player2XField.getText());
      players[0].loadState(player1X, players[0].getLastPower(),
              players[0].getLastAngle(), players[0].hasFired());
      players[1].loadState(player2X, players[1].getLastPower(),
              players[1].getLastAngle(), players[1].hasFired());

      game.setTurnNumber(Integer.parseInt(turnField.getText()));

      // CurrentPlayer is saved as a name ("Player 1"/"Player 2"), not an
      // index, so match it against the players array to find the index.
      String currentName = currentPlayerField.getText();
      for (int i = 0; i < players.length; i++) {
        if (players[i].getName().equals(currentName)) {
          game.setCurrentPlayerIndex(i);
          break;
        }
      }

      // LastLanding is "N/A" before any shot has been fired, so only
      // draw a marker if it actually parses as a number.
      Double lastLandingX = null;
      try {
        lastLandingX = Double.parseDouble(lastLandingField.getText());
      } catch (NumberFormatException ignored) {
        // no marker to draw yet
      }

      setGameControlsEnabled(true);
      battlefieldPanel.setState(players, lastLandingX);
      // The loaded round is already "known" - don't re-announce it, only
      // print a header again once the round actually changes from here.
      lastDisplayedRound = game.getTurnNumber();
      appendPlain("Game state loaded into the active game.\n");
    } catch (NumberFormatException ex) {
      JOptionPane.showMessageDialog(this,
              "The loaded file didn't have valid numbers in it - game state wasn't updated.",
              "Load Error", JOptionPane.WARNING_MESSAGE);
    }
  }

  /**
   * Drawn panel showing each player's tank on the ground, plus a marker
   * for where the most recent shot landed. Each Player knows how to draw
   * its own tank - this panel is only responsible for working out where
   * on screen each player belongs and handing off to Player.draw(...).
   */
  private static class BattlefieldPanel extends JPanel {

    private Double lastLandingX = null;
    private Player[] players = null;

    BattlefieldPanel() {
      setPreferredSize(new Dimension(500, 300));
      setBackground(new Color(0xDD, 0xEE, 0xFF));
    }

    void setState(Player[] players, Double lastLandingX) {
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

  public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> {
      GUI gui = new GUI();
      gui.setVisible(true);
    });
  }
}


