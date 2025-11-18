import java.awt.Graphics;
import java.awt.event.KeyEvent;
import java.util.HashSet;

import javax.sound.midi.MidiUnavailableException;

public class PianoTuningScene implements Scene {
    private HashSet<Integer> keysPressed;
    private Piano piano;

    public PianoTuningScene() throws MidiUnavailableException{
        keysPressed = new HashSet<>();
        piano = new Piano();
    }

    @Override
    public void update() {}

    @Override
    public void draw(Graphics g) {
        piano.drawKeyboard(g, 800, 400);
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (keysPressed.contains(e.getKeyCode())) {
            return; // Key is already pressed
        }
        keysPressed.add(e.getKeyCode());

        switch (e.getKeyCode()) {
        case KeyEvent.VK_A:
            piano.playKey(0);
            break;
        case KeyEvent.VK_W:
            piano.playKey(1);
            break;
        case KeyEvent.VK_S:
            piano.playKey(2);
            break;
        case KeyEvent.VK_E:
            piano.playKey(3);
            break;
        case KeyEvent.VK_D:
            piano.playKey(4);
            break;
        case KeyEvent.VK_R:
            piano.playKey(5);
            break;
        case KeyEvent.VK_F:
            piano.playKey(6);
            break;
        case KeyEvent.VK_G:
            piano.playKey(7);
            break;
        case KeyEvent.VK_Y:
            piano.playKey(8);
            break;
        case KeyEvent.VK_H:
            piano.playKey(9);
            break;
        case KeyEvent.VK_U:
            piano.playKey(10);
            break;
        case KeyEvent.VK_J:
            piano.playKey(11);
            break;
        case KeyEvent.VK_K:
            piano.playKey(12);
            break;
        case KeyEvent.VK_O:
            piano.playKey(13);
            break;
        case KeyEvent.VK_L:
            piano.playKey(14);
            break;
        case KeyEvent.VK_P:
            piano.playKey(15);
            break;
        case KeyEvent.VK_SEMICOLON:
            piano.playKey(16);
            break;
        case KeyEvent.VK_RIGHT:
            piano.tuneLastPressedKey(0.01);
            break;
        case KeyEvent.VK_LEFT:
            piano.tuneLastPressedKey(-0.01);
            break;
        case KeyEvent.VK_SPACE:
            piano.playTuningFork();
            break;
        case KeyEvent.VK_Z:
            piano.setShowScoreForLastKey(true);
            break;
        case KeyEvent.VK_X:
            piano.setShowStats(true);
            break;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        keysPressed.remove(e.getKeyCode());

        switch (e.getKeyCode()) {
        case KeyEvent.VK_A:
            piano.releaseKey(0);
            break;
        case KeyEvent.VK_W:
            piano.releaseKey(1);
            break;
        case KeyEvent.VK_S:
            piano.releaseKey(2);
            break;
        case KeyEvent.VK_E:
            piano.releaseKey(3);
            break;
        case KeyEvent.VK_D:
            piano.releaseKey(4);
            break;
        case KeyEvent.VK_R:
            piano.releaseKey(5);
            break;
        case KeyEvent.VK_F:
            piano.releaseKey(6);
            break;
        case KeyEvent.VK_G:
            piano.releaseKey(7);
            break;
        case KeyEvent.VK_Y:
            piano.releaseKey(8);
            break;
        case KeyEvent.VK_H:
            piano.releaseKey(9);
            break;
        case KeyEvent.VK_U:
            piano.releaseKey(10);
            break;
        case KeyEvent.VK_J:
            piano.releaseKey(11);
            break;
        case KeyEvent.VK_K:
            piano.releaseKey(12);
            break;
        case KeyEvent.VK_O:
            piano.releaseKey(13);
            break;
        case KeyEvent.VK_L:
            piano.releaseKey(14);
            break;
        case KeyEvent.VK_P:
            piano.releaseKey(15);
            break;
        case KeyEvent.VK_SEMICOLON:
            piano.releaseKey(16);
            break;
        case KeyEvent.VK_SPACE:
            piano.releaseTuningFork();
            break;
        case KeyEvent.VK_Z:
            piano.setShowScoreForLastKey(false);
            break;
        case KeyEvent.VK_X:
            piano.setShowStats(false);
            break;
        }
    }
}
