package org.matheus.chip8;

import static org.matheus.chip8.Consts.FONT_START_ADDRESS;

public class Instructions {

    private final Data data;

    Instructions(Data data) {
        this.data = data;
    }

    public void clearScreen() {
        data.clearScreen();
        data.setDrawFlag(true);
        data.getCanvas().render();
    }

    public void jump(int location) {
        data.setProgramCounter(location);
    }

    public void callSubroutine(int location) {
        data.pushStack(data.getProgramCounter());
        jump(location);
    }

    public void returnFromSubroutine() {
        data.setProgramCounter(data.popStack());
    }

    public void skipConditionallyEqVXNN(int VX, int NN) {
        if (data.getRegister(VX) == NN) {
            data.setProgramCounter(data.getProgramCounter() + 2);
        }
    }

    public void skipConditionallyNEqVXNN(int VX, int NN) {
        if (data.getRegister(VX) != NN) {
            data.setProgramCounter(data.getProgramCounter() + 2);
        }
    }

    public void skipConditionallyEqVXVY(int VX, int VY) {
        if (data.getRegister(VX) == data.getRegister(VY)) {
            data.setProgramCounter(data.getProgramCounter() + 2);
        }
    }

    public void skipConditionallyNEqVXVY(int VX, int VY) {
        if (data.getRegister(VX) != data.getRegister(VY)) {
            data.setProgramCounter(data.getProgramCounter() + 2);
        }
    }

    public void setRegisterValue(int VX, int NN) {
        data.setRegister(VX, NN & 0xFF);
    }

    public void addRegisterValue(int VX, int NN) {
        data.setRegister(VX, (data.getRegister(VX) + NN) & 0xFF);
    }

    public void setRegisterValueToVY(int VX, int VY) {
        data.setRegister(VX, data.getRegister(VY) & 0xFF);
    }

    public void setRegisterValueToORVXVY(int VX, int VY) {
        data.setRegister(VX, (data.getRegister(VX) | data.getRegister(VY)) & 0xFF);
    }

    public void setRegisterValueToANDVXVY(int VX, int VY) {
        data.setRegister(VX, (data.getRegister(VX) & data.getRegister(VY)) & 0xFF);
    }

    public void setRegisterValueToXORVXVY(int VX, int VY) {
        data.setRegister(VX, (data.getRegister(VX) ^ data.getRegister(VY)) & 0xFF);
    }

    public void addRegisterVXVY(int VX, int VY) {
        int result = data.getRegister(VX) + data.getRegister(VY);
        if (result > 255) {
            data.setRegister(15, 1);
        } else {
            data.setRegister(15, 0);
        }
        data.setRegister(VX, (result & 0xFF));
    }

    public void subtractRegistersVXVY(int VX, int VY, boolean inverse) {
        int firstOperand = VX;
        int secondOperand = VY;
        if (inverse) {
            firstOperand = VY;
            secondOperand = VX;
        }

        if (data.getRegister(firstOperand) > data.getRegister(secondOperand)) {
            data.setRegister(15, 1);
        } else {
            data.setRegister(15, 0);
        }

        int result = (data.getRegister(firstOperand) - data.getRegister(secondOperand));
        data.setRegister(VX, (result & 0xFF));
    }

    public void leftShift(int VX, int VY) {
        data.setRegister(VX, data.getRegister(VY));
        int MSB = ((data.getRegister(VX) & 0x80) >> 7);
        data.setRegister(15, MSB);
        data.setRegister(VX, ((data.getRegister(VX) << 1) & 0xFF));
    }

    public void rightShift(int VX, int VY) {
        data.setRegister(VX, data.getRegister(VY));
        int LSB = (data.getRegister(VX) & 1);
        data.setRegister(15, LSB);
        data.setRegister(VX, ((data.getRegister(VX) >> 1) & 0xFF));
    }

    public void setRegisterIValue(int NNN) {
        data.setRegisterI(NNN & 0xFFF);
    }

    public void jumpWithOffSet(int VX, int NNN) {
        data.setProgramCounter(((NNN + (data.getRegister(0) & 0xFF)) & 0xFFF));
    }

    public void random(int VX, int NN) {
        int result = (int) (Math.random() * 256);
        data.setRegister(VX, (result & (NN & 0xFF)));
    }

