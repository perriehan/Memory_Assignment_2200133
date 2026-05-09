package com.memory.GUI;

import com.memory.Model.Hole;
import com.memory.Model.Memory;
import com.memory.Model.Process;
import com.memory.Model.SegmentAllocation;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;

public class PrimaryController {

    @FXML
    private TextField memorySizeField;

    @FXML
    private Button setMemoryButton;

    @FXML
    private TextField holeStartField;

    @FXML
    private TextField holeSizeField;

    @FXML
    private Button addHoleButton;

    @FXML
    private TextField processNameField;

    @FXML
    private TextField segmentsField;

    @FXML
    private Button addProcessButton;

    @FXML
    private ChoiceBox<String> algorithmChoice;

    @FXML
    private Button allocateButton;

    @FXML
    private TextField deallocateNameField;

    @FXML
    private Button deallocateButton;

    @FXML
    private TextArea memoryStateArea;

    @FXML
    private Canvas memoryCanvas;

    @FXML
    private TableView<SegmentTableRow> segmentTable;

    @FXML
    private TableColumn<SegmentTableRow, String> processIdColumn;

    @FXML
    private TableColumn<SegmentTableRow, String> segmentNameColumn;

    @FXML
    private TableColumn<SegmentTableRow, Integer> startAddressColumn;

    @FXML
    private TableColumn<SegmentTableRow, Integer> sizeColumn;

    private Memory memory;
    private ObservableList<SegmentTableRow> segmentTableData;
    private Map<String, Color> processColors;

    @FXML
    public void initialize() {
        algorithmChoice.setItems(FXCollections.observableArrayList("First Fit", "Best Fit"));
        algorithmChoice.setValue("First Fit");

        segmentTableData = FXCollections.observableArrayList();

        segmentTable.setItems(segmentTableData);


        processIdColumn.setCellValueFactory(new PropertyValueFactory<>("processName"));
        segmentNameColumn.setCellValueFactory(new PropertyValueFactory<>("segmentName"));
        startAddressColumn.setCellValueFactory(new PropertyValueFactory<>("startAddress"));
        sizeColumn.setCellValueFactory(new PropertyValueFactory<>("size"));

        processColors = new HashMap<>();
    }

    @FXML
    private void setMemory() {
        try {
            int size = Integer.parseInt(memorySizeField.getText());
            Vector<Hole> holes = new Vector<>();
            Vector<Process> processes = new Vector<>();
            memory = new Memory(size, holes, processes);
            segmentTableData.clear();
            updateDisplay();
        } catch (NumberFormatException e) {
            showAlert("Invalid memory size");
        }
    }

    @FXML
    private void addHole() {
        if (memory == null) {
            showAlert("Set memory size first");
            return;
        }
        try {
            int start = Integer.parseInt(holeStartField.getText());
            int size = Integer.parseInt(holeSizeField.getText());
            
            if (start < 0 || size <= 0 || start + size > memory.getTotalSize()) {
                showAlert("Invalid hole parameters");
                return;
            }

            Hole hole = new Hole(start, size);
            memory.getHoles().add(hole);
            memory.saveOriginalHoles();
            holeStartField.clear();
            holeSizeField.clear();
            updateDisplay();
        } catch (NumberFormatException e) {
            showAlert("Invalid hole values");
        }
    }

    @FXML
    private void addProcess() {
        if (memory == null) {
            showAlert("Set memory size first");
            return;
        }
        try {
            String name = processNameField.getText();
            if (name.isEmpty()) {
                showAlert("Enter process name");
                return;
            }

            String[] segmentParts = segmentsField.getText().split(",");
            String[] names = new String[segmentParts.length];
            int[] sizes = new int[segmentParts.length];
            int totalSize = 0;

            for (int i = 0; i < segmentParts.length; i++) {
                String[] parts = segmentParts[i].trim().split(":");
                if (parts.length != 2) {
                    showAlert("Format: SegmentName:Size (e.g., Code:50,Data:200)");
                    return;
                }
                names[i] = parts[0].trim();
                sizes[i] = Integer.parseInt(parts[1].trim());
                totalSize += sizes[i];
            }

            Process process = new Process(name, totalSize, segmentParts.length, names, sizes);
            memory.getProcesses().add(process);
            processNameField.clear();
            segmentsField.clear();
            updateDisplay();
        } catch (NumberFormatException e) {
            showAlert("Invalid segment data");
        }
    }

