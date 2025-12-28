package org.matheus.chip8;

public class Consts {
    public static final int FONT_START_ADDRESS = 80;
    public static final int ROM_START_ADDRESS = 512;
    public static final int CPU_HZ = 500;
    public static final long CYCLE_TIME = 1_000_000_000L / CPU_HZ;
    public static final long INTERVAL = 1_000_000_000L / 60;
}
