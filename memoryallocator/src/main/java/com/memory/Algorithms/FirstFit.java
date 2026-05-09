package com.memory.Algorithms;
import com.memory.Model.Hole;
import com.memory.Model.Memory;
import com.memory.Model.Process;
public class FirstFit {
    public static void allocate(Memory memory) {
        for (Process process : memory.getProcesses()) {
            for (int i=0;i<process.getNumberOfSegments();i++) {
                int segmentSize = process.getSegmentSizes()[i];
                boolean allocated = false;
                for (int j = 0; j < memory.getHoles().size(); j++) {
                    Hole hole = memory.getHoles().get(j);
                    if (hole.getSize() >= segmentSize) {

                        int remainingSize = hole.getSize() - segmentSize;
                        memory.getHoles().set(j, new Hole(hole.getStartAddress() + segmentSize, remainingSize));
                        allocated = true;
                        break;
                    }
                }
                if (!allocated) {
                    System.out.println("Process " + process.getName() + " cannot be allocated.");
                    break;
                }
            }
        }
    }
}