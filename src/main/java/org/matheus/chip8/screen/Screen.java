package org.matheus.chip8.screen;

import org.matheus.chip8.Data;
import org.matheus.chip8.Loader;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.nio.file.Path;

public class Screen {
    public static void printInConsole(Data data) {
        StringBuilder screen = new StringBuilder();
        for (int y = 0; y < 32; y++) {
            for (int x = 0; x < 64; x++) {
                if (data.getPixel(y, x)) {
                    screen.append("\u2588");
                } else {
                    screen.append(" ");
                }
            }
            screen.append("\n");
        }
        System.out.println(screen);
    }

    public static void renderOnWindow(Data data) {
        JFrame jFrame = createFrame(data);
        createMenu(data, jFrame);

        Canvas canvas = new Canvas(data);
        jFrame.getContentPane().add(canvas, BorderLayout.CENTER);
        data.setCanvas(canvas);

        jFrame.setLocationRelativeTo(null);
        jFrame.setVisible(true);
        jFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        SwingUtilities.invokeLater(canvas::requestFocusInWindow);
    }

    private static JFrame createFrame(Data data) {
        JFrame jFrame = new MainFrame(data);

        jFrame.setName("chip8");
        jFrame.setSize(900, 700);

        return jFrame;
    }

    private static void createMenu(Data data, JFrame jFrame) {
        JMenuBar menuBar = new JMenuBar();
        JMenu menu = new JMenu("Options");
        JMenuItem item = new JMenuItem("Select ROM");
        menuBar.add(menu);
        menu.add(item);
        jFrame.setJMenuBar(menuBar);

        item.setEnabled(!data.isROMLoaded());

        item.addActionListener(e ->
            {
                JFrame topFrame = (JFrame) SwingUtilities.getWindowAncestor(jFrame);
                JFileChooser fileChooser = new JFileChooser();
                int returnValue = fileChooser.showOpenDialog(topFrame);
                if (returnValue == JFileChooser.APPROVE_OPTION) {
                    java.io.File selectedFile = fileChooser.getSelectedFile();
                    try {
                        Loader.loadRomIntoMemory(Path.of(selectedFile.getAbsolutePath()), data);
                        item.setEnabled(false);
                    } catch (IOException ex) {
                        JOptionPane.showMessageDialog(
                                jFrame,
                                ex.getMessage(),
                                "Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                }
            }
        );
    }
}
