package com.memory.Model;

public class Process {
    private String name;
    private int size;
    private int numberOfSegments;
    private String[] segmentNames;
    private int[] segmentSizes;
    private int[] segmentStartAddresses;

    public Process(String name, int size, int numberOfSegments, String[] segmentNames, int[] segmentSizes) {
        this.name = name;
        this.size = size;
        this.numberOfSegments = numberOfSegments;
        this.segmentNames = segmentNames;
        this.segmentSizes = segmentSizes;
        this.segmentStartAddresses = new int[numberOfSegments];
    }

    public String getName() {
        return name;
    }

    public int getSize() {
        return size;
    }

    public int getNumberOfSegments() {
        return numberOfSegments;
    }

    public String[] getSegmentNames() {
        return segmentNames;
    }

    public int[] getSegmentSizes() {
        return segmentSizes;
    }
    public int[] getSegmentStartAddresses() {
        return segmentStartAddresses;
    }

    public void setSegmentStartAddress(int index, int address) {
        segmentStartAddresses[index] = address;
    }
}
