package org.matheus.chip8;

import static org.matheus.chip8.Consts.CYCLE_TIME;
import static org.matheus.chip8.Consts.INTERVAL;

public class EmulatedCPU {
    private final Data data;
    private final Instructions instructionsRunner;

    EmulatedCPU(Data data) {
        this.data = data;
        this.instructionsRunner = new Instructions(data);
    }

    public void startCycle() {
        try {
            Timers timers = new Timers(data);
            timers.startTimers();
            fetchIfROMIsPresent();
        } catch (Exception e) {
            System.out.println("Unknown fatal error: " + e.getMessage());
        }
    }

    private void fetchIfROMIsPresent() throws InterruptedException {
        while (true) {
            if (data.isROMLoaded()) {
                fetch();
            }
            Thread.sleep(500);
        }
    }

    private void fetch() {
        try {
            data.setProgramCounter(Consts.ROM_START_ADDRESS);

            long lastCycle = System.nanoTime();
            long lastFrameUpdate = System.nanoTime();
            long accumulator = 0;

            while (true) {
                long now = System.nanoTime();
                accumulator += (now - lastCycle);
                lastCycle = now;

                while (accumulator >= CYCLE_TIME) {
                    int pc = data.getProgramCounter();
                    int hi = data.readByte(pc);
                    int lo = data.readByte(pc + 1);
                    int instruction = ((hi << 8) | lo) & 0xFFFF;
                    data.setProgramCounter(pc + 2);

                    decode(instruction);

                    accumulator -= CYCLE_TIME;
                }

                if (data.isDrawFlag() && (now - lastFrameUpdate) >= INTERVAL) {
                    data.getCanvas().render();
                    lastFrameUpdate = now;
                    data.setDrawFlag(false);
                }
                Thread.sleep(0, 100_000);
            }
        } catch (Exception e) {
            System.out.println("Unknown fatal error: " + e.getMessage());
        }
    }

    private void decode(int instruction) {
        int firstNibble = (instruction & 0xF000) >> 12;
        int registerX = (instruction & 0x0F00) >> 8;
        int registerY = (instruction & 0x00F0) >> 4;
        int N = (instruction & 0x000F);
        int NN = (instruction & 0x00FF);
        int NNN = (instruction & 0x0FFF);

        switch (firstNibble) {
            case 0x0000:
                if (NN == 0xE0) {
                    instructionsRunner.clearScreen();
                } else if (NN == 0xEE) {
                    instructionsRunner.returnFromSubroutine();
                }
                break;
            case 0x1: //OK #####################
                instructionsRunner.jump(NNN);
                break;
            case 0x2:
                instructionsRunner.callSubroutine(NNN);
                break;
            case 0x3:
                instructionsRunner.skipConditionallyEqVXNN(registerX, NN);
                break;
            case 0x4:
                instructionsRunner.skipConditionallyNEqVXNN(registerX, NN);
                break;
            case 0x5:
                if ((instruction & 0xF00F) == 0x5000) {
                    instructionsRunner.skipConditionallyEqVXVY(registerX, registerY);
                }
                break;
            case 0x9:
                if ((instruction & 0xF00F) == 0x9000) {
                    instructionsRunner.skipConditionallyNEqVXVY(registerX, registerY);
                }
                break;
            case 0x6:
                instructionsRunner.setRegisterValue(registerX, NN);
                break;
            case 0x7:
                instructionsRunner.addRegisterValue(registerX, NN);
                break;
            case 0x8:
                switch (N) {
                    case 0x0:
                        instructionsRunner.setRegisterValueToVY(registerX, registerY);
                        break;
                    case 0x1:
                        instructionsRunner.setRegisterValueToORVXVY(registerX, registerY);
                        break;
                    case 0x2:
                        instructionsRunner.setRegisterValueToANDVXVY(registerX, registerY);
                        break;
                    case 0x3:
                        instructionsRunner.setRegisterValueToXORVXVY(registerX, registerY);
                        break;
                    case 0x4:
                        instructionsRunner.addRegisterVXVY(registerX, registerY);
                        break;
                    case 0x5:
                        instructionsRunner.subtractRegistersVXVY(registerX, registerY, false);
                        break;
                    case 0x7:
                        instructionsRunner.subtractRegistersVXVY(registerX, registerY, true);
                        break;
                    case 0x6:
                        instructionsRunner.rightShift(registerX, registerY);
                        break;
                    case 0xE:
                        instructionsRunner.leftShift(registerX, registerY);
                        break;
                }
                break;
            case 0xA:
                instructionsRunner.setRegisterIValue(NNN);
                break;
            case 0xB:
                instructionsRunner.jumpWithOffSet(registerX, NNN);
                break;
            case 0xC:
                instructionsRunner.random(registerX, NN);
                break;
            case 0xD:
                instructionsRunner.display(registerX, registerY, N);
                break;
            case 0xE:
                if (NN == 0x9E) {
                    instructionsRunner.skipIfKeyPressed(registerX);
                } else if (NN == 0xA1) {
                    instructionsRunner.skipIfKeyNotPressed(registerX);
                }
                break;
            case 0xF:
                switch (NN) {
                    case 0x07:
                        instructionsRunner.setVXToDelayTimer(registerX);
                        break;
                    case 0x15:
                        instructionsRunner.setDelayTimer(registerX);
                        break;
                    case 0x18:
                        instructionsRunner.setSoundTimer(registerX);
                        break;
                    case 0x1E:
                        instructionsRunner.addToIndex(registerX);
                        break;
                    case 0x0A:
                        instructionsRunner.getKey(registerX);
                        break;
                    case 0x29:
                        instructionsRunner.fontCharacter(registerX);
                        break;
                    case 0x33:
                        instructionsRunner.binaryCodedDecimalConversion(registerX);
                        break;
                    case 0x55:
                        instructionsRunner.storeMemory(registerX);
                        break;
                    case 0x65:
                        instructionsRunner.loadMemory(registerX);
                        break;
                }
        }
    }
}
