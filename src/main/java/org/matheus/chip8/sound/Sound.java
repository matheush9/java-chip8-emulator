package org.matheus.chip8.sound;

import javax.sound.sampled.*;
import java.util.Arrays;

public class Sound implements Runnable {

    private static final int SAMPLE_RATE = 44100;
    private static final int FREQUENCY = 440;
    private static final int AMPLITUDE = 127;
    private static final int BUFFER_SIZE = 512;

    private volatile boolean running = true;
    private volatile boolean playing = false;

    private SourceDataLine line;

    public Sound() throws LineUnavailableException {
        AudioFormat format = new AudioFormat(
                SAMPLE_RATE,
                8,
                1,
                true,
                false
        );
        line = AudioSystem.getSourceDataLine(format);
        line.open(format);
        line.start();

        Thread audioThread = new Thread(this, "sound");
        audioThread.setDaemon(true);
        audioThread.start();
    }

    public void beep() {
        playing = true;
    }

    public void stop() {
        playing = false;
    }

    @Override
    public void run() {
        byte[] buffer = new byte[BUFFER_SIZE];
        double phase = 0.0;
        double phaseIncrement = (double) FREQUENCY / SAMPLE_RATE;

        while (running) {
            if (playing) {
                for (int i = 0; i < buffer.length; i++) {
                    buffer[i] = (phase < 0.5) ? (byte) AMPLITUDE : (byte) -AMPLITUDE;
                    phase += phaseIncrement;
                    if (phase >= 1.0) phase -= 1.0;
                }
                line.write(buffer, 0, buffer.length);
            } else {
                Arrays.fill(buffer, (byte) 0);
                line.write(buffer, 0, buffer.length);
            }
        }

        line.drain();
        line.close();
    }
}
