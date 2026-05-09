package com.memory.Algorithms;
import com.memory.Model.Hole;
import com.memory.Model.Memory;
import com.memory.Model.Process;
public class BestFit {
    public static void allocate(Memory memory) {
        for (Process process : memory.getProcesses()) {
            for (int i=0;i<process.getNumberOfSegments();i++) {
                int segmentSize = process.getSegmentSizes()[i];
                boolean allocated = false;
                Hole bestHole = null;
                int bestIndex = -1;
                for (int j = 0; j < memory.getHoles().size(); j++) {
                    Hole hole = memory.getHoles().get(j);
                    if (hole.getSize() >= segmentSize) {
                        if (bestHole == null || hole.getSize() < bestHole.getSize()) {
                            bestHole = hole;
                            bestIndex = j;
                        }
                    }
                }
                if (bestHole != null) {

                    int remainingSize = bestHole.getSize() - segmentSize;
                    memory.getHoles().set(bestIndex, new Hole(bestHole.getStartAddress() + segmentSize, remainingSize));
                    allocated = true;
                }
                if (!allocated) {
                    System.out.println("Process " + process.getName() + " cannot be allocated.");
                    break;
                }
            }
        }
    }
}
