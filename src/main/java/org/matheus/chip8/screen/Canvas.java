package org.matheus.chip8.screen;

import org.matheus.chip8.Data;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.image.BufferedImage;

public class Canvas extends JPanel implements KeyListener {
    private final BufferedImage image;
    private final Data data;

    public Canvas(Data data) {
        this.data = data;
        setBackground(Color.black);
        image = new BufferedImage(64, 32, BufferedImage.TYPE_INT_RGB);
        setFocusable(true);
        setFocusTraversalKeysEnabled(false);
        addKeyListener(this);
    }

    @Override
    public void paint(Graphics g) {
        super.paint(g);

        Graphics2D g2d = (Graphics2D) g;
        g2d.setColor(Color.green);

        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        int windowWidth = getWidth();
        int windowHeight = getHeight();

        g2d.drawImage(image, 0, 0, windowWidth, windowHeight, null);
    }

    public void render() {
        for (int y = 0; y < 32; y++) {
            for (int x = 0; x < 64; x++) {
                if (data.getPixel(y, x)) {
                    image.setRGB(x, y, Color.GREEN.getRGB());
                } else {
                    image.setRGB(x, y, Color.BLACK.getRGB());
                }
            }
        }
        this.repaint();
    }

    @Override
    public void keyTyped(KeyEvent e) {

    }

    private void pressKey(int idx, long now) {
        synchronized (data.getKeyLock()) {
            data.setKeyPressed(idx, true);
            data.setLastKeyPressed(idx);
            data.setLastKeyTime(now);
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int keyCode = e.getKeyCode();
        long now = System.currentTimeMillis();
        switch (keyCode) {
            case KeyEvent.VK_1: pressKey(0x1, now); break;
            case KeyEvent.VK_2: pressKey(0x2, now); break;
            case KeyEvent.VK_3: pressKey(0x3, now); break;
            case KeyEvent.VK_4: pressKey(0xC, now); break;

            case KeyEvent.VK_Q: pressKey(0x4, now); break;
            case KeyEvent.VK_W: pressKey(0x5, now); break;
            case KeyEvent.VK_E: pressKey(0x6, now); break;
            case KeyEvent.VK_R: pressKey(0xD, now); break;

            case KeyEvent.VK_A: pressKey(0x7, now); break;
            case KeyEvent.VK_S: pressKey(0x8, now); break;
            case KeyEvent.VK_D: pressKey(0x9, now); break;
            case KeyEvent.VK_F: pressKey(0xE, now); break;

            case KeyEvent.VK_Z: pressKey(0xA, now); break;
            case KeyEvent.VK_X: pressKey(0x0, now); break;
            case KeyEvent.VK_C: pressKey(0xB, now); break;
            case KeyEvent.VK_V: pressKey(0xF, now); break;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int keyCode = e.getKeyCode();
        switch (keyCode) {
            case KeyEvent.VK_1: synchronized (data.getKeyLock()) { data.setKeyPressed(0x1, false); } break;
            case KeyEvent.VK_2: synchronized (data.getKeyLock()) { data.setKeyPressed(0x2, false); } break;
            case KeyEvent.VK_3: synchronized (data.getKeyLock()) { data.setKeyPressed(0x3, false); } break;
            case KeyEvent.VK_4: synchronized (data.getKeyLock()) { data.setKeyPressed(0xC, false); } break;

            case KeyEvent.VK_Q: synchronized (data.getKeyLock()) { data.setKeyPressed(0x4, false); } break;
            case KeyEvent.VK_W: synchronized (data.getKeyLock()) { data.setKeyPressed(0x5, false); } break;
            case KeyEvent.VK_E: synchronized (data.getKeyLock()) { data.setKeyPressed(0x6, false); } break;
            case KeyEvent.VK_R: synchronized (data.getKeyLock()) { data.setKeyPressed(0xD, false); } break;

            case KeyEvent.VK_A: synchronized (data.getKeyLock()) { data.setKeyPressed(0x7, false); } break;
            case KeyEvent.VK_S: synchronized (data.getKeyLock()) { data.setKeyPressed(0x8, false); } break;
            case KeyEvent.VK_D: synchronized (data.getKeyLock()) { data.setKeyPressed(0x9, false); } break;
            case KeyEvent.VK_F: synchronized (data.getKeyLock()) { data.setKeyPressed(0xE, false); } break;

            case KeyEvent.VK_Z: synchronized (data.getKeyLock()) { data.setKeyPressed(0xA, false); } break;
            case KeyEvent.VK_X: synchronized (data.getKeyLock()) { data.setKeyPressed(0x0, false); } break;
            case KeyEvent.VK_C: synchronized (data.getKeyLock()) { data.setKeyPressed(0xB, false); } break;
            case KeyEvent.VK_V: synchronized (data.getKeyLock()) { data.setKeyPressed(0xF, false); } break;
        }
    }
}
