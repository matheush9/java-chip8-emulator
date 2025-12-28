package org.matheus.chip8;

import org.matheus.chip8.screen.Canvas;
import org.matheus.chip8.sound.Sound;

import java.util.Stack;

public class Data {
    private int[] memory = new int[4096];
    private int registerI;
    private int programCounter;
    private Stack<Integer> stack = new Stack<>();
    private volatile int delayTimer = 0;
    private volatile int soundTimer = 0;
    private int[] registers = new int[16];
    private boolean[] keys = new boolean[16];
    private boolean[][] screen = new boolean[32][64];
    private Canvas canvas;
    private volatile boolean drawFlag;
    private volatile int lastKeyPressed = -1;
    private volatile long lastKeyTime;
    private final Object keyLock = new Object();
    private Sound sound;
    private boolean isROMLoaded;

    public int readByte(int addr) {
        if (addr < 0 || addr >= memory.length) return 0;
        return memory[addr] & 0xFF;
    }

    public void writeByte(int addr, int value) {
        if (addr < 0 || addr >= memory.length) return;
        memory[addr] = value & 0xFF;
    }

    public void loadBytes(byte[] src, int destAddr) {
        for (int i = 0; i < src.length; i++) {
            writeByte(destAddr + i, src[i] & 0xFF);
        }
    }

    public int memoryLength() { return memory.length; }

    public int getRegisterI() {
        return registerI;
    }

    public void setRegisterI(int registerI) {
        this.registerI = registerI;
    }

    public int getProgramCounter() {
        return programCounter;
    }

    public void setProgramCounter(int programCounter) {
        this.programCounter = programCounter;
    }

    public void pushStack(int value) {
        stack.push(value);
    }
    public int popStack() {
        return stack.pop();
    }

    public int getDelayTimer() {
        return delayTimer;
    }
    public void setDelayTimer(int delayTimer) {
        this.delayTimer = delayTimer;
    }

    public int getSoundTimer() {
        return soundTimer;
    }
    public void setSoundTimer(int soundTimer) {
        this.soundTimer = soundTimer;
    }

    public int getRegister(int idx) {
        if (idx < 0 || idx >= registers.length) return 0;
        return registers[idx] & 0xFF;
    }

    public void setRegister(int idx, int value) {
        if (idx < 0 || idx >= registers.length) return;
        registers[idx] = value & 0xFF;
    }

    public int registersLength() {
        return registers.length;
    }

    public boolean isKeyPressed(int idx) {
        if (idx < 0 || idx >= keys.length) return false;
        return keys[idx];
    }

    public void setKeyPressed(int idx, boolean pressed) {
        if (idx < 0 || idx >= keys.length) return;
        keys[idx] = pressed;
    }

    public int keysLength() {
        return keys.length;
    }

    public Object getKeyLock() {
        return keyLock;
    }

    public int getLastKeyPressed() {
        return lastKeyPressed;
    }
    public void setLastKeyPressed(int lastKeyPressed) {
        this.lastKeyPressed = lastKeyPressed;
    }

    public long getLastKeyTime() {
        return lastKeyTime;
    }
    public void setLastKeyTime(long lastKeyTime) {
        this.lastKeyTime = lastKeyTime;
    }

    public boolean getPixel(int y, int x) {
        if (y < 0 || y >= screen.length) return false;
        if (x < 0 || x >= screen[0].length) return false;
        return screen[y][x];
    }

    public void setPixel(int y, int x, boolean value) {
        if (y < 0 || y >= screen.length) return;
        if (x < 0 || x >= screen[0].length) return;
        screen[y][x] = value;
    }

    public boolean togglePixel(int y, int x) {
        boolean prev = getPixel(y, x);
        setPixel(y, x, !prev);
        return prev;
    }

    public void clearScreen() {
        this.screen = new boolean[32][64];
    }

    public Canvas getCanvas() {
        return canvas;
    }

    public void setCanvas(Canvas canvas) {
        this.canvas = canvas;
    }

    public Sound getSound() {
        return sound;
    }
    public void setSound(Sound sound) {
        this.sound = sound;
    }

    public boolean isROMLoaded() {
        return isROMLoaded;
    }

    public void setROMLoaded(boolean ROMLoaded) {
        isROMLoaded = ROMLoaded;
    }

    public boolean isDrawFlag() {
        return drawFlag;
    }

    public void setDrawFlag(boolean drawFlag) {
        this.drawFlag = drawFlag;
    }
}
