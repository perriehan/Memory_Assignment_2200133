package com.memory.Model;

public class Hole {
    private int startAddress;
    private int size;

    public Hole(int startAddress, int size) {
        this.startAddress = startAddress;
        this.size = size;
    }

    public int getStartAddress() {
        return startAddress;
    }

    public int getSize() {
        return size;
    }
}