    @FXML
    private void allocate() {
        if (memory == null || memory.getProcesses().isEmpty()) {
            showAlert("Add processes and memory first");
            return;
        }
        


        String algo = algorithmChoice.getValue();
        String error = "";
        if ("First Fit".equals(algo)) {
            error = FirstFitAllocation.allocate(memory);
        } else if ("Best Fit".equals(algo)) {
            error = BestFitAllocation.allocate(memory);
        }

        if (!error.isEmpty()) {
            showAlert(error);
        }

        updateDisplay();
    }

    @FXML
    private void deallocate() {
        if (memory == null) {
            showAlert("Initialize memory first");
            return;
        }
        
        String name = deallocateNameField.getText();
        if (name.isEmpty()) {
            showAlert("Enter process name");
            return;
        }

        Process toRemove = null;
        for (Process p : memory.getProcesses()) {
            if (p.getName().equals(name)) {
                toRemove = p;
                break;
            }
        }

        if (toRemove != null) {

            com.memory.Algorithms.Deallocator.deallocate(memory, toRemove);
            memory.getProcesses().remove(toRemove);
            memory.getSegmentAllocations().removeIf(s -> s.getProcessName().equals(name));
            deallocateNameField.clear();
            updateDisplay();
        } else {
            showAlert("Process not found");
        }
    }

    private void updateDisplay() {
        updateMemoryState();
        drawMemoryLayout();
        updateSegmentTable();
    }

    private void updateMemoryState() {
        StringBuilder sb = new StringBuilder();
        if (memory != null) {
            sb.append("Total Memory: ").append(memory.getTotalSize()).append(" bytes\n\n");
            sb.append("=== HOLES ===\n");
            for (Hole h : memory.getHoles()) {
                sb.append("Start: ").append(h.getStartAddress()).append(", Size: ").append(h.getSize()).append(" bytes\n");
            }
            sb.append("\n=== PROCESSES ===\n");
            for (Process p : memory.getProcesses()) {
                sb.append("Process: ").append(p.getName()).append(" (Size: ").append(p.getSize()).append(" bytes)\n");
                for (int i = 0; i < p.getNumberOfSegments(); i++) {
                    sb.append("  - ").append(p.getSegmentNames()[i]).append(": ").append(p.getSegmentSizes()[i]).append(" bytes\n");
                }
            }
        }
        memoryStateArea.setText(sb.toString());
    }

    private void drawMemoryLayout() {
        if (memory == null) return;

        GraphicsContext gc = memoryCanvas.getGraphicsContext2D();
        double canvasWidth = memoryCanvas.getWidth();
        double canvasHeight = memoryCanvas.getHeight();
        

        double leftMargin = 45; 
        double rightMargin = 5;
        double topMargin = 15;
        double bottomMargin = 15;
        
        double rectX = leftMargin;
        double rectWidth = canvasWidth - leftMargin - rightMargin;
        double rectYStart = topMargin;
        double rectHeight = canvasHeight - topMargin - bottomMargin;


        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, canvasWidth, canvasHeight);

        int totalMem = memory.getTotalSize();
        if (totalMem <= 0) return;

        double pixelsPerByte = rectHeight / totalMem;


        gc.setFill(Color.web("#D0D0D0"));
        gc.fillRect(rectX, rectYStart, rectWidth, rectHeight);


        java.util.Set<Integer> addressTicks = new java.util.TreeSet<>();
        addressTicks.add(0);
        addressTicks.add(totalMem);


