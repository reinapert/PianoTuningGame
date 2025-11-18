import java.awt.Graphics;
import java.awt.event.KeyListener;

public interface Scene extends KeyListener {
    void update();
    void draw(Graphics g);
}
