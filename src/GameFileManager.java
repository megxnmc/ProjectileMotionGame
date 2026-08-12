import javax.swing.*;
import java.awt.Component;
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
   * Opens a load dialog, then reads a previously saved .txt file
   * using BufferedReader, parses each "Label: value" line, and
   * pushes the values back into the matching JTextFields.
   * @param parent the window to center the load dialog on
   */
  public void loadData(Component parent, JTextField player1XField, JTextField player2XField,
                       JTextField turnField, JTextField currentPlayerField,
                       JTextField lastLandingField, JTextField angleField, JTextField powerField) {
    int result = fileChooser.showOpenDialog(parent);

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

      JOptionPane.showMessageDialog(parent, "Data loaded successfully from:\n" + fileToLoad.getName());

    } catch (IOException e) {
      JOptionPane.showMessageDialog(parent, "Error loading file: " + e.getMessage(),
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
}

