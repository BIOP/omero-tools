package ch.epfl.biop.hcs.companion;
import ch.epfl.biop.IJLogger;
import ij.IJ;
import ome.xml.model.enums.NamingConvention;
import org.scijava.command.Command;
import org.scijava.plugin.Plugin;

import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import javax.swing.JFileChooser;

/**
 * PA / Well manager UI for Fiji.
 *
 * Author: Claude.ai and Rémy Dornier
 *
 * Data model (internal IDs never change, only display names do):
 *   directoryMap : tabId -> paId -> directory path     ("From folder" mode)
 *   noteMap      : tabId -> paId -> free text          ("From folder" mode)
 *   modeMap      : tabId -> paId -> "FOLDER" | "MANUAL"
 *   fileMap      : tabId -> paId -> well -> List<File>  ("Manual selection" mode)
 *
 *   tabNames     : tabId -> display name (defaults to tabId)
 *   TabUI.paNames: paId  -> display name (defaults to paId)
 */
@Plugin(type = Command.class, menuPath = "Plugins>OMERO>Plate Generator")
public class PlateGeneratorCommand implements Command {

    // ----------------------------------------------------------------- data
    private final Map<String, Map<String, String>> directoryMap = new LinkedHashMap<>();
    private final Map<String, Map<String, String>> regexMap = new LinkedHashMap<>();
    private final Map<String, Map<String, String>> modeMap = new LinkedHashMap<>();
    private final Map<String, Map<String, Map<String, List<File>>>> fileMap = new LinkedHashMap<>();

    // ===== Internal stable IDs -> display names (used for CardLayout / lookups) =====
    private final Map<String, String> tabNames = new LinkedHashMap<>(); // tabId -> display name
    private static final String[] ROWS = {"A", "B", "C", "D", "E", "F", "G", "H"};
    private String experimentName = "";
    private String experimentPath = "";

    private enum Mode {
        FOLDER("Folder"),
        MANUAL("Manual");

        protected final String name;

        Mode(String name){
            this.name = name;

        }
    }

    // ------------------------------------------------------------- UI state
    private Frame frame;
    private Panel tabBarPanel;
    private Panel tabCardPanel;
    private CardLayout tabCardLayout;
    private int tabCounter = 0;
    private final Map<String, TabUI> tabUIMap = new LinkedHashMap<>();
    private final Map<String, Button> tabButtonMap = new LinkedHashMap<>();
    private String currentTabId = null;
    private final String DEFAULT_PATH_KEY = "scriptDefaultDir";
    private File currentDir = IJ.getProperty(DEFAULT_PATH_KEY) == null ? new File("") : ((File)IJ.getProperty(DEFAULT_PATH_KEY));


    // =================================================================
    //  Fiji entry point
    // =================================================================
    @Override
    public void run() {
        EventQueue.invokeLater(this::buildUI);
    }

    /** Allows standalone testing without Fiji. */
    public static void main(String[] args) {
        new PlateGeneratorCommand().run();
    }

