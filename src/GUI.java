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

  // Reusable file chooser so the user's last folder is remembered
  // between save/load actions during the same run.
  private JFileChooser fileChooser;

  public GUI() {
    // Basic window setup
    super("Projectile Tracker");
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setSize(400, 400);
    setLocationRelativeTo(null); // center the window on screen

    // Initialize the file chooser and restrict it to .txt files for clarity
    fileChooser = new JFileChooser();
    fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Text Files (*.txt)", "txt"));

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
   * Opens a save dialog, then writes each tracked field to a .txt file
   * using BufferedWriter. Each line follows the "Label: value" format
   * so it lines up with how loadData() reads it back in.
   */
  private void saveData() {
    int result = fileChooser.showSaveDialog(this);

    // Only proceed if the user actually picked a file (didn't cancel)
    if (result != JFileChooser.APPROVE_OPTION) {
      return;
    }

    File fileToSave = fileChooser.getSelectedFile();

    // Make sure the file ends in .txt even if the user didn't type it
    if (!fileToSave.getName().toLowerCase().endsWith(".txt")) {
      fileToSave = new File(fileToSave.getParentFile(), fileToSave.getName() + ".txt");
    }

    BufferedWriter writer = null;
    try {
      writer = new BufferedWriter(new FileWriter(fileToSave));

      // Write each field on its own line, labeled for readability
      writer.write("========================================================");
      writer.newLine();
      writer.write("           Projectile Motion Game Summary               ");
      writer.newLine();
      writer.write("========================================================");
      writer.newLine();
      writer.write("Player1X: " + player1XField.getText());
      writer.newLine();
      writer.write("Player2X: " + player2XField.getText());
      writer.newLine();
      writer.write("Turn: " + turnField.getText());
      writer.newLine();
      writer.write("CurrentPlayer: " + currentPlayerField.getText());
      writer.newLine();
      writer.write("LastLanding: " + lastLandingField.getText());
      writer.newLine();
      writer.write("Angle: " + angleField.getText());
      writer.newLine();
      writer.write("Power: " + powerField.getText());
      writer.newLine();
      writer.write("=======================================================");
      writer.newLine();
      JOptionPane.showMessageDialog(this, "Data saved successfully to:\n" + fileToSave.getName());

    } catch (IOException e) {
      // Show the user what went wrong instead of failing silently
      JOptionPane.showMessageDialog(this, "Error saving file: " + e.getMessage(),
              "Save Error", JOptionPane.ERROR_MESSAGE);
    } finally {
      // Always close the writer, even if an exception occurred,
      // so the file handle isn't left open.
      if (writer != null) {
        try {
          writer.close();
        } catch (IOException e) {
          e.printStackTrace();
        }
      }
    }
  }

  /**
   * Opens a load dialog, then reads a previously saved .txt file
   * using BufferedReader, parses each "Label: value" line, and
   * pushes the values back into the matching JTextFields.
   */
  private void loadData() {
    int result = fileChooser.showOpenDialog(this);

    if (result != JFileChooser.APPROVE_OPTION) {
      return;
    }

    File fileToLoad = fileChooser.getSelectedFile();

    BufferedReader reader = null;
    try {
      reader = new BufferedReader(new FileReader(fileToLoad));

      String line;
      // Read the file line by line until there's nothing left
      while ((line = reader.readLine()) != null) {
        // Split each line into "Label" and "value" at the first colon
        String[] parts = line.split(":", 2);
        if (parts.length < 2) {
          continue; // skip any malformed or blank lines
        }

        String label = parts[0].trim();
        String value = parts[1].trim();

        // Match the label to the correct field and update it
        switch (label) {
          case "Player1X":
            player1XField.setText(value);
            break;
          case "Player2X":
            player2XField.setText(value);
            break;
          case "Turn":
            turnField.setText(value);
            break;
          case "CurrentPlayer":
            currentPlayerField.setText(value);
            break;
          case "LastLanding":
            lastLandingField.setText(value);
            break;
          case "Angle":
            angleField.setText(value);
            break;
          case "Power":
            powerField.setText(value);
            break;
          default:
            // Unrecognized label - ignore it rather than crash
            break;
        }
      }

      JOptionPane.showMessageDialog(this, "Data loaded successfully from:\n" + fileToLoad.getName());

    } catch (IOException e) {
      JOptionPane.showMessageDialog(this, "Error loading file: " + e.getMessage(),
              "Load Error", JOptionPane.ERROR_MESSAGE);
    } finally {
      // Close the reader whether or not an exception happened
      if (reader != null) {
        try {
          reader.close();
        } catch (IOException e) {
          e.printStackTrace();
        }
      }
    }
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


