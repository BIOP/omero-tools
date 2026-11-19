package ch.epfl.biop.hcs.companion;

import ch.epfl.biop.Utils;
import ome.xml.model.Image;
import ome.xml.model.Pixels;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PlateGenerator {

    /**
     * Build and save a companion.ome from image files, to be imported as a screen on OMERO.
     * <p>
     * Requirements
     * <p>
     * <ul>
     * <li> Each screen has to be saved under separate directories </li>
     * <li> All images linked to the same screen have to be saved flat, under the same directory </li>
     * </ul>
     * <p>
     *
     * @param screenPath  path where to save the companion.ome file
     * @param planeCompanionList  List of planeCompanion ; one PlaneCompanion per image file
     * @param wellPlateLayout   number of plate rows & columns of the current plate
     *
     * @throws Exception
     */
    public static void createCompanionFileFromImages(String screenPath, List<PlaneCompanion> planeCompanionList, WellPlateLayout wellPlateLayout)
            throws Exception {
        Map<String, Map<PlateCompanion, Map<String, Map<WellCompanion, List<ImageCompanion>>>>> screenCompanionMap = new LinkedHashMap<>();
        int imageCounter = 0;

        Map<String, PlaneCompanion> masterPlaneMap = new HashMap<>();
        Map<String, List<PlaneCompanion>> fieldPlaneMap = new HashMap<>();
        Map<String, String> screenSavingPath = new HashMap<>();

        for(PlaneCompanion planeCompanion: planeCompanionList){
            String screenId = planeCompanion.getScreen();
            String plateId = planeCompanion.getPlate();
            String runId = planeCompanion.getRun();
            String wellId = planeCompanion.getWell();
            int field = planeCompanion.getField();

            String fieldId = screenId+plateId+runId+wellId+field;
            if(!masterPlaneMap.containsKey(fieldId)){
                masterPlaneMap.put(fieldId, planeCompanion);
            }

            List<PlaneCompanion> fieldPlaneList = new ArrayList<>();
            if(fieldPlaneMap.containsKey(fieldId)){
                fieldPlaneList = fieldPlaneMap.get(fieldId);
            }
            fieldPlaneList.add(planeCompanion);
            fieldPlaneMap.put(fieldId, fieldPlaneList);

            if(!screenSavingPath.containsKey(screenId)){
                screenSavingPath.put(screenId, screenPath);//planeCompanion.getScreenPath());
            }
        }

        Map<String, ImageWithMetadata> masterImageMap = Utils.readOMEImage(masterPlaneMap);
        Map<String, PlateCompanion> plateUniqueCompanionMap = new HashMap<>();
        Map<String, WellCompanion> wellUniqueCompanionMap = new HashMap<>();

        for(String fieldUniqueId: fieldPlaneMap.keySet()){
            PlaneCompanion planeCompanion = fieldPlaneMap.get(fieldUniqueId).get(0);

            String screenId = planeCompanion.getScreen();
            String plateId = planeCompanion.getPlate();
            String runId = planeCompanion.getRun();
            String wellId = planeCompanion.getWell();

            // get or create screen entry
            Map<PlateCompanion, Map<String, Map<WellCompanion, List<ImageCompanion>>>> plateCompanionMap = new LinkedHashMap<>();
            if(screenCompanionMap.containsKey(screenId)){
                plateCompanionMap = screenCompanionMap.get(screenId);
            }else{
                screenCompanionMap.put(screenId, plateCompanionMap);
            }

            // get plateCompanion
            String plateUniqueId = screenId+plateId;
            Map<String, Map<WellCompanion, List<ImageCompanion>>> plateAcquisitionCompanionMap = new LinkedHashMap<>();
            if(plateUniqueCompanionMap.containsKey(plateUniqueId)){
                plateAcquisitionCompanionMap = plateCompanionMap.get(plateUniqueCompanionMap.get(plateUniqueId));
            }else{

                // create a plate companion
                PlateCompanion plateCompanion = new PlateCompanion.Builder()
                        .setName(plateId)
                        .setNRows(wellPlateLayout.rows)
                        .setNColumns(wellPlateLayout.columns)
                        .setColumnNamingConvention(wellPlateLayout.columnNamingConvention)
                        .setRowNamingConvention(wellPlateLayout.rowNamingConvention)
                        .build();

                plateCompanionMap.put(plateCompanion, plateAcquisitionCompanionMap);
                plateUniqueCompanionMap.put(plateUniqueId, plateCompanion);
            }

            Map<WellCompanion, List<ImageCompanion>> wellCompanionMap = new LinkedHashMap<>();
            if(plateAcquisitionCompanionMap.containsKey(runId)){
                wellCompanionMap = plateAcquisitionCompanionMap.get(runId);
            }else{
                plateAcquisitionCompanionMap.put(runId, wellCompanionMap);
            }

            String wellUniqueId = plateUniqueId+runId+wellId;
            List<ImageCompanion> imageCompanionList = new ArrayList<>();
            if(wellUniqueCompanionMap.containsKey(wellUniqueId)){
                imageCompanionList = wellCompanionMap.get(wellUniqueCompanionMap.get(wellUniqueId));
            }else{
                // create a well companion if it doesn't already exist across the multiple plate acquisitions
                WellCompanion wellCompanion = new WellCompanion.Builder()
                        .setRow(((int)(wellId.charAt(0))) - 65) // starting at column 0
                        .setColumn(Integer.parseInt(wellId.substring(1)) - 1) // because indexing starts at 0, and well row at 1
                        .build();

                wellCompanionMap.put(wellCompanion, imageCompanionList);
                wellUniqueCompanionMap.put(wellUniqueId, wellCompanion);
            }

            // get image metadata
            ImageWithMetadata imageWithMetadata = masterImageMap.get(fieldUniqueId);

            // get Image object
            Image image = imageWithMetadata.getImage();
            Pixels px = image.getPixels();

            int sizeT = 0;
            int sizeZ = 0;
            int sizeC = 0;
            for(PlaneCompanion pc : fieldPlaneMap.get(fieldUniqueId)){
                sizeT = Math.max(pc.getT(), sizeT);
                sizeC = Math.max(pc.getC(), sizeC);
                sizeZ = Math.max(pc.getZ(), sizeZ);

                // set the plane count directly in the planeCompanion, as this field is specific for each image
                // the planeCount counts all planes (i.e. 3 planes for RGB image), and doesn't take into account
                // the samplePerPixel
                if(px != null){
                    pc.setPlaneCount(px.getSizeT().getValue()*px.getSizeC().getValue()*px.getSizeZ().getValue());
                }
            }

            // create an ImageCompanion object
            ImageCompanion imageCompanion = new ImageCompanion.Builder()
                    .setId(imageCounter++)
                    .addGlobalMetadata(imageWithMetadata.getMetadata())
                    .fromImage(image)
                    .setScreenPath(screenPath)//planeCompanion.getScreenPath())
                    .setSizeC(sizeC+1)
                    .setSizeZ(sizeZ+1)
                    .setSizeT(sizeT+1)
                    .addPlanes(fieldPlaneMap.get(fieldUniqueId))
                    .build();
            imageCompanionList.add(imageCompanion);
        }

        createCompanionFile(screenCompanionMap, screenSavingPath);










        // loop over the screens
       /* for(String screenId : screenMap.keySet()){
            Map<String, Map<String, Map<String, List<PlaneCompanion>>>> plateMap = screenMap.get(screenId);
            Map<PlateCompanion, Map<String, Map<WellCompanion, List<ImageCompanion>>>> plateCompanionMap = new LinkedHashMap<>();
            String screenPath = screenSavingPath.get(screenId);

            // loop over the plates attached to the current screen
            for(String plateId : plateMap.keySet()){
                // create a plate companion
                PlateCompanion plateCompanion = new PlateCompanion.Builder()
                        .setName(plateId)
                        .setNRows(wellPlateLayout.rows)
                        .setNColumns(wellPlateLayout.columns)
                        .setColumnNamingConvention(wellPlateLayout.columnNamingConvention)
                        .setRowNamingConvention(wellPlateLayout.rowNamingConvention)
                        .build();

                Map<String, Map<String, List<PlaneCompanion>>> plateAcquisitionMap = plateMap.get(plateId);
                Map<String, Map<WellCompanion, List<ImageCompanion>>> plateAcquisitionCompanionMap = new LinkedHashMap<>();

                // loop over the plate acquisitions linked to the current plate
                for(String plateAcquisitionId : plateAcquisitionMap.keySet()){
                    Map<String, List<PlaneCompanion>> wellMap = plateAcquisitionMap.get(plateAcquisitionId);
                    Map<WellCompanion, List<ImageCompanion>> wellCompanionMap = new LinkedHashMap<>();

                    // loop over the wells linked to the current plate acquisition
                    for(String wellId : wellMap.keySet()){
                        WellCompanion wellCompanion;

                        // Don't create a well if it already exists ; just pick-up it in the map
                        if(createdWellCompanionMap.containsKey(wellId)){
                            wellCompanion = createdWellCompanionMap.get(wellId);
                        }else {
                            // create a well companion if it doesn't already exist across the multiple plate acquisitions
                            wellCompanion = new WellCompanion.Builder()
                                    .setRow(((int)(wellId.charAt(0))) - 65) // starting at column 0
                                    .setColumn(Integer.parseInt(wellId.substring(1)) - 1) // because indexing starts at 0, and well row at 1
                                    .build();
                            createdWellCompanionMap.put(wellId, wellCompanion);
                        }

                        List<PlaneCompanion> planeList = wellMap.get(wellId);
                        List<ImageCompanion> imageCompanionList = new ArrayList<>();
                        Map<Integer, List<PlaneCompanion>> planesByFieldMap = new HashMap<>();

                        for(PlaneCompanion planeCompanion : planeList) {
                            int field = planeCompanion.getField();
                            List<PlaneCompanion> planeFieldList;
                            if(planesByFieldMap.containsKey(field)){
                                planeFieldList = planesByFieldMap.get(field);
                            }else{
                                planeFieldList = new ArrayList<>();
                            }
                            planeFieldList.add(planeCompanion);
                            planesByFieldMap.put(field, planeFieldList);
                        }

                        // loop over the images linked to the current well
                        for(int field : planesByFieldMap.keySet()) {
                            // get image metadata
                            ImageWithMetadata imageWithMetadata = masterImageMap.get(field);

                            // get Image object
                            Image image = imageWithMetadata.getImage();

                            // create an ImageCompanion object
                            ImageCompanion imageCompanion = new ImageCompanion.Builder()
                                    .setId(imageCounter++)
                                    .addGlobalMetadata(imageWithMetadata.getMetadata())
                                    .setMasterImage(image)
                                    .setScreenPath(screenPath)
                                    .addPlanes(planesByFieldMap.get(field))
                                    .build();
                            imageCompanionList.add(imageCompanion);
                        }
                        wellCompanionMap.put(wellCompanion, imageCompanionList);
                    }
                    plateAcquisitionCompanionMap.put(plateAcquisitionId, wellCompanionMap);
                }
                plateCompanionMap.put(plateCompanion, plateAcquisitionCompanionMap);
            }
            screenCompanionMap.put(screenId, plateCompanionMap);
        }
        // link all companions together in a companion.ome file
        createCompanionFile(screenCompanionMap, screenSavingPath);*/
    }


    /**
     * Build and save a companion.ome from companion objects, to be imported as a screen on OMERO.
     * <p>
     * Requirements
     * <p>
     * <ul>
     * <li> Each screen has to be saved under separate directories </li>
     * <li> All images linked to the same screen have to be saved flat, under the same directory </li>
     * </ul>
     * <p>
     *
     * @param screenCompanionMap mapping of imageCompanion by well/plate acquisition/plate/screen. The map hierarchy should follow
     *                           the given order : screenName, plateCompanion, plateAcquisitionName, wellCompanion, imageCompanion
     *                           <p>
     *                           <ul>
     *                           <li> screenName, plateAcquisitionName : give unique names ! </li>
     *                           </ul>
     *                           <p>
     * @param screenSavingPath   map of screenName vs screenPath. The screen path should be the path to the directory
     *                           containing all the images for the current screen. This path will also be used to save
     *                           the final companion.ome. The screenName should be the same as the one given in the screenCompanionMap
     *
     * @throws Exception
     */
    public static void createCompanionFile(Map<String, Map<PlateCompanion, Map<String, Map<WellCompanion, List<ImageCompanion>>>>> screenCompanionMap,
                                           Map<String, String> screenSavingPath) throws Exception {
        Map<WellCompanion, String> createdWellMap = new HashMap<>();

        // loop over the screens
        for(String screenName : screenCompanionMap.keySet()){
            // create one companion.ome file per screen
            CompanionFileGenerator companionFileGenerator = new CompanionFileGenerator();
            Map<PlateCompanion, Map<String, Map<WellCompanion, List<ImageCompanion>>>> plateCompanionMap = screenCompanionMap.get(screenName);

            // loop over the plates attached to the current screen
            for(PlateCompanion plateCompanion : plateCompanionMap.keySet()){
                // create a new plate entry
                String plateId = companionFileGenerator.addPlate(plateCompanion);

                Map<String, Map<WellCompanion, List<ImageCompanion>>> plateAcquisitionCompanionMap = plateCompanionMap.get(plateCompanion);

                // loop over the plate acquisitions attached to the current plate
                for(String plateAcquisitionName : plateAcquisitionCompanionMap.keySet()) {
                    // create a new plate acquisition entry, linked to the current plate
                    String plateAcquisitionId = companionFileGenerator.createPlateAcquisition(plateAcquisitionName, plateId);

                    // loop over the wells attached to the current plate acquisition
                    Map<WellCompanion, List<ImageCompanion>> wellCompanionMap = plateAcquisitionCompanionMap.get(plateAcquisitionName);
                    for(WellCompanion wellCompanion : wellCompanionMap.keySet()){
                        String wellId;
                        // create a new well entry only the well hasn't been created yet. Otherwise, pick it from the map
                        if(createdWellMap.containsKey(wellCompanion)){
                            wellId = createdWellMap.get(wellCompanion);
                        }else {
                            // create a new well entry and link it to the current plate
                            wellId = companionFileGenerator.addWell(wellCompanion, plateId);
                            createdWellMap.put(wellCompanion, wellId);
                        }

                        List<ImageCompanion> imageCompanionList = wellCompanionMap.get(wellCompanion);

                        // loop over the images attached to the current well
                        for(ImageCompanion imageCompanion : imageCompanionList) {
                            // create a new well entry and link it to the current well and plate acquisition
                            companionFileGenerator.addImage(imageCompanion, wellId, plateAcquisitionId);
                        }
                    }
                }
            }
            // build and save the companion file
            companionFileGenerator.buildCompanionFromImageFolder(screenSavingPath.get(screenName), screenName);
        }
    }


    /**
     * Convenient class to store the Image object and its associated metadata,
     * read from the corresponding image file.
     */
    public static class ImageWithMetadata {
        private final Image image;
        private final Map<String, String> metadata;

        public ImageWithMetadata(Image image, Map<String, String> metadata) {
            this.image = image;
            this.metadata = metadata;
        }
        public Image getImage() { return image; }
        public Map<String, String> getMetadata() { return metadata; }
    }
}