    public void display(int VX, int VY, int N) {
        data.setRegister(15, 0);

        int startX = data.getRegister(VX);
        int startY = data.getRegister(VY);

        //N is sprite height
        for (int i = 0; i < N; i++) {
            int memIndex = data.getRegisterI() + i;
            if (memIndex < 0 || memIndex >= data.memoryLength()) {
                continue;
            }
            int spriteint = data.readByte(memIndex) & 0xFF;

            for (int bit = 0; bit < 8; bit++) {
                int spritePixel = (spriteint >> (7 - bit) & 1);
                if (spritePixel == 0) {
                    continue;
                }

                int x = ((startX + bit) % 64);
                if (x < 0) x += 64;
                int y = ((startY + i) % 32);
                if (y < 0) y += 32;

                boolean screenPixel = data.getPixel(y, x);
                if (screenPixel) {
                    data.setRegister(15, 1);
                }

                data.setPixel(y, x, !screenPixel);
            }
        }

        data.setDrawFlag(true);
    }

    public void getKey(int VX) {
        for (int i = 0; i < data.keysLength(); i++) {
            boolean pressed;
            synchronized (data.getKeyLock()) { pressed = data.isKeyPressed(i); }
            if (pressed) {
                data.setRegister(VX, i);
                return;
            }
        }

        data.setProgramCounter(data.getProgramCounter() - 2);
    }

    public void skipIfKeyPressed(int VX) {
        int keyIndex = data.getRegister(VX) & 0xFF;
        if (keyIndex < data.keysLength()) {
            long now = System.currentTimeMillis();
            boolean recentTap = (data.getLastKeyPressed() == keyIndex) && (now - data.getLastKeyTime() <= 200);
            if (data.isKeyPressed(keyIndex) || recentTap) {
                data.setProgramCounter(data.getProgramCounter() + 2);
            }
        }
    }

    public void skipIfKeyNotPressed(int VX) {
        int keyIndex = data.getRegister(VX) & 0xFF;
        if (keyIndex < data.keysLength()) {
            long now = System.currentTimeMillis();
            boolean recentTap = (data.getLastKeyPressed() == keyIndex) && (now - data.getLastKeyTime() <= 200);
            if (!data.isKeyPressed(keyIndex) && !recentTap) {
                data.setProgramCounter(data.getProgramCounter() + 2);
            }
        }
    }

    public void addToIndex(int VX) {
        data.setRegisterI((data.getRegisterI() + (data.getRegister(VX) & 0xFF)) & 0xFFF);
    }

    public void fontCharacter(int VX) {
        int fontNumber = (data.getRegister(VX) & 0x000F);
        data.setRegisterI((FONT_START_ADDRESS + (fontNumber * 5)) & 0xFFF);
    }

    public void binaryCodedDecimalConversion(int VX) {
        int value = data.getRegister(VX) & 0xFF;
        int idx0 = data.getRegisterI();
        if (idx0 >= 0 && idx0 < data.memoryLength()) {
            data.writeByte(idx0, (value / 100) & 0xFF);
        }
        int idx1 = data.getRegisterI() + 1;
        if (idx1 >= 0 && idx1 < data.memoryLength()) {
            data.writeByte(idx1, ((value / 10) % 10) & 0xFF);
        }
        int idx2 = data.getRegisterI() + 2;
        if (idx2 >= 0 && idx2 < data.memoryLength()) {
            data.writeByte(idx2, (value % 10) & 0xFF);
        }
    }

    public void storeMemory(int VX) {
        for (int i = 0; i <= VX; i++) {
            int memIndex = data.getRegisterI() + i;
            if (memIndex < 0 || memIndex >= data.memoryLength()) {
                break;
            }
            data.writeByte(memIndex, data.getRegister(i) & 0xFF);
        }
    }

    public void loadMemory(int VX) {
        for (int i = 0; i <= VX; i++) {
            int memIndex = data.getRegisterI() + i;
            if (memIndex < 0 || memIndex >= data.memoryLength()) {
                break;
            }
            data.setRegister(i, data.readByte(memIndex) & 0xFF);
        }
    }

    public void setVXToDelayTimer(int VX) {
        data.setRegister(VX, data.getDelayTimer() & 0xFF);
    }

    public void setDelayTimer(int VX) {
        data.setDelayTimer(data.getRegister(VX) & 0xFF);
    }

    public void setSoundTimer(int VX) {
        data.setSoundTimer(data.getRegister(VX) & 0xFF);
    }

}

