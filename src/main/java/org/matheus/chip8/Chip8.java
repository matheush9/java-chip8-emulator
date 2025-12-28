package org.matheus.chip8;

import org.matheus.chip8.screen.Screen;

import javax.sound.sampled.LineUnavailableException;

public class Chip8 {
    public static void main(String[] args) throws LineUnavailableException {
        Loader loader = new Loader();
        loader.loadEssential();

        Data data = loader.data;

        Screen.renderOnWindow(data);

        EmulatedCPU emulatedCPU = new EmulatedCPU(data);
        emulatedCPU.startCycle();
   }
}
