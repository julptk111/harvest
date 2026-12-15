package harvest;

import javax.microedition.midlet.MIDlet;
import javax.microedition.lcdui.Display;
import harvest.game.HarvestCanvas;

/**
 * Main Java ME entry point for Harvest Chronicles.
 */
public final class HarvestMIDlet extends MIDlet {
    private HarvestCanvas game;

    public void startApp() {
        if (game == null) {
            game = new HarvestCanvas();
        }
        Display.getDisplay(this).setCurrent(game);
        game.resumeGame();
    }

    public void pauseApp() {
        if (game != null) {
            game.pauseGame();
        }
    }

    public void destroyApp(boolean unconditional) {
        if (game != null) {
            game.stopGame();
            game = null;
        }
    }
}
