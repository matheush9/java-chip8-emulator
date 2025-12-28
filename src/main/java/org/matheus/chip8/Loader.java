package org.matheus.chip8;

import org.matheus.chip8.sound.Sound;

import javax.sound.sampled.LineUnavailableException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.matheus.chip8.Consts.FONT_START_ADDRESS;
import static org.matheus.chip8.Consts.ROM_START_ADDRESS;

public class Loader {
    public final Data data;

    Loader() {
        data = new Data();
    }

    public void loadEssential() throws LineUnavailableException {
        reserveFontMemory();
        newSoundChannel();
    }

    public static void loadRomIntoMemory(Path path, Data data) throws IOException {
        String fileName = path.getFileName().toString().toLowerCase();

        if (!fileName.endsWith(".ch8")) {
            throw new IOException("Please select a .ch8 ROM file.");
        }

        byte[] romBytes = Files.newInputStream(path).readAllBytes();

        data.loadBytes(romBytes, ROM_START_ADDRESS);

        data.setROMLoaded(true);
    }

    private void reserveFontMemory() {
        byte[] fonts = new byte[Fonts.FONTS.length];
        for (int i = 0; i < Fonts.FONTS.length; i++) {
            fonts[i] = (byte) (Fonts.FONTS[i] & 0xFF);
        }
        data.loadBytes(fonts, FONT_START_ADDRESS);
    }

    private void newSoundChannel() throws LineUnavailableException {
        data.setSound(new Sound());
    }
}