        for (SegmentAllocation seg : memory.getSegmentAllocations()) {
            double y = rectYStart + seg.getStartAddress() * pixelsPerByte;
            double height = Math.max(seg.getSize() * pixelsPerByte, 2);
            
            Color color = getColorForProcess(seg.getProcessName());
            gc.setFill(color);
            gc.fillRect(rectX, y, rectWidth, height);
            

            gc.setStroke(Color.BLACK);
            gc.setLineWidth(1);
            gc.strokeRect(rectX, y, rectWidth, height);


            if (height > 16) {
                gc.setFill(Color.BLACK);
                gc.setFont(javafx.scene.text.Font.font("System", 10));
                String label = seg.getProcessName() + ":" + seg.getSegmentName();
                gc.fillText(label, rectX + 4, y + height / 2 + 3, rectWidth - 8);
            }
            addressTicks.add(seg.getStartAddress());
            addressTicks.add(seg.getStartAddress() + seg.getSize());
        }


        for (Hole h : memory.getHoles()) {
            if (h.getSize() > 0) {
                double y = rectYStart + h.getStartAddress() * pixelsPerByte;
                double height = h.getSize() * pixelsPerByte;
                
                gc.setFill(Color.WHITE);
                gc.fillRect(rectX, y, rectWidth, height);
                
                gc.setStroke(Color.GRAY);
                gc.setLineWidth(1);
                gc.setLineDashes(3, 3);
                gc.strokeRect(rectX, y, rectWidth, height);
                gc.setLineDashes((double[]) null);

                gc.setFill(Color.DARKGRAY);
                gc.setFont(javafx.scene.text.Font.font("System", 10));
                

                double textY = height < 12 ? y + 10 : y + height / 2 + 3;
                gc.fillText("Free", rectX + 4, textY);
                addressTicks.add(h.getStartAddress());
                addressTicks.add(h.getStartAddress() + h.getSize());
            }
        }


        gc.setStroke(Color.BLACK);
        gc.setLineWidth(1.5);
        gc.strokeRect(rectX, rectYStart, rectWidth, rectHeight);


        gc.setFill(Color.BLACK);
        gc.setFont(javafx.scene.text.Font.font("Monospaced", 10));
        
