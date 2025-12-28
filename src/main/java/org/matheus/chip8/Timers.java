package org.matheus.chip8;

import static org.matheus.chip8.Consts.INTERVAL;

public class Timers {
    private final Data data;

    public Timers(Data data) {
        this.data = data;
    }

    public void startTimers() {
        Thread.startVirtualThread(this::delayTimerRun);
        Thread.startVirtualThread(this::soundTimerRun);
    }

    private void delayTimerRun()  {
        long lastTime = System.nanoTime();
        try {
            while (true) {
                long now = System.nanoTime();
                if (now - lastTime >= INTERVAL) {
                    int current = data.getDelayTimer();
                    if (current > 0) {
                        data.setDelayTimer(current - 1);
                    }
                    lastTime += INTERVAL;
                }
                Thread.sleep(0, 100_000);
            }
        } catch (Exception e) {
            System.out.println("Unknown fatal error: " + e.getMessage());
        }
    }

    private void soundTimerRun()  {
        long lastTime = System.nanoTime();
        try {
            while (true) {
                long now = System.nanoTime();
                if (now - lastTime >= INTERVAL) {
                    int current = data.getSoundTimer();
                    if (current > 0) {
                        data.setSoundTimer(current - 1);
                        data.getSound().beep();
                    } else {
                        data.getSound().stop();
                    }
                    lastTime += INTERVAL;
                }
                Thread.sleep(0, 100_000);
            }
        } catch (Exception e) {
            System.out.println("Unknown fatal error: " + e.getMessage());
        }
    }

}
