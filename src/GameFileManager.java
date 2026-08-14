import javax.swing.*;
import java.awt.*;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

/**
 * GameFileManager.java
 * Megan McMullin
 * 2026-08-05
 * Description:
 *  Handles the Save Data / Load Data file I/O for the GUI: shows the
 *  JFileChooser dialogs, and reads/writes the tracked JTextFields to a
 *  "Label: value" formatted .txt file. This is the same save/load logic
 *  that used to live directly in GUI.java, just moved here so GUI.java
 *  doesn't also have to know how to read and write files.
 */


public class GameFileManager {

  // Reusable file chooser so the user's last folder is remembered
  // between save/load actions during the same run.
  private final JFileChooser fileChooser;

  public GameFileManager() {
    fileChooser = new JFileChooser();
    fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Text Files (*.txt)", "txt"));
  }

  /**
   * Opens a save dialog, then writes each tracked field to a .txt file
   * using BufferedWriter. Each line follows the "Label: value" format
   * so it lines up with how loadData() reads it back in.
   * @param parent the window to center the save dialog on
   */
  public void saveData(Component parent,
                       String player1Name,
                       String player2Name,
                       String gameMode,
                       JTextField player1XField,
                       JTextField player2XField,
                       JTextField turnField,
                       JTextField currentPlayerField,
                       JTextField lastLandingField,
                       JTextField angleField,
                       JTextField powerField) {
    int result = fileChooser.showSaveDialog(parent);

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
      writer.write("GameMode: " + gameMode);
      writer.newLine();
      writer.write("Player1Name: " + player1Name);
      writer.newLine();
      writer.write("Player2Name: " + player2Name);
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

      JOptionPane.showMessageDialog(parent, "Data saved successfully to:\n" + fileToSave.getName());
    } catch (IOException e) {
      // Show the user what went wrong instead of failing silently
      JOptionPane.showMessageDialog(parent, "Error saving file: " + e.getMessage(),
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
   * Opens a load dialog, reads the chosen .txt file, and shows its raw
   * contents in a preview dialog before doing anything else. Only if
   * the user approves that preview does this go on to parse each
   * "Label: value" line and push the values into the matching
   * JTextFields - so a file never gets applied to the game without the
   * player seeing what's in it first.
   * @param parent the window to center the dialogs on
   * @return a three-element array {player1Name, player2Name, gameMode}
   *         read from the file, or null if the load was cancelled or
   *         the file couldn't be read
   */
  public String[] loadData(Component parent,
                           JTextField player1XField, JTextField player2XField,
                           JTextField turnField, JTextField currentPlayerField,
                           JTextField lastLandingField, JTextField angleField, JTextField powerField) {
    int result = fileChooser.showOpenDialog(parent);

    if (result != JFileChooser.APPROVE_OPTION) {
      return null;
    }

    File fileToLoad = fileChooser.getSelectedFile();

    String fileContents = readFile(parent, fileToLoad);
    if (fileContents == null) {
      return null; // readFile() already showed an error dialog
    }

    if (!confirmLoad(parent, fileToLoad, fileContents)) {
      return null; // user reviewed the summary and chose not to load it
    }

    String[] nameAndMode = applyFileContents(fileContents,
            player1XField, player2XField, turnField,
            currentPlayerField, lastLandingField, angleField, powerField);

    JOptionPane.showMessageDialog(parent, "Data loaded successfully from:\n" + fileToLoad.getName());
    return nameAndMode;
  }

  /**
   * Reads the given file's full contents into a single String.
   * @return the file's contents, or null if it couldn't be read (an
   *         error dialog is shown in that case)
   */
  private String readFile(Component parent, File file) {
    BufferedReader reader = null;
    StringBuilder contents = new StringBuilder();
    try {
      reader = new BufferedReader(new FileReader(file));
      String line;
      while ((line = reader.readLine()) != null) {
        contents.append(line).append("\n");
      }
      return contents.toString();
    } catch (IOException e) {
      JOptionPane.showMessageDialog(parent, "Error loading file: " + e.getMessage(),
              "Load Error", JOptionPane.ERROR_MESSAGE);
      return null;
    } finally {
      if (reader != null) {
        try {
          reader.close();
        } catch (IOException e) {
          e.printStackTrace();
        }
      }
    }
  }

  /**
   * Shows the file's raw text (its summary header plus every saved
   * value) in a scrollable, read-only preview, with OK/Cancel buttons
   * asking the player to approve loading it.
   * @return true if the player clicked OK to approve the load
   */
  private boolean confirmLoad(Component parent, File file, String fileContents) {
    JTextArea previewArea = new JTextArea(fileContents);
    previewArea.setEditable(false);
    previewArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
    previewArea.setCaretPosition(0); // scroll to the top, not the bottom

    JScrollPane scrollPane = new JScrollPane(previewArea);
    scrollPane.setPreferredSize(new Dimension(420, 300));

    int choice = JOptionPane.showConfirmDialog(parent, scrollPane,
            "Load " + file.getName() + "?", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

    return choice == JOptionPane.OK_OPTION;
  }

  /**
   * Parses each "Label: value" line out of the given file contents,
   * pushes the position/turn/etc. values into the matching JTextFields,
   * and separately captures the player names and game mode to return -
   * those three don't have a JTextField of their own, since they're
   * only needed once (to reconstruct the Game), not shown live in the
   * status panel.
   * @return a three-element array {player1Name, player2Name, gameMode}
   */
  private String[] applyFileContents(String fileContents,
                                     JTextField player1XField, JTextField player2XField,
                                     JTextField turnField, JTextField currentPlayerField,
                                     JTextField lastLandingField, JTextField angleField, JTextField powerField) {
    String player1Name = "";
    String player2Name = "";
    String gameMode = "";

    for (String line : fileContents.split("\n")) {
      // Split each line into "Label" and "value" at the first colon
      String[] parts = line.split(":", 2);
      if (parts.length < 2) {
        continue; // skip any malformed or blank lines
      }

      String label = parts[0].trim();
      String value = parts[1].trim();

      // Match the label to the correct field and update it
      switch (label) {
        case "GameMode":
          gameMode = value;
          break;
        case "Player1Name":
          player1Name = value;
          break;
        case "Player2Name":
          player2Name = value;
          break;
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

    return new String[] { player1Name, player2Name, gameMode };
  }
}






