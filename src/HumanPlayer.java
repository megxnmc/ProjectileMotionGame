/**
 * HumanPlayer.java
 * Megan McMullin
 * 2026-08-13
 *
 * Description:
 *  A player controlled by a person typing into the GUI's angle/power
 *  fields. This class deliberately adds nothing new - all the actual
 *  behavior (position, drawing, recording shots) is inherited from
 *  Player. It exists so the GUI/Game can tell "a human is playing this
 *  turn" apart from "the computer is playing this turn" using the type
 *  system (instanceof), instead of some other flag.
 */

public class HumanPlayer extends Player {

  public HumanPlayer(String name, double xPosition) {
    super(name, xPosition);
  }
}
