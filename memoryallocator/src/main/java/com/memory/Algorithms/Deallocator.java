package com.memory.Algorithms;
import com.memory.Model.Process;
import com.memory.Model.Hole;
import com.memory.Model.Memory;
public class Deallocator {
    public static void deallocate(Memory memory, Process process) {
        for (int i=0;i<process.getNumberOfSegments();i++) {
            int segmentSize = process.getSegmentSizes()[i];
            int startAddress = process.getSegmentStartAddresses()[i];
            Hole newHole = new Hole(startAddress, segmentSize);
            memory.getHoles().add(newHole);
        }
        memory.coalesceHoles();
    }
}
