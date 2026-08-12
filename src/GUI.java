import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.io.*;

public class GUI extends JFrame {

  // ----- Tracking Fields -----
  // These are the JTextFields the GUI is built around. Each one holds
  // a piece of "state" we want to track, save, and reload.
  private JTextField player1XField;
  private JTextField player2XField;
  private JTextField turnField;
  private JTextField currentPlayerField;
  private JTextField lastLandingField;
  private JTextField angleField;
  private JTextField powerField;

  // Buttons for saving/loading data
  private JButton saveButton;
  private JButton loadButton;

  // Handles all the Save Data / Load Data file I/O.
  private GameFileManager fileManager;

  // The Game object this GUI is displaying.
  private Game game;


  public GUI() {
    // Basic window setup
    super("Projectile Tracker");
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setSize(400, 400);
    setLocationRelativeTo(null); // center the window on screen

    fileManager = new GameFileManager();

    game = new Game();

    // Build the UI pieces
    initFields();
    layoutComponents();
    attachListeners();
  }

  /**
   * Creates and initializes all the JTextFields.
   * Each field starts with a sensible default value so the GUI
   * isn't blank when it first opens.
   */
  private void initFields() {
    player1XField = new JTextField("0", 10);
    player2XField = new JTextField("0", 10);
    turnField = new JTextField("1", 10);
    currentPlayerField = new JTextField("Player1", 10);
    lastLandingField = new JTextField("N/A", 10);
    angleField = new JTextField("0", 10);
    powerField = new JTextField("0", 10);

    saveButton = new JButton("Save Data");
    loadButton = new JButton("Load Data");

    // Accessibility: keyboard mnemonics let users trigger buttons with Alt+key
    // instead of requiring a mouse click. The underlined letter in the button
    // text shows which key to use.
    saveButton.setMnemonic(KeyEvent.VK_S); // Alt+S triggers Save
    loadButton.setMnemonic(KeyEvent.VK_L); // Alt+L triggers Load

    // Accessibility: tooltips give extra context on hover, useful for
    // screen readers and users unfamiliar with the interface.
    saveButton.setToolTipText("Save the current game state to a text file");
    loadButton.setToolTipText("Load a previously saved game state from a text file");
  }

  /**
   * Lays out the labels and fields neatly using GridBagLayout,
   * so each label sits directly next to its corresponding text field.
   */
  private void layoutComponents() {
    // Main panel holds the labeled fields, arranged in a grid
    JPanel formPanel = new JPanel(new GridBagLayout());
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(6, 6, 6, 6); // padding around each component
    gbc.fill = GridBagConstraints.HORIZONTAL;

    // Helper array pairs each label with its field so we can loop
    // through them instead of repeating the same layout code 7 times.
    String[] labels = {
            "Player 1 X:", "Player 2 X:", "Turn:", "Current Player:",
            "Last Landing:", "Angle:", "Power:"
    };
    JTextField[] fields = {
            player1XField, player2XField, turnField, currentPlayerField,
            lastLandingField, angleField, powerField
    };

    // Add each label/field pair as its own row
    for (int i = 0; i < labels.length; i++) {
      gbc.gridx = 0;
      gbc.gridy = i;
      gbc.weightx = 0;
      formPanel.add(new JLabel(labels[i]), gbc);

      gbc.gridx = 1;
      gbc.weightx = 1;
      formPanel.add(fields[i], gbc);
    }

    // Button panel sits below the form, with Save/Load side by side
    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
    buttonPanel.add(saveButton);
    buttonPanel.add(loadButton);

    // Assemble the frame: form on top, buttons on the bottom
    setLayout(new BorderLayout());
    add(formPanel, BorderLayout.CENTER);
    add(buttonPanel, BorderLayout.SOUTH);
  }

  /**
   * Wires up the Save and Load buttons to their respective actions.
   */
  private void attachListeners() {
    saveButton.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent e) {
        saveData();
      }
    });

    loadButton.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent e) {
        loadData();
      }
    });
  }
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
  }

  public static void main(String[] args) {
    // Run the GUI on the Event Dispatch Thread, as Swing requires
    SwingUtilities.invokeLater(new Runnable() {
      @Override
      public void run() {
        new GUI().setVisible(true);
      }
    });
  }
}


