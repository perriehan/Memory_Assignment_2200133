package com.memory.Model;

import java.util.Vector;

public class Memory {
    private int totalSize;
    private Vector<Hole> holes;
    private Vector<Hole> originalHoles;
    private Vector<Process> processes;
    private Vector<SegmentAllocation> segmentAllocations;

    public Memory(int totalSize, Vector<Hole> holes, Vector<Process> processes) {
        this.totalSize = totalSize;
        this.holes = holes;
        this.originalHoles = new Vector<>();
        this.processes = processes;
        this.segmentAllocations = new Vector<>();
    }
    
    public void saveOriginalHoles() {
        originalHoles.clear();
        for (Hole h : holes) {
            originalHoles.add(new Hole(h.getStartAddress(), h.getSize()));
        }
    }
    
    public void resetHoles() {
        holes.clear();
        for (Hole h : originalHoles) {
            holes.add(new Hole(h.getStartAddress(), h.getSize()));
        }
    }


    public void coalesceHoles() {
        holes.sort((a, b) -> Integer.compare(a.getStartAddress(), b.getStartAddress()));
        int i = 0;
        while (i < holes.size() - 1) {
            Hole cur = holes.get(i);
            Hole nxt = holes.get(i + 1);
            if (cur.getStartAddress() + cur.getSize() == nxt.getStartAddress()) {
                holes.set(i, new Hole(cur.getStartAddress(), cur.getSize() + nxt.getSize()));
                holes.remove(i + 1);
            } else {
                i++;
            }
        }
    }
    
    public int getTotalSize() {
        return totalSize;
    }

    public Vector<Hole> getHoles() {
        return holes;
    }

    public Vector<Process> getProcesses() {
        return processes;
    }

    public Vector<SegmentAllocation> getSegmentAllocations() {
        return segmentAllocations;
    }
}
