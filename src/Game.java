import java.awt.Dimension;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

import javax.sound.midi.MidiUnavailableException;
import javax.swing.JPanel;

public class Game extends JPanel implements KeyListener {
    private Scene currentScene;

    public Game() throws MidiUnavailableException{
        this.addKeyListener(this);
        this.setFocusable(true);

        currentScene = new PianoTuningScene();
    }

    public void run() {
        while (true) {
            currentScene.update();
            this.repaint();

            try {
                Thread.sleep(16);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(800, 600);
    }

    @Override
    protected void paintComponent(java.awt.Graphics g) {
        super.paintComponent(g);
        currentScene.draw(g);
    }

    @Override
    public void keyTyped(KeyEvent e) {
        currentScene.keyTyped(e);
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_ENTER) {
            try {
                currentScene = new PianoTuningScene();
            } catch (MidiUnavailableException ex) {
                ex.printStackTrace();
            }
            return;
        }

        currentScene.keyPressed(e);
    }

    @Override
    public void keyReleased(KeyEvent e) {
        currentScene.keyReleased(e);
    }
}