    private void buildUI() {
        frame = new Frame("Plate Manager");
        frame.setLayout(new BorderLayout());

        Panel topPanel = new Panel(new BorderLayout());

        Panel experimentPanel = new Panel(new FlowLayout(FlowLayout.LEFT));
        experimentPanel.add(new Label("Screen name:"));
        TextField experimentField = new TextField(30);
        experimentField.addTextListener(e -> experimentName = experimentField.getText());
        experimentPanel.add(experimentField);
        experimentPanel.add(new Label("Saving path:"));
        TextField pathField = new TextField(30);
        experimentPanel.add(pathField);
        Button browseButton = new Button("Browse");
        experimentPanel.add(browseButton);

        browseButton.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            fc.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
            fc.setCurrentDirectory(currentDir);
            int result = fc.showOpenDialog(frame);
            if (result == JFileChooser.APPROVE_OPTION) {
                String dir = fc.getSelectedFile().getAbsolutePath();
                currentDir = fc.getSelectedFile();
                IJ.setProperty(DEFAULT_PATH_KEY, currentDir);
                experimentPath = dir;
                pathField.setText(dir);
            }
        });

        topPanel.add(experimentPanel, BorderLayout.NORTH);


        // ---------- NORTH : tab bar ----------
        tabBarPanel = new Panel(new FlowLayout(FlowLayout.LEFT));
        Button addTabButton = new Button("+ New plate");
        addTabButton.addActionListener(e -> createTab());
        tabBarPanel.add(addTabButton);
        topPanel.add(tabBarPanel, BorderLayout.SOUTH);
        frame.add(topPanel, BorderLayout.NORTH);

        // ---------- CENTER : tab content ----------
        tabCardLayout = new CardLayout();
        tabCardPanel = new Panel(tabCardLayout);
        frame.add(tabCardPanel, BorderLayout.CENTER);

        // ---------- SOUTH : OK / Cancel ----------
        Panel bottomPanel = new Panel(new FlowLayout(FlowLayout.RIGHT));
        Button okButton = new Button("OK");
        Button cancelButton = new Button("Cancel");
        okButton.addActionListener(e -> onOK());
        cancelButton.addActionListener(e -> onCancel());
        bottomPanel.add(okButton);
        bottomPanel.add(cancelButton);
        frame.add(bottomPanel, BorderLayout.SOUTH);

        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                frame.dispose();
            }
        });

        createTab(); // first tab, created automatically

        frame.setSize(900, 650);
        frame.setVisible(true);
    }

    // =================================================================
    //  OK / Cancel actions  (customize as needed)
    // =================================================================
    private void onOK() {
        // Example: print a summary of collected data to the console/log
        IJLogger.info("=== OK pressed ===");
        IJLogger.info("Directories: " + directoryMap);
        IJLogger.info("Regex: " + regexMap);
        IJLogger.info("Modes: " + modeMap);
        IJLogger.info("Files: " + fileMap);
        IJLogger.info("Screen name: " + experimentName);
        IJLogger.info("Saving path: " + experimentPath);
        frame.dispose();

        // generate the file <--> well mapping
        Map<String, Map<String, Map<String, List<File>>>> finalFileMap = getPlateMapping(directoryMap, regexMap, modeMap, fileMap);
        Map<String, Map<String, Map<String, Map<String, List<File>>>>> screenMap = new HashMap<>();
        Map<String, String> screenOutputFolder = new LinkedHashMap<>();

        screenOutputFolder.put(experimentName, experimentPath);
        screenMap.put(experimentName, finalFileMap);

        // generate companion.ome file
        try {
            PlateGenerator.createCompanionFileFromImages(screenMap, screenOutputFolder, WellPlateLayout.WELL_PLATE_96);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void onCancel() {
        // Simply close the window without further action.
        frame.dispose();
    }

    /**
     * Build the plate mapping and perform image <--> well assignment
     *
     * @param directoryMap
     * @param regexMap
     * @param modeMap
     * @param fileMap
     * @return
     */
    private Map<String, Map<String, Map<String, List<File>>>> getPlateMapping(Map<String, Map<String, String>> directoryMap,
                                 Map<String, Map<String, String>> regexMap,
                                 Map<String, Map<String, String>> modeMap,
                                 Map<String, Map<String, Map<String, List<File>>>> fileMap){


        Map<String, Map<String, Map<String, List<File>>>> finalFileMap = new LinkedHashMap<>();

        // loop over plates
        for(String plateName : modeMap.keySet()){
            Map<String, String> plateAcquisitionModeMap = modeMap.get(plateName);
            Map<String, Map<String, List<File>>> plateAcquisitionFileMap = new LinkedHashMap<>();

            // loop over plate acquisitions linked to the current plate
            for(String plateAcquisitionName : plateAcquisitionModeMap.keySet()){
                String mode = plateAcquisitionModeMap.get(plateAcquisitionName);
                Map<String, List<File>> wellFileMap;

                // if FOLDER selected, parse the name of all images and assign them to the right well
                if(mode.equals(Mode.FOLDER.name)){
                    wellFileMap = parseFilesPerWell(directoryMap.get(plateName).get(plateAcquisitionName),
                                                    regexMap.get(plateName).get(plateAcquisitionName));
                }else{
                    // if MANUAL selected, just copy the map already populated by the user
                    wellFileMap = fileMap.get(plateName).get(plateAcquisitionName);
                }
                plateAcquisitionFileMap.put(plateAcquisitionName, wellFileMap);
            }
            finalFileMap.put(plateName, plateAcquisitionFileMap);
        }
        return finalFileMap;
    }


    /**
     * Assign the images by well
     *
     * @param directory
     * @param regex
     * @return
     */
    private Map<String, List<File>> parseFilesPerWell(String directory, String regex){
        Map<String, List<File>> wellFileMap = new LinkedHashMap<>();

        // check that directory exists and contains images
        File directoryFile = new File(directory);
        if(!directoryFile.exists()){
            IJLogger.error("The directory "+directory+" doesn't exist. Please select an existing folder containing images");
            return wellFileMap;
        }

        File[] fileList = directoryFile.listFiles();
        if(fileList == null || fileList.length == 0){
            IJLogger.error("The directory "+directory+" doesn't contain any images. Please select an existing folder containing images");
            return wellFileMap;
        }

        // filter out all hidden and weird files
        List<File> filteredFiles = Arrays.stream(fileList)
                .filter(e -> e.isFile() && !e.isHidden() && !e.getName().startsWith(".") && !e.getName().endsWith(".db"))
                .collect(Collectors.toList());

        // parse the image names
        Pattern pattern = Pattern.compile(regex);
        for (File filteredFile : filteredFiles) {
            Matcher matcher = pattern.matcher(filteredFile.getName());
            if(matcher.find()) {
                // getting the well row & column
                String wellRow = matcher.group("row").toUpperCase();
                String wellColumn = matcher.group("column");
                String wellId = wellRow + wellColumn;

                // add the image to the corresponding well
                List<File> matchedFileList = new ArrayList<>();
                if(wellFileMap.containsKey(wellId)){
                    matchedFileList = wellFileMap.get(wellId);
                }
                matchedFileList.add(filteredFile);
                wellFileMap.put(wellId, matchedFileList);
            }else {
                IJLogger.error("The file '"+filteredFile.getName()+ "' is not correctly formatted in regard to the regex "+regex);
            }
        }
        return wellFileMap;
    }

    // =================================================================
    //  Tab creation
    // =================================================================
    private void createTab() {
        tabCounter++;
        String tabId = "Plate " + tabCounter;

        TabUI tui = new TabUI();
        tui.tabId = tabId;
        tui.content = new Panel(new BorderLayout());

        // ---------- LEFT : scrollable PA list ----------
        tui.paButtonsPanel = new Panel(new GridLayout(0, 1, 3, 3));
        Panel wrapper = new Panel(new BorderLayout());
        wrapper.add(tui.paButtonsPanel, BorderLayout.NORTH);

        ScrollPane scrollPane = new ScrollPane(ScrollPane.SCROLLBARS_AS_NEEDED);
        scrollPane.setPreferredSize(new Dimension(150, 450));
        scrollPane.add(wrapper);
        tui.content.add(scrollPane, BorderLayout.WEST);

        Button newPAButton = new Button("New run");
        newPAButton.addActionListener(e -> addPA(tui));
        tui.paButtonsPanel.add(newPAButton);

        // ---------- RIGHT : radio + folder/manual panels ----------
        Panel rightPanel = new Panel(new BorderLayout());

        tui.infoLabel = new Label(" ");
        Panel radioPanel = new Panel(new FlowLayout(FlowLayout.LEFT));
        tui.radioGroup = new CheckboxGroup();
        tui.folderRadio = new Checkbox("From folder", tui.radioGroup, true);
        tui.manualRadio = new Checkbox("Manual selection", tui.radioGroup, false);
        tui.folderRadio.addItemListener(e -> {
            if (tui.folderRadio.getState()) {
                storeMode(tui, tui.selectedPA, Mode.FOLDER.name);
                tui.switchLayout.show(tui.switchPanel, Mode.FOLDER.name);
            }
        });
        tui.manualRadio.addItemListener(e -> {
            if (tui.manualRadio.getState()) {
                storeMode(tui, tui.selectedPA, Mode.MANUAL.name);
                tui.switchLayout.show(tui.switchPanel, Mode.MANUAL.name);
            }
        });
        radioPanel.add(tui.folderRadio);
        radioPanel.add(tui.manualRadio);

        Panel northRight = new Panel(new BorderLayout());
        northRight.add(tui.infoLabel, BorderLayout.NORTH);
        northRight.add(radioPanel, BorderLayout.SOUTH);
        rightPanel.add(northRight, BorderLayout.NORTH);

        tui.switchLayout = new CardLayout();
        tui.switchPanel = new Panel(tui.switchLayout);

        tui.switchPanel.add(buildFolderPanel(tui), Mode.FOLDER.name);
        tui.switchPanel.add(buildManualPanel(tui), Mode.MANUAL.name);
        rightPanel.add(tui.switchPanel, BorderLayout.CENTER);

        tui.content.add(rightPanel, BorderLayout.CENTER);

        tabUIMap.put(tabId, tui);
        tabCardPanel.add(tui.content, tabId);

        // ---------- tab bar button ----------
        Button tabButton = new Button(tabId);
        tabButton.addActionListener(e -> selectTab(tabId));
        addTabContextMenu(tabButton, tabId);
        tabButtonMap.put(tabId, tabButton);
        tabBarPanel.add(tabButton, tabBarPanel.getComponentCount() - 1); // keep "+" last
        tabBarPanel.validate();

        addPA(tui); // create the default PA1 for this tab

        selectTab(tabId);

        frame.validate();
    }

    /** Highlights the selected tab button and shows its panel. */
    private void selectTab(String tabId) {
        currentTabId = tabId;
        tabCardLayout.show(tabCardPanel, tabId);
        for (String id : tabButtonMap.keySet()) {
            updateTabButtonLabel(id);
        }
    }

    private void updateTabButtonLabel(String tabId) {
        Button btn = tabButtonMap.get(tabId);
        String display = tabNames.getOrDefault(tabId, tabId);
        if (tabId.equals(currentTabId)) {
            btn.setLabel("\u25B6 " + display);
            btn.setBackground(Color.LIGHT_GRAY);
        } else {
            btn.setLabel(display);
            btn.setBackground(null);
        }
    }

    // ---------------------------------------------------------------
    //  "From folder" sub-panel
    // ---------------------------------------------------------------
    private Panel buildFolderPanel(TabUI tui) {
        Panel folderPanel = new Panel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        folderPanel.add(new Label("Directory:"), gbc);

        tui.dirField = new TextField(25);
        gbc.gridx = 1;
        folderPanel.add(tui.dirField, gbc);

        Button browseButton = new Button("Browse");
        gbc.gridx = 2;
        folderPanel.add(browseButton, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        Label regexLabel = new Label("Regex for well parsing:");
        folderPanel.add(regexLabel, gbc);
        addRegexDescriptionContextMenu(regexLabel);

        tui.noteField = new TextField(25);
        gbc.gridx = 1; gbc.gridwidth = 2;
        folderPanel.add(tui.noteField, gbc);
        gbc.gridwidth = 1;

        browseButton.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            fc.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
            fc.setCurrentDirectory(currentDir);
            String cur = tui.dirField.getText();
            if (cur != null && !cur.isEmpty()) fc.setCurrentDirectory(new File(cur));
            int result = fc.showOpenDialog(frame);
            if (result == JFileChooser.APPROVE_OPTION) {
                String dir = fc.getSelectedFile().getAbsolutePath();
                currentDir = fc.getSelectedFile();
                IJ.setProperty(DEFAULT_PATH_KEY, currentDir);
                tui.dirField.setText(dir);
                storeDirectory(tui, tui.selectedPA, dir);
            }
        });

        tui.dirField.addTextListener(e -> storeDirectory(tui, tui.selectedPA, tui.dirField.getText()));
        tui.noteField.addTextListener(e -> storeNote(tui, tui.selectedPA, tui.noteField.getText()));

        return folderPanel;
    }

    // ---------------------------------------------------------------
    //  "Manual selection" sub-panel (96-well plate)
    // ---------------------------------------------------------------
    private Panel buildManualPanel(TabUI tui) {
        Panel manualPanel = new Panel(new GridLayout(8, 12, 3, 3));

        for (String r : ROWS) {
            for (int c = 1; c <= 12; c++) {
                String well = r + c;
                Button wb = new Button(well);
                wb.addActionListener(e -> onWellClicked(tui, well));
                tui.wellButtons.put(well, wb);
                manualPanel.add(wb);
            }
        }
        return manualPanel;
    }

    // =================================================================
    //  PA management
    // =================================================================
    private void addPA(TabUI tui) {
        tui.paCounter++;
        String paId = "Run" + tui.paCounter;
        tui.paIds.add(paId);

        Button b = new Button(paId);
        b.addActionListener(e -> selectPA(tui, paId));
        addPAContextMenu(b, tui, paId);
        tui.paButtonMap.put(paId, b);

        int insertIndex = tui.paIds.size() - 1; // right before "new PA"
        tui.paButtonsPanel.add(b, insertIndex);
        tui.paButtonsPanel.validate();
        tui.content.validate();

        selectPA(tui, paId);
    }

    private void selectPA(TabUI tui, String paId) {
        tui.selectedPA = paId;
        for (String id : tui.paButtonMap.keySet()) {
            updatePAButtonLabel(tui, id);
        }

        String display = tui.paNames.getOrDefault(paId, paId);
        tui.infoLabel.setText("Selected PA: " + display);

        String mode = getMode(tui, paId);
        if (mode == null) mode = Mode.FOLDER.name;
        if (mode.equals(Mode.FOLDER.name)) {
            tui.folderRadio.setState(true);
            tui.manualRadio.setState(false);
            tui.switchLayout.show(tui.switchPanel, Mode.FOLDER.name);
        } else {
            tui.folderRadio.setState(false);
            tui.manualRadio.setState(true);
            tui.switchLayout.show(tui.switchPanel, Mode.MANUAL.name);
        }

        String dir = getDirectory(tui, paId);
        tui.dirField.setText(dir == null ? "" : dir);
        String note = getNote(tui, paId);
        tui.noteField.setText(note == null ? "" : note);

        refreshWellLabels(tui);
    }

    private void updatePAButtonLabel(TabUI tui, String paId) {
        Button btn = tui.paButtonMap.get(paId);
        String display = tui.paNames.getOrDefault(paId, paId);
        if (paId.equals(tui.selectedPA)) {
            btn.setLabel("\u25B6 " + display);
            btn.setBackground(Color.LIGHT_GRAY);
        } else {
            btn.setLabel(display);
            btn.setBackground(null);
        }
    }

    // =================================================================
    //  Well handling
    // =================================================================
    private void onWellClicked(TabUI tui, String well) {
        if (tui.selectedPA == null) return;

        JFileChooser fc = new JFileChooser();
        fc.setMultiSelectionEnabled(true);
        fc.setCurrentDirectory(currentDir);
        int result = fc.showOpenDialog(frame);
        if (result == JFileChooser.APPROVE_OPTION) {
            File[] files = fc.getSelectedFiles();
            fileMap.computeIfAbsent(tui.tabId, k -> new HashMap<>())
                    .computeIfAbsent(tui.selectedPA, k -> new HashMap<>())
                    .put(well, new ArrayList<>(Arrays.asList(files)));
            currentDir = fc.getSelectedFile();
            IJ.setProperty(DEFAULT_PATH_KEY, currentDir);
            refreshWellLabels(tui);
        }
    }

    private void refreshWellLabels(TabUI tui) {
        Map<String, List<File>> wellFiles = fileMap
                .getOrDefault(tui.tabId, Collections.emptyMap())
                .getOrDefault(tui.selectedPA, Collections.emptyMap());

        for (Map.Entry<String, Button> entry : tui.wellButtons.entrySet()) {
            String well = entry.getKey();
            int count = wellFiles.getOrDefault(well, Collections.emptyList()).size();
            entry.getValue().setLabel(count > 0 ? well + " (" + count + ")" : well);
        }
    }

    // ================= Rename dialogs & context menus =================

    private void addTabContextMenu(Button tabButton, String tabId) {
        PopupMenu popup = new PopupMenu();
        MenuItem renameItem = new MenuItem("Rename");
        renameItem.addActionListener(e -> {
            String current = tabNames.getOrDefault(tabId, tabId);
            showRenameDialog("Rename Tab", current, newName -> renameTab(tabId, newName));
        });
        popup.add(renameItem);
        tabButton.add(popup);

        tabButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) { maybeShowPopup(e, popup); }
            @Override
            public void mouseReleased(MouseEvent e) { maybeShowPopup(e, popup); }
        });
    }

    private void addPAContextMenu(Button paButton, TabUI tui, String paId) {
        PopupMenu popup = new PopupMenu();
        MenuItem renameItem = new MenuItem("Rename");
        renameItem.addActionListener(e -> {
            String current = tui.paNames.getOrDefault(paId, paId);
            showRenameDialog("Rename PA", current, newName -> renamePA(tui, paId, newName));
        });
        popup.add(renameItem);
        paButton.add(popup);

        paButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) { maybeShowPopup(e, popup); }
            @Override
            public void mouseReleased(MouseEvent e) { maybeShowPopup(e, popup); }
        });
    }

    private void addRegexDescriptionContextMenu(Label regexLabel) {
        PopupMenu popup = new PopupMenu();
        MenuItem renameItem = new MenuItem("Add two groups in the regex: 'row' for the well row and 'column' for the well column. \n" +
                "The 'row' group must be a letter, not case sensitive ; the 'column' group must be a number.");
        popup.add(renameItem);
        regexLabel.add(popup);

        regexLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) { maybeShowPopup(e, popup); }
            @Override
            public void mouseReleased(MouseEvent e) { maybeShowPopup(e, popup); }
        });
    }

    private void maybeShowPopup(MouseEvent e, PopupMenu popup) {
        if (e.isPopupTrigger()) {
            popup.show(e.getComponent(), e.getX(), e.getY());
        }
    }

    private void showRenameDialog(String title, String initialValue, Consumer<String> onAccept) {
        Dialog dialog = new Dialog(frame, title, true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(300, 120);

        Panel fieldPanel = new Panel(new FlowLayout());
        fieldPanel.add(new Label("New name:"));
        TextField textField = new TextField(initialValue, 20);
        fieldPanel.add(textField);
        dialog.add(fieldPanel, BorderLayout.CENTER);

        Panel buttonPanel = new Panel(new FlowLayout(FlowLayout.RIGHT));
        Button okButton = new Button("OK");
        Button cancelButton = new Button("Cancel");
        okButton.addActionListener(e -> {
            String newName = textField.getText().trim();
            if (!newName.isEmpty()) {
                onAccept.accept(newName);
            }
            dialog.dispose();
        });
        cancelButton.addActionListener(e -> dialog.dispose());
        buttonPanel.add(okButton);
        buttonPanel.add(cancelButton);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) { dialog.dispose(); }
        });

        dialog.setLocationRelativeTo(frame);
        dialog.setVisible(true);
    }

    private void showMessageDialog(String title, String message) {
        Dialog dialog = new Dialog(frame, title, true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(320, 120);
        dialog.add(new Label(message, Label.CENTER), BorderLayout.CENTER);
        Panel buttonPanel = new Panel(new FlowLayout(FlowLayout.RIGHT));
        Button okButton = new Button("OK");
        okButton.addActionListener(e -> dialog.dispose());
        buttonPanel.add(okButton);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) { dialog.dispose(); }
        });
        dialog.setLocationRelativeTo(frame);
        dialog.setVisible(true);
    }

    // ================= Rename migration logic =================

    private void renameTab(String tabId, String newName) {
        String oldName = tabNames.getOrDefault(tabId, tabId);
        if (oldName.equals(newName)) return;

        for (Map.Entry<String, String> entry : tabNames.entrySet()) {
            if (!entry.getKey().equals(tabId) && entry.getValue().equals(newName)) {
                showMessageDialog("Rename Tab", "A tab named \"" + newName + "\" already exists.");
                return;
            }
        }

        migrateTopLevelKey(directoryMap, oldName, newName);
        migrateTopLevelKey(regexMap, oldName, newName);
        migrateTopLevelKey(modeMap, oldName, newName);
        migrateTopLevelKey(fileMap, oldName, newName);

        tabNames.put(tabId, newName);
        updateTabButtonLabel(tabId);
    }

    private void renamePA(TabUI tui, String paId, String newName) {
        String oldName = tui.paNames.getOrDefault(paId, paId);
        if (oldName.equals(newName)) return;

        for (Map.Entry<String, String> entry : tui.paNames.entrySet()) {
            if (!entry.getKey().equals(paId) && entry.getValue().equals(newName)) {
                showMessageDialog("Rename PA", "A PA named \"" + newName + "\" already exists in this tab.");
                return;
            }
        }

        String tabKey = tabNames.getOrDefault(tui.tabId, tui.tabId);

        migrateNestedKey(directoryMap, tabKey, oldName, newName);
        migrateNestedKey(regexMap, tabKey, oldName, newName);
        migrateNestedKey(modeMap, tabKey, oldName, newName);
        migrateNestedKey(fileMap, tabKey, oldName, newName);

        tui.paNames.put(paId, newName);
        updatePAButtonLabel(tui, paId);
    }

    private <V> void migrateTopLevelKey(Map<String, V> map, String oldKey, String newKey) {
        if (map.containsKey(oldKey)) {
            V value = map.remove(oldKey);
            map.put(newKey, value);
        }
    }

    private <V> void migrateNestedKey(Map<String, Map<String, V>> map, String topKey, String oldKey, String newKey) {
        Map<String, V> sub = map.get(topKey);
        if (sub != null && sub.containsKey(oldKey)) {
            V value = sub.remove(oldKey);
            sub.put(newKey, value);
        }
    }

    // =================================================================
    //  Storage helpers
    // =================================================================
    // ================= Storage helpers (translate ID -> current display name) =================

    private void storeDirectory(TabUI tui, String paId, String dir) {
        if (paId == null) return;
        String tabKey = tabNames.getOrDefault(tui.tabId, tui.tabId);
        String paKey = tui.paNames.getOrDefault(paId, paId);
        directoryMap.computeIfAbsent(tabKey, k -> new LinkedHashMap<>()).put(paKey, dir);
    }

    private String getDirectory(TabUI tui, String paId) {
        if (paId == null) return null;
        String tabKey = tabNames.getOrDefault(tui.tabId, tui.tabId);
        String paKey = tui.paNames.getOrDefault(paId, paId);
        return directoryMap.getOrDefault(tabKey, Collections.emptyMap()).get(paKey);
    }

    private void storeNote(TabUI tui, String paId, String note) {
        if (paId == null) return;
        String tabKey = tabNames.getOrDefault(tui.tabId, tui.tabId);
        String paKey = tui.paNames.getOrDefault(paId, paId);
        regexMap.computeIfAbsent(tabKey, k -> new LinkedHashMap<>()).put(paKey, note);
    }

    private String getNote(TabUI tui, String paId) {
        if (paId == null) return null;
        String tabKey = tabNames.getOrDefault(tui.tabId, tui.tabId);
        String paKey = tui.paNames.getOrDefault(paId, paId);
        return regexMap.getOrDefault(tabKey, Collections.emptyMap()).get(paKey);
    }

    private void storeMode(TabUI tui, String paId, String mode) {
        if (paId == null) return;
        String tabKey = tabNames.getOrDefault(tui.tabId, tui.tabId);
        String paKey = tui.paNames.getOrDefault(paId, paId);
        modeMap.computeIfAbsent(tabKey, k -> new LinkedHashMap<>()).put(paKey, mode);
    }

    private String getMode(TabUI tui, String paId) {
        if (paId == null) return null;
        String tabKey = tabNames.getOrDefault(tui.tabId, tui.tabId);
        String paKey = tui.paNames.getOrDefault(paId, paId);
        return modeMap.getOrDefault(tabKey, Collections.emptyMap()).get(paKey);
    }

    // =================================================================
    //  Public accessors (useful if you plug this into a bigger workflow)
    // =================================================================
    public Map<String, Map<String, String>> getDirectoryMap() { return directoryMap; }
    public Map<String, Map<String, String>> getRegexMap() { return regexMap; }
    public Map<String, Map<String, Map<String, List<File>>>> getFileMap() { return fileMap; }
    public String getExperimentName() { return experimentName; }
    public Map<String, String> getTabNames() { return tabNames; }

    // ================= Inner class =================

    private static class TabUI {
        String tabId;
        Panel content;
        Panel paButtonsPanel;
        List<String> paIds = new ArrayList<>();
        Map<String, Button> paButtonMap = new LinkedHashMap<>();
        Map<String, String> paNames = new LinkedHashMap<>();
        String selectedPA;
        int paCounter = 0;
        CheckboxGroup radioGroup;
        Checkbox folderRadio;
        Checkbox manualRadio;
        CardLayout switchLayout;
        Panel switchPanel;
        TextField dirField;
        TextField noteField;
        Map<String, Button> wellButtons = new LinkedHashMap<>();
        Label infoLabel;
    }
}