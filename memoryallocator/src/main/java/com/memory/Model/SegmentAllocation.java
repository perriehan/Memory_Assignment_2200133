package com.memory.Model;

public class SegmentAllocation {
    private String processName;
    private String segmentName;
    private int startAddress;
    private int size;

    public SegmentAllocation(String processName, String segmentName, int startAddress, int size) {
        this.processName = processName;
        this.segmentName = segmentName;
        this.startAddress = startAddress;
        this.size = size;
    }

    public String getProcessName() {
        return processName;
    }
    
    public int getProcessId() {
        return processName.hashCode();
    }

    public String getSegmentName() {
        return segmentName;
    }

    public int getStartAddress() {
        return startAddress;
    }

    public int getSize() {
        return size;
    }

    public int getEndAddress() {
        return startAddress + size;
    }
}
