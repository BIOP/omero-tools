import ch.epfl.biop.ome.companion.CompanionFileGenerator;
import ch.epfl.biop.ome.companion.wrappers.ImageCompanion;
import ch.epfl.biop.ome.companion.wrappers.PlateCompanion;
import ch.epfl.biop.ome.companion.wrappers.WellCompanion;
import ome.xml.model.Image;
import ome.xml.model.Instrument;
import ome.xml.model.enums.NamingConvention;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CompanionGeneratorTest {

    private static final String parentFolderPath = "src/main/resources/images";
    private static final String GENERAL_MAPANNOTATION_NAMESPACE = "openmicroscopy.org/omero/client/mapAnnotation";
    private static final String key1 = "experiment";
    private static final String value1 = "exp1";
    private static final List<String> tagList = new ArrayList<String>(){{
        add("EdU-");
        add("RFP-");
    }};


    public static void main(String[] args) throws Exception {
        runWithManualImageSettings();
        //runWithFullImageSettings();
    }


    private static void runWithFullImageSettings() throws Exception {

        // read a bunch of images
        ImageReader imageReader = new ImageReader();
        List<String> imageNames = imageReader.readImages(parentFolderPath);
        CompanionFileGenerator companionFileGenerator = new CompanionFileGenerator();

        // set the plate we are working on
        PlateCompanion plateCompanion = new PlateCompanion.Builder()
                .setName("Plate1")
                .setNRows(8)
                .setNColumns(12)
                .setColumnNamingConvention(NamingConvention.NUMBER)
                .setRowNamingConvention(NamingConvention.LETTER)
                .build();
        int plateId = companionFileGenerator.setPlate(plateCompanion.createPlate());

        Map<String, Integer> plateAcquisitionMap = new HashMap<>();
        Map<String, Integer> wellMap = new HashMap<>();

        for(String name: imageNames){

            // get well position from image name
            String[] wellNumber = name.split("_");
            int row = convertLetterToNumber(wellNumber[0].substring(0, 1));
            int col = Integer.parseInt(wellNumber[0].substring(1)) - 1;

            // get the current plate acquisition
            String currentRun = wellNumber[1];
            int plateAcqusitionId = -1;
            if(plateAcquisitionMap.containsKey(currentRun)){
                plateAcqusitionId = plateAcquisitionMap.get(currentRun);
            }else{
                // create a new plate acquisition
                plateAcqusitionId = companionFileGenerator.createPlateAcquisition(currentRun);
                plateAcquisitionMap.put(currentRun, plateAcqusitionId);
            }

            // get the current well
            String wellPosition = String.format("Well:%d_%d", row, col);
            int wellId;
            if(wellMap.containsKey(wellPosition)){
                wellId = wellMap.get(wellPosition);
            }else{
                // create a new well
                WellCompanion wellCompanion = new WellCompanion.Builder()
                        .setRow(row)
                        .setColumn(col)
                        .build();
                wellId = companionFileGenerator.addWell(wellCompanion.createWell());
                wellMap.put(wellPosition, wellId);
            }

            Image image = new Image(imageReader.getMetadata().getImage(0));
            image.setName(name);
            Instrument instrument = image.getLinkedInstrument();
            if(instrument != null)
                companionFileGenerator.setInstrument(instrument);
            ImageCompanion imageCompanion = new ImageCompanion.Builder().setImage(image);


            imageCompanion.addTags(tagList);
            imageCompanion.addKVP(key1, value1, "Test");
            companionFileGenerator.addImage(imageCompanion.createImage(), wellId, plateAcqusitionId,
                    imageCompanion.createMapAnnotations(), imageCompanion.createTagAnnotations());
        }

        companionFileGenerator.buildCompanionFromImageFolder(parentFolderPath, "Test");
    }



    private static void runWithManualImageSettings() throws Exception {

        // read a bunch of images
        ImageReader imageReader = new ImageReader();
        List<String> imageNames = imageReader.readImages(parentFolderPath);
        CompanionFileGenerator companionFileGenerator = new CompanionFileGenerator();

        // set the plate we are working on
        PlateCompanion plateCompanion = new PlateCompanion.Builder()
                .setName("Plate1")
                .setNRows(8)
                .setNColumns(12)
                .setColumnNamingConvention(NamingConvention.NUMBER)
                .setRowNamingConvention(NamingConvention.LETTER)
                .build();
        int plateId = companionFileGenerator.setPlate(plateCompanion.createPlate());

        Map<String, Integer> plateAcquisitionMap = new HashMap<>();
        Map<String, Integer> wellMap = new HashMap<>();

        for(String name: imageNames){

            // get well position from image name
            String[] wellNumber = name.split("_");
            int row = convertLetterToNumber(wellNumber[0].substring(0, 1));
            int col = Integer.parseInt(wellNumber[0].substring(1)) - 1;

            // get the current plate acquisition
            String currentRun = wellNumber[1];
            int plateAcqusitionId = -1;
            if(plateAcquisitionMap.containsKey(currentRun)){
                plateAcqusitionId = plateAcquisitionMap.get(currentRun);
            }else{
                // create a new plate acquisition
                plateAcqusitionId = companionFileGenerator.createPlateAcquisition(currentRun);
                plateAcquisitionMap.put(currentRun, plateAcqusitionId);
            }

            // get the current well
            String wellPosition = String.format("Well:%d_%d", row, col);
            int wellId;
            if(wellMap.containsKey(wellPosition)){
                wellId = wellMap.get(wellPosition);
            }else{
                // create a new well
                WellCompanion wellCompanion = new WellCompanion.Builder()
                        .setRow(row)
                        .setColumn(col)
                        .build();
                wellId = companionFileGenerator.addWell(wellCompanion.createWell());
                wellMap.put(wellPosition, wellId);
            }


            ImageCompanion imageCompanion = new ImageCompanion.Builder()
                    .setName(name)
                    .setPixelSizeX(imageReader.getPixelSizeX())
                    .setPixelSizeY(imageReader.getPixelSizeY())
                    .setDimensionOrder(imageReader.getDimensionOrder())
                    .setPixelType(imageReader.getPixelType())
                    .setSizeC(imageReader.getSizeC())
                    .setSizeT(imageReader.getSizeT())
                    .setSizeX(imageReader.getSizeX())
                    .setSizeY(imageReader.getSizeY())
                    .setSizeZ(imageReader.getSizeZ())
                    .build();

            imageCompanion.addTags(tagList);
            imageCompanion.addKVP(key1, value1, "Test");
            companionFileGenerator.addImage(imageCompanion.createImage(), wellId, plateAcqusitionId,
                    imageCompanion.createMapAnnotations(), imageCompanion.createTagAnnotations());
        }

        companionFileGenerator.buildCompanionFromImageFolder(parentFolderPath, "Test");
    }


    /**
     * convert alphanumeric well position to numeric position
     *
     * @param letter
     * @return
     */
    private static int convertLetterToNumber(String letter){
        switch(letter){
            case "A":
                return 0;
            case "B":
                return 1;
            case "C":
                return 2;
            case "D":
                return 3;
            case "E":
                return 4;
            case "F":
                return 5;
            case "G":
                return 6;
            case "H":
                return 7;
            default: return -1;
        }
    }
}