        int lastY = -20;
        for (int addr : addressTicks) {
            double y = rectYStart + addr * pixelsPerByte;
            if (y - lastY >= 12 || addr == totalMem) {
                gc.fillText(String.valueOf(addr), 2, y + 4);
                

                gc.setStroke(Color.BLACK);
                gc.setLineWidth(1);
                gc.strokeLine(rectX - 4, y, rectX, y);
                
                lastY = (int)y;
            }
        }
    }

    private Color getColorForProcess(String processName) {
        Color[] colors = {
                Color.web("#ADD8E6"),
                Color.web("#90EE90"),
                Color.web("#FFB6C1"),
                Color.web("#FFE4B5"),
                Color.web("#E6E6FA"),
                Color.web("#F0E68C")
        };
        int index = Math.abs(processName.hashCode() % colors.length);
        return colors[index];
    }

    private void updateSegmentTable() {
        if (memory == null) return;
        segmentTableData.clear();
        for (SegmentAllocation seg : memory.getSegmentAllocations()) {
            segmentTableData.add(new SegmentTableRow(
                    seg.getProcessName(),
                    seg.getSegmentName(),
                    seg.getStartAddress(),
                    seg.getSize()
            ));
        }
    }

    private void generateProcessColors() {
        Color[] colors = {
                Color.web("#FFB6C1"), Color.web("#87CEEB"), Color.web("#90EE90"),
                Color.web("#FFD700"), Color.web("#FFA500"), Color.web("#DDA0DD")
        };
        for (int i = 0; i < 6; i++) {
            processColors.put("Color" + i, colors[i]);
        }
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setContentText(message);
        alert.showAndWait();
    }


    private static class FirstFitAllocation {
        static String allocate(Memory memory) {
            StringBuilder errors = new StringBuilder();
            List<Process> failedProcesses = new ArrayList<>();

            for (Process process : memory.getProcesses()) {

                final String pName = process.getName();
                boolean alreadyAllocated = memory.getSegmentAllocations().stream()
                        .anyMatch(sa -> sa.getProcessName().equals(pName));
                if (alreadyAllocated) continue;

                List<SegmentAllocation> processAllocs = new ArrayList<>();
                boolean processOk = true;

                for (int i = 0; i < process.getNumberOfSegments(); i++) {
                    int segmentSize = process.getSegmentSizes()[i];
                    String segmentName = process.getSegmentNames()[i];
                    boolean allocated = false;

                    for (int j = 0; j < memory.getHoles().size(); j++) {
                        Hole hole = memory.getHoles().get(j);
                        if (hole.getSize() >= segmentSize) {
                            process.setSegmentStartAddress(i, hole.getStartAddress());
                            SegmentAllocation alloc = new SegmentAllocation(
                                    process.getName(), segmentName,
                                    hole.getStartAddress(), segmentSize);
                            memory.getSegmentAllocations().add(alloc);
                            processAllocs.add(alloc);
                            int remainingSize = hole.getSize() - segmentSize;
                            if (remainingSize == 0) {
                                memory.getHoles().remove(j);
                            } else {
                                memory.getHoles().set(j,
                                        new Hole(hole.getStartAddress() + segmentSize, remainingSize));
                            }
                            allocated = true;
                            break;
                        }
                    }

                    if (!allocated) {
                        processOk = false;
                        errors.append("Process '").append(process.getName())
                              .append("' failed: segment '").append(segmentName)
                              .append("' has no fitting hole — process removed.\n");
                        break;
                    }
                }

                if (!processOk) {

                    for (SegmentAllocation alloc : processAllocs) {
                        memory.getHoles().add(new Hole(alloc.getStartAddress(), alloc.getSize()));
                        memory.getSegmentAllocations().remove(alloc);
                    }
                    failedProcesses.add(process);
                }
            }

            for (Process p : failedProcesses) {
                memory.getProcesses().remove(p);
            }
            memory.coalesceHoles();
            return errors.toString();
        }
    }

    private static class BestFitAllocation {
        static String allocate(Memory memory) {
            StringBuilder errors = new StringBuilder();
            List<Process> failedProcesses = new ArrayList<>();

            for (Process process : memory.getProcesses()) {

                final String pName = process.getName();
                boolean alreadyAllocated = memory.getSegmentAllocations().stream()
                        .anyMatch(sa -> sa.getProcessName().equals(pName));
                if (alreadyAllocated) continue;

                List<SegmentAllocation> processAllocs = new ArrayList<>();
                boolean processOk = true;

                for (int i = 0; i < process.getNumberOfSegments(); i++) {
                    int segmentSize = process.getSegmentSizes()[i];
                    String segmentName = process.getSegmentNames()[i];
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
                        process.setSegmentStartAddress(i, bestHole.getStartAddress());
                        SegmentAllocation alloc = new SegmentAllocation(
                                process.getName(), segmentName,
                                bestHole.getStartAddress(), segmentSize);
                        memory.getSegmentAllocations().add(alloc);
                        processAllocs.add(alloc);
                        int remainingSize = bestHole.getSize() - segmentSize;
                        if (remainingSize == 0) {
                            memory.getHoles().remove(bestIndex);
                        } else {
                            memory.getHoles().set(bestIndex,
                                    new Hole(bestHole.getStartAddress() + segmentSize, remainingSize));
                        }
                        allocated = true;
                    }

                    if (!allocated) {
                        processOk = false;
                        errors.append("Process '").append(process.getName())
                              .append("' failed: segment '").append(segmentName)
                              .append("' has no fitting hole — process removed.\n");
                        break;
                    }
                }

                if (!processOk) {
                    for (SegmentAllocation alloc : processAllocs) {
                        memory.getHoles().add(new Hole(alloc.getStartAddress(), alloc.getSize()));
                        memory.getSegmentAllocations().remove(alloc);
                    }
                    failedProcesses.add(process);
                }
            }

            for (Process p : failedProcesses) {
                memory.getProcesses().remove(p);
            }
            memory.coalesceHoles();
            return errors.toString();
        }
    }

    
    public static class SegmentTableRow {
        private String processName;
        private String segmentName;
        private int startAddress;
        private int size;

        public SegmentTableRow(String processName, String segmentName, int startAddress, int size) {
            this.processName = processName;
            this.segmentName = segmentName;
            this.startAddress = startAddress;
            this.size = size;
        }

        public String getProcessName() { return processName; }
        public String getSegmentName() { return segmentName; }
        public int getStartAddress() { return startAddress; }
        public int getSize() { return size; }
    }
}
