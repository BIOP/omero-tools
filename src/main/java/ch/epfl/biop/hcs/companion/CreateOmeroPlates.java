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


    public static void createCompanionFileFromImages(Map<String, Map<String, Map<String, Map<String, List<File>>>>> screenMap,
                                              Map<String, String> screenSavingPath) throws Exception {
        Map<String, Map<PlateCompanion, Map<String, Map<WellCompanion, List<ImageCompanion>>>>> screenCompanionMap = new HashMap<>();
        Map<String, WellCompanion> createdWellCompanionMap = new LinkedHashMap<>();
        int imageCounter = 0;

        // read a bunch of images
        List<File> imageFileList = screenMap.values().stream()
                .flatMap(m1 -> m1.values().stream())
                .flatMap(m2 -> m2.values().stream())
                .flatMap(m3 -> m3.values().stream())
                .flatMap(List::stream)
                .collect(Collectors.toList());

        Map<File, ImageWithMetadata> fileToImage = imageFileList.parallelStream()
                .map(imageFile -> {
                    try (IFormatReader reader = getNewReader(imageFile.getAbsolutePath())) {
                        IMetadata omexmlMetadata = (IMetadata) reader.getMetadataStore();
                        OMEXMLMetadataRoot root = (OMEXMLMetadataRoot) omexmlMetadata.getRoot();
                        Image image = root.getImage(0);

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

        for(String screenId : screenMap.keySet()){
            Map<String, Map<String, Map<String, List<File>>>> plateMap = screenMap.get(screenId);
            Map<PlateCompanion, Map<String, Map<WellCompanion, List<ImageCompanion>>>> plateCompanionMap = new LinkedHashMap<>();

            for(String plateId : plateMap.keySet()){
                PlateCompanion plateCompanion = new PlateCompanion.Builder()
                        .setName(plateId)
                        .setNRows(8)
                        .setNColumns(12)
                        .setColumnNamingConvention(NamingConvention.NUMBER)
                        .setRowNamingConvention(NamingConvention.LETTER)
                        .build();

                Map<String, Map<String, List<File>>> plateAcquisitionMap = plateMap.get(plateId);
                Map<String, Map<WellCompanion, List<ImageCompanion>>> plateAcquisitionCompanionMap = new LinkedHashMap<>();

                for(String plateAcquisitionId : plateAcquisitionMap.keySet()){
                    Map<String, List<File>> wellMap = plateAcquisitionMap.get(plateAcquisitionId);
                    Map<WellCompanion, List<ImageCompanion>> wellCompanionMap = new LinkedHashMap<>();

                    for(String wellId : wellMap.keySet()){
                        WellCompanion wellCompanion;
                        if(createdWellCompanionMap.containsKey(wellId)){
                            wellCompanion = createdWellCompanionMap.get(wellId);
                        }else {
                            String[] rowColumns = wellId.split("-");
                            wellCompanion = new WellCompanion.Builder()
                                    .setRow(((int)(rowColumns[0].charAt(0))) - 65) // starting at column 0
                                    .setColumn(Integer.parseInt(rowColumns[1]) - 1) // because indexing starts at 0, and well row at 1
                                    .build();
                            createdWellCompanionMap.put(wellId, wellCompanion);
                        }

                        List<File> imageList = wellMap.get(wellId);
                        List<ImageCompanion> imageCompanionList = new ArrayList<>();

                        for(File imageFile : imageList) {
                            ImageWithMetadata imageWithMetadata = fileToImage.get(imageFile);
                            Image image = imageWithMetadata.getImage();
                            ImageCompanion imageCompanion = new ImageCompanion.Builder()
                                    .setId(imageCounter++)
                                    .setName(image.getName())
                                    .addGlobalMetadata(imageWithMetadata.getMetadata())
                                    .setDimensionOrder(image.getPixels().getDimensionOrder())
                                    .setObjectiveSettings(image.getObjectiveSettings())
                                    .setInstrument(image.getLinkedInstrument())
                                    .setAcquisitionDate(image.getAcquisitionDate())
                                    .addChannels(image.getPixels().copyChannelList())
                                    .setSizeC(image.getPixels().getSizeC().getValue())
                                    .setSizeZ(image.getPixels().getSizeZ().getValue())
                                    .setSizeT(image.getPixels().getSizeT().getValue())
                                    .setSizeX(image.getPixels().getSizeX().getValue())
                                    .setSizeY(image.getPixels().getSizeY().getValue())
                                    .setPixelType(image.getPixels().getType())
                                    .setPixelSizeX(image.getPixels().getPhysicalSizeX())
                                    .setPixelSizeY(image.getPixels().getPhysicalSizeY())
                                    .setPixelSizeZ(image.getPixels().getPhysicalSizeZ())
                                    .setTimeIncrement(image.getPixels().getTimeIncrement())
                                   // .setImage(image)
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
        createCompanionFile(screenCompanionMap, screenSavingPath);
    }


    public static void createCompanionFile(Map<String, Map<PlateCompanion, Map<String, Map<WellCompanion, List<ImageCompanion>>>>> screenCompanionMap, Map<String, String> screenSavingPath) throws Exception {
        Map<WellCompanion, String> createdWellMap = new HashMap<>();

        for(String screenName : screenCompanionMap.keySet()){
            CompanionFileGenerator companionFileGenerator = new CompanionFileGenerator();
            Map<PlateCompanion, Map<String, Map<WellCompanion, List<ImageCompanion>>>> plateCompanionMap = screenCompanionMap.get(screenName);

            for(PlateCompanion plateCompanion : plateCompanionMap.keySet()){
                String plateId = companionFileGenerator.addPlate(plateCompanion);

                Map<String, Map<WellCompanion, List<ImageCompanion>>> plateAcquisitionCompanionMap = plateCompanionMap.get(plateCompanion);

                for(String plateAcquisitionName : plateAcquisitionCompanionMap.keySet()) {
                    String plateAcquisitionId = companionFileGenerator.createPlateAcquisition(plateAcquisitionName, plateId);

                    Map<WellCompanion, List<ImageCompanion>> wellCompanionMap = plateAcquisitionCompanionMap.get(plateAcquisitionName);
                    for(WellCompanion wellCompanion : wellCompanionMap.keySet()){
                        String wellId;
                        if(createdWellMap.containsKey(wellCompanion)){
                            wellId = createdWellMap.get(wellCompanion);
                        }else {
                            wellId = companionFileGenerator.addWell(wellCompanion, plateId);
                            createdWellMap.put(wellCompanion, wellId);
                        }

                        List<ImageCompanion> imageCompanionList = wellCompanionMap.get(wellCompanion);

                        for(ImageCompanion imageCompanion : imageCompanionList) {
                            companionFileGenerator.addImage(imageCompanion, wellId, plateAcquisitionId);
                        }
                    }
                }
            }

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

    private static class ImageWithMetadata {
        private final Image image;
        private final Map<String, String> metadata;

        public ImageWithMetadata(Image image, Map<String, String> metadata) {
            this.image = image;
            this.metadata = metadata;
        }
        private Image getImage() { return image; }
        private Map<String, String> getMetadata() { return metadata; }
    }

}
