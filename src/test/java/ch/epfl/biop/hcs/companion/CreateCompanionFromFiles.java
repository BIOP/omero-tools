package ch.epfl.biop.hcs.companion;

import java.io.File;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CreateCompanionFromFiles {

    /**
     * Test to check if the parsing of the Operetta XML is correct
     * @param args Not used
     * @throws Exception If something goes wrong in the OME XML parsing
     */
    public static void main(String... args) throws Exception {
        build();
    }

    public static String build() throws  Exception{
        Map<String, Map<String, Map<String, Map<String, List<File>>>>> screenHierarchy = new HashMap<>();
        Map<String, Map<String, Map<String, List<File>>>> plateHierarchy = new LinkedHashMap<>();
        Map<String, Map<String, List<File>>> plateAcquisitionHierarchyP1 = new LinkedHashMap<>();
        Map<String, Map<String, List<File>>> plateAcquisitionHierarchyP2 = new LinkedHashMap<>();
        Map<String, List<File>> wellHierarchyPA1P1 = new HashMap<>();
        Map<String, List<File>> wellHierarchyPA2P1 = new HashMap<>();
        Map<String, List<File>> wellHierarchyPA1P2 = new HashMap<>();

        Map<String, String> screenOutputFolder = new HashMap<>();

        wellHierarchyPA1P1.put("A-2", Collections.singletonList(new File("D:\\Remy\\Github-projects\\omero-tools\\src\\main\\resources\\images\\a2.tif")));
        wellHierarchyPA2P1.put("A-2", Collections.singletonList(new File("D:\\Remy\\Github-projects\\omero-tools\\src\\main\\resources\\images\\6b.tif")));
        wellHierarchyPA2P1.put("C-2", Collections.singletonList(new File("D:\\Remy\\Github-projects\\omero-tools\\src\\main\\resources\\images\\c2.tif")));
        wellHierarchyPA1P2.put("B-2", Collections.singletonList(new File("D:\\Remy\\Github-projects\\omero-tools\\src\\main\\resources\\images\\b2.tif")));

        plateAcquisitionHierarchyP1.put("T1", wellHierarchyPA1P1);
        plateAcquisitionHierarchyP1.put("T2", wellHierarchyPA2P1);
        plateAcquisitionHierarchyP2.put("T3", wellHierarchyPA1P2);

        plateHierarchy.put("MyPlate1", plateAcquisitionHierarchyP1);
        plateHierarchy.put("MyPlate2", plateAcquisitionHierarchyP2);

        screenHierarchy.put("MyScreen1", plateHierarchy);
        screenOutputFolder.put("MyScreen1", "D:\\Remy\\Github-projects\\omero-tools\\src\\main\\resources\\images");

        PlateGenerator.createCompanionFileFromImages(screenHierarchy, screenOutputFolder, WellPlateLayout.WELL_PLATE_96);

        return "D:\\Remy\\Github-projects\\omero-tools\\src\\main\\resources\\images" + File.separator + "MyScreen1.companion.ome";
    }

}
