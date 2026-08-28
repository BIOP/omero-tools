package ch.epfl.biop.hcs.companion;

import loci.formats.FormatException;
import loci.formats.IFormatReader;
import loci.formats.Memoizer;
import loci.formats.MetadataTools;
import loci.formats.meta.IMetadata;
import ome.xml.meta.OMEXMLMetadataRoot;
import ome.xml.model.Image;
import ome.xml.model.enums.NamingConvention;
import java.io.File;
import java.io.IOException;
import java.util.AbstractMap.SimpleEntry;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class CreateOmeroPlates {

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
     * @param screenMap         mapping of images by well/plate acquisition/plate/screen. The map hierarchy should follow
     *                          the given order : screenName, plateName, plateAcquisitionName, wellPosition, imageFile
     *                          <p>
     *                          <ul>
     *                          <li> screenName, plateName & plateAcquisitionName : give unique names ! </li>
     *                          <li> wellPosition: of the form 'A-1' or 'A-10', upper-case for the letter, and separated by a hyphen. Unique per plate acquisition </li>
     *                          <li> imageFile: File object for the corresponding image </li>
     *                          </ul>
     *                          <p>
     * @param screenSavingPath  map of screenName vs screen path. The screen path should be the path to the directory
     *                          containing all the images for the current screen. This path will also be used to save
     *                          the final companion.ome. The screenName should be the same as the one given in the screenMap.
     * @param nRowsOnPlate      number of plate rows
     * @param nColumnsOnPlate   number of plate columns
     *
     * @throws Exception
     */
    public static void createCompanionFileFromImages(Map<String, Map<String, Map<String, Map<String, List<File>>>>> screenMap,
                                              Map<String, String> screenSavingPath, int nRowsOnPlate, int nColumnsOnPlate)
            throws Exception {
        Map<String, Map<PlateCompanion, Map<String, Map<WellCompanion, List<ImageCompanion>>>>> screenCompanionMap = new HashMap<>();
        Map<String, WellCompanion> createdWellCompanionMap = new LinkedHashMap<>();
        int imageCounter = 0;

        // get the list of all image files
        List<File> imageFileList = screenMap.values().stream()
                .flatMap(m1 -> m1.values().stream())
                .flatMap(m2 -> m2.values().stream())
                .flatMap(m3 -> m3.values().stream())
                .flatMap(List::stream)
                .collect(Collectors.toList());

        // read the image files with BioFormats reader and collect their Image object and global metadata
        Map<File, ImageWithMetadata> fileToImage = imageFileList.parallelStream()
                .map(imageFile -> {
                    try (IFormatReader reader = getNewReader(imageFile.getAbsolutePath())) {
                        IMetadata omexmlMetadata = (IMetadata) reader.getMetadataStore();
                        OMEXMLMetadataRoot root = (OMEXMLMetadataRoot) omexmlMetadata.getRoot();

                        // read the Image
                        Image image = root.getImage(0);

                        // read the metadata
                        Map<String, String> globalMetadataMap = reader.getGlobalMetadata()
                                .entrySet()
                                .stream()
                                .collect(Collectors.toMap(Map.Entry::getKey, e -> e.getValue().toString()));

                        return new SimpleEntry<>(imageFile, new ImageWithMetadata(image, globalMetadataMap));
                    } catch (Exception e) {
                        e.printStackTrace();
                        return new SimpleEntry<File, ImageWithMetadata>(imageFile, null);
                    }
                })
                .filter(entry -> entry.getValue() != null)
                .collect(Collectors.toConcurrentMap(
                        SimpleEntry::getKey,
                        SimpleEntry::getValue
                ));

        // loop over the screens
        for(String screenId : screenMap.keySet()){
            Map<String, Map<String, Map<String, List<File>>>> plateMap = screenMap.get(screenId);
            Map<PlateCompanion, Map<String, Map<WellCompanion, List<ImageCompanion>>>> plateCompanionMap = new LinkedHashMap<>();

            // loop over the plates attached to the current screen
            for(String plateId : plateMap.keySet()){
                // create a plate companion
                PlateCompanion plateCompanion = new PlateCompanion.Builder()
                        .setName(plateId)
                        .setNRows(nRowsOnPlate)
                        .setNColumns(nColumnsOnPlate)
                        .setColumnNamingConvention(NamingConvention.NUMBER)
                        .setRowNamingConvention(NamingConvention.LETTER)
                        .build();

                Map<String, Map<String, List<File>>> plateAcquisitionMap = plateMap.get(plateId);
                Map<String, Map<WellCompanion, List<ImageCompanion>>> plateAcquisitionCompanionMap = new LinkedHashMap<>();

                // loop over the plate acquisitions linked to the current plate
                for(String plateAcquisitionId : plateAcquisitionMap.keySet()){
                    Map<String, List<File>> wellMap = plateAcquisitionMap.get(plateAcquisitionId);
                    Map<WellCompanion, List<ImageCompanion>> wellCompanionMap = new LinkedHashMap<>();

                    // loop over the wells linked to the current plate acquisition
                    for(String wellId : wellMap.keySet()){
                        WellCompanion wellCompanion;

                        // Don't create a well if it already exists ; just pick-up it in the map
                        if(createdWellCompanionMap.containsKey(wellId)){
                            wellCompanion = createdWellCompanionMap.get(wellId);
                        }else {
                            String[] rowColumns = wellId.split("-");

                            // create a well companion if it doesn't already exist across the multiple plate acquisitions
                            wellCompanion = new WellCompanion.Builder()
                                    .setRow(((int)(rowColumns[0].charAt(0))) - 65) // starting at column 0
                                    .setColumn(Integer.parseInt(rowColumns[1]) - 1) // because indexing starts at 0, and well row at 1
                                    .build();
                            createdWellCompanionMap.put(wellId, wellCompanion);
                        }

                        List<File> imageList = wellMap.get(wellId);
                        List<ImageCompanion> imageCompanionList = new ArrayList<>();

                        // loop over the images linked to the current well
                        for(File imageFile : imageList) {
                            // get image metadata
                            ImageWithMetadata imageWithMetadata = fileToImage.get(imageFile);

                            // get Image object
                            Image image = imageWithMetadata.getImage();

                            // create an ImageCompanion object
                            ImageCompanion imageCompanion = new ImageCompanion.Builder()
                                    .setId(imageCounter++)
                                    .addGlobalMetadata(imageWithMetadata.getMetadata())
                                    .setImage(image)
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
        createCompanionFile(screenCompanionMap, screenSavingPath);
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
    public static void createCompanionFile(Map<String, Map<PlateCompanion, Map<String, Map<WellCompanion, List<ImageCompanion>>>>> screenCompanionMap, Map<String, String> screenSavingPath) throws Exception {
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
     * Initializes the reader for this series and makes sure to use Memoization
     *
     * @param id the String path to the xml file
     * @return a BioFormats Reader with memoization
     * @throws IOException     an error while reading the data
     * @throws FormatException and error regarding the data's format
     */
    /**
     * get BioFormats reader This reader has access to
     * all image metadata.
     *
     * @param dataLocation image's path
     * @return BioFormats reader
     */
    private static IFormatReader getNewReader(String dataLocation) {
        IFormatReader reader = new loci.formats.ImageReader();
        reader.setFlattenedResolutions(false);

        Memoizer memo = new Memoizer(reader);

        // get OMEXML-metadata
        final IMetadata omeMetaIdxOmeXml = MetadataTools.createOMEXMLMetadata();
        memo.setMetadataStore(omeMetaIdxOmeXml);

        try {
            memo.setId(dataLocation); // take some time
            memo.setSeries(0); // because one opener per serie
        } catch (FormatException | IOException e) {
            e.printStackTrace();
        }
        return memo;
    }

    /**
     * Convenient class to store the Image object and its associated metadata, read from the corresponding image file.
     */
    private static class ImageWithMetadata {
        private final Image image;
        private final Map<String, String> metadata;

        private ImageWithMetadata(Image image, Map<String, String> metadata) {
            this.image = image;
            this.metadata = metadata;
        }
        private Image getImage() { return image; }
        private Map<String, String> getMetadata() { return metadata; }
    }

}
