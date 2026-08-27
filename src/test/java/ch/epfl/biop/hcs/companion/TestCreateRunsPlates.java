package ch.epfl.biop.hcs.companion;

import ome.units.UNITS;
import ome.units.quantity.Length;
import ome.xml.model.enums.DimensionOrder;
import ome.xml.model.enums.NamingConvention;
import ome.xml.model.enums.PixelType;
import ome.xml.model.primitives.Timestamp;
import org.joda.time.Instant;

import java.util.HashMap;

public class TestCreateRunsPlates {

    private static final String parentFolderPath = "src/main/resources/images";
    /**
     * Test to check if the parsing of the Operetta XML is correct
     * @param args Not used
     * @throws Exception If something goes wrong in the OME XML parsing
     */
    public static void main(String... args) throws Exception {

        CompanionFileGenerator companionFileGenerator = new CompanionFileGenerator();

        // create the plate object
        PlateCompanion plateCompanion = new PlateCompanion.Builder()
                .setName("MyPlate1")
                .setNRows(8)
                .setNColumns(12)
                .setColumnNamingConvention(NamingConvention.NUMBER)
                .setRowNamingConvention(NamingConvention.LETTER)
                .build();
        String plateId1 = companionFileGenerator.addPlate(plateCompanion);
        String plateAcquisitionId1ForPlate1 = companionFileGenerator.createPlateAcquisition(null, plateId1);
        String plateAcquisitionId2ForPlate1 = companionFileGenerator.createPlateAcquisition(null, plateId1);

        PlateCompanion plateCompanion2 = new PlateCompanion.Builder()
                .setName("MyPlate2")
                .setNRows(8)
                .setNColumns(12)
                .setColumnNamingConvention(NamingConvention.NUMBER)
                .setRowNamingConvention(NamingConvention.LETTER)
                .build();

        String plateId2 = companionFileGenerator.addPlate(plateCompanion2);
        String plateAcquisitionId1ForPlate2 = companionFileGenerator.createPlateAcquisition(null, plateId2);
        String plateAcquisitionId2ForPlate2 = companionFileGenerator.createPlateAcquisition(null, plateId2);

        // create the well object
        WellCompanion wellCompanion1 = new WellCompanion.Builder()
                .setRow(1)
                .setColumn(1)
                .build();
        String wellId1 = companionFileGenerator.addWell(wellCompanion1, plateId1);

        WellCompanion wellCompanion2 = new WellCompanion.Builder()
                .setRow(3)
                .setColumn(3)
                .build();
        String wellId2 = companionFileGenerator.addWell(wellCompanion2, plateId2);

        WellCompanion wellCompanion3 = new WellCompanion.Builder()
                .setRow(3)
                .setColumn(3)
                .build();
        String wellId3 = companionFileGenerator.addWell(wellCompanion3, plateId1);

        WellCompanion wellCompanion4 = new WellCompanion.Builder()
                .setRow(5)
                .setColumn(2)
                .build();
        String wellId4 = companionFileGenerator.addWell(wellCompanion4, plateId2);

        // create the image object
        ImageCompanion imageCompanion1 = new ImageCompanion.Builder()
                .setName("1a.tif")
                .addGlobalMetadata(new HashMap<>())
                .setPixelSizeX(new Length(5, UNITS.MICROMETER))
                .setPixelSizeY(new Length(5, UNITS.MICROMETER))
                .setDimensionOrder(DimensionOrder.XYCTZ)
                .setPixelType(PixelType.UINT8)
                .setSizeC(3)
                .setSizeT(1)
                .setSizeZ(1)
                .setSizeY(28)
                .setSizeX(28)
                .setAcquisitionDate(new Timestamp(Instant.now()))
                .build();
        companionFileGenerator.addImage(imageCompanion1, wellId1, plateAcquisitionId1ForPlate1);

        ImageCompanion imageCompanion2 = new ImageCompanion.Builder()
                .setName("6b.tif")
                .addGlobalMetadata(new HashMap<>())
                .setPixelSizeX(new Length(5, UNITS.MICROMETER))
                .setPixelSizeY(new Length(5, UNITS.MICROMETER))
                .setDimensionOrder(DimensionOrder.XYCTZ)
                .setPixelType(PixelType.UINT8)
                .setSizeC(3)
                .setSizeT(1)
                .setSizeZ(1)
                .setSizeY(28)
                .setSizeX(28)
                .setAcquisitionDate(new Timestamp(Instant.now()))
                .build();
        companionFileGenerator.addImage(imageCompanion2, wellId2, plateAcquisitionId1ForPlate2);

        ImageCompanion imageCompanion3 = new ImageCompanion.Builder()
                .setName("c2.tif")
                .addGlobalMetadata(new HashMap<>())
                .setPixelSizeX(new Length(5, UNITS.MICROMETER))
                .setPixelSizeY(new Length(5, UNITS.MICROMETER))
                .setDimensionOrder(DimensionOrder.XYCTZ)
                .setPixelType(PixelType.UINT8)
                .setSizeC(3)
                .setSizeT(1)
                .setSizeZ(1)
                .setSizeY(28)
                .setSizeX(28)
                .setAcquisitionDate(new Timestamp(Instant.now()))
                .build();
        companionFileGenerator.addImage(imageCompanion3, wellId3, plateAcquisitionId2ForPlate1);

        ImageCompanion imageCompanion4 = new ImageCompanion.Builder()
                .setName("a2.tif")
                .addGlobalMetadata(new HashMap<>())
                .setPixelSizeX(new Length(5, UNITS.MICROMETER))
                .setPixelSizeY(new Length(5, UNITS.MICROMETER))
                .setDimensionOrder(DimensionOrder.XYCTZ)
                .setPixelType(PixelType.UINT8)
                .setSizeC(3)
                .setSizeT(1)
                .setSizeZ(1)
                .setSizeY(28)
                .setSizeX(28)
                .setAcquisitionDate(new Timestamp(Instant.now()))
                .build();
        companionFileGenerator.addImage(imageCompanion4, wellId4, plateAcquisitionId2ForPlate2);

        companionFileGenerator.buildCompanionFromImageFolder(parentFolderPath, "myScreen");
    }
}
