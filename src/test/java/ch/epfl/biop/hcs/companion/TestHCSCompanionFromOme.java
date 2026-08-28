package ch.epfl.biop.hcs.companion;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TestHCSCompanionFromOme {

    /**
     * Test to check if the parsing of the Operetta XML is correct
     * @param args Not used
     * @throws Exception If something goes wrong in the OME XML parsing
     */
    public static void main(String... args) throws Exception {
        Map<String, Map<String, Map<String, Map<String, List<File>>>>> screenHierarchy = new HashMap<>();
        Map<String, Map<String, Map<String, List<File>>>> plateHierarchy = new HashMap<>();
        Map<String, Map<String, List<File>>> plateAcquisitionHierarchy = new HashMap<>();
        Map<String, List<File>> wellHierarchy = new HashMap<>();


        Map<String, String> screenOutputFolder = new HashMap<>();
        List<File> C2Files = new ArrayList<>();
        C2Files.add(new File("D:\\Remy\\Github-projects\\omero-tools\\src\\main\\resources\\images\\well-C2.ome.tiff"));
        C2Files.add(new File("D:\\Remy\\Github-projects\\omero-tools\\src\\main\\resources\\images\\well-C2-2.ome.tiff"));
        wellHierarchy.put("A-2", Collections.singletonList(new File("D:\\Remy\\Github-projects\\omero-tools\\src\\main\\resources\\images\\well-A2.ome.tiff")));
        wellHierarchy.put("B-1", Collections.singletonList(new File("D:\\Remy\\Github-projects\\omero-tools\\src\\main\\resources\\images\\well-B1.ome.tiff")));
        wellHierarchy.put("B-3", Collections.singletonList(new File("D:\\Remy\\Github-projects\\omero-tools\\src\\main\\resources\\images\\well-B3.ome.tiff")));
        wellHierarchy.put("C-2", C2Files);

        plateAcquisitionHierarchy.put("T1", wellHierarchy);

        plateHierarchy.put("MyPlate1", plateAcquisitionHierarchy);

        screenHierarchy.put("MyScreen1HCS", plateHierarchy);
        screenOutputFolder.put("MyScreen1HCS", "D:\\Remy\\Github-projects\\omero-tools\\src\\main\\resources\\images");

        CreateOmeroPlates.createCompanionFileFromImages(screenHierarchy, screenOutputFolder, WellPlateLayout.WELL_PLATE_96);
    }


}
