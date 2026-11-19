package ch.epfl.biop.hcs.companion;

import ch.epfl.biop.Utils;
import ome.units.UNITS;
import ome.units.quantity.Length;
import ome.xml.model.enums.DimensionOrder;
import ome.xml.model.enums.NamingConvention;
import ome.xml.model.enums.PixelType;
import ome.xml.model.primitives.Timestamp;
import org.joda.time.Instant;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class CreateMultipleRunsPlates {

    private static final String parentFolderPath = "D:\\Remy\\Github-projects\\omero-tools\\src\\main\\resources\\images";
    protected static int well1Row = 1;
    protected static int well1Column = 1;
    protected static int well2Row = 3;
    protected static int well2Column = 3;
    protected static int well3Row = 3;
    protected static int well3Column = 3;
    protected static int well4Row = 5;
    protected static int well4Column = 2;

    /**
     * Test to check if the parsing of the Operetta XML is correct
     * @param args Not used
     * @throws Exception If something goes wrong in the OME XML parsing
     */
    public static void main(String... args) throws Exception {
        build();
    }

    public static String build() throws Exception {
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
                .setRow(well1Row)
                .setColumn(well1Column)
                .build();
        String wellId1 = companionFileGenerator.addWell(wellCompanion1, plateId1);

        WellCompanion wellCompanion2 = new WellCompanion.Builder()
                .setRow(well2Row)
                .setColumn(well2Column)
                .build();
        String wellId2 = companionFileGenerator.addWell(wellCompanion2, plateId2);

        WellCompanion wellCompanion3 = new WellCompanion.Builder()
                .setRow(well3Row)
                .setColumn(well3Column)
                .build();
        String wellId3 = companionFileGenerator.addWell(wellCompanion3, plateId1);

        WellCompanion wellCompanion4 = new WellCompanion.Builder()
                .setRow(well4Row)
                .setColumn(well4Column)
                .build();
        String wellId4 = companionFileGenerator.addWell(wellCompanion4, plateId2);

        Map<String, PlaneCompanion> fileMap = new HashMap<>();
        fileMap.put("field1", new PlaneCompanion.Builder().setFile(new File(parentFolderPath, "1a.tif")).build());
        Map<String, PlateGenerator.ImageWithMetadata> OMEImageMap = Utils.readOMEImage(fileMap);

        // create the image object
        ImageCompanion imageCompanion1 = new ImageCompanion.Builder()
                .setName("1a.tif")
                .addGlobalMetadata(new HashMap<>())
                .setPixelSizeX(new Length(5, UNITS.MICROMETER))
                .setPixelSizeY(new Length(5, UNITS.MICROMETER))
                .setDimensionOrder(DimensionOrder.XYCTZ)
                .setPixelType(PixelType.UINT8)
                .addChannels(OMEImageMap.get("field1").getImage().getPixels().copyChannelList())
                .setSizeC(3)
                .setSizeT(1)
                .setSizeZ(1)
                .setSizeY(28)
                .setSizeX(28)
                .addPlane(fileMap.get("field1"))
                .setAcquisitionDate(new Timestamp(Instant.now()))
                .build();
        companionFileGenerator.addImage(imageCompanion1, wellId1, plateAcquisitionId1ForPlate1);

        fileMap = new HashMap<>();
        fileMap.put("field1", new PlaneCompanion.Builder().setFile(new File(parentFolderPath, "6b.tif")).build());
        OMEImageMap = Utils.readOMEImage(fileMap);

        ImageCompanion imageCompanion2 = new ImageCompanion.Builder()
                .setName("6b.tif")
                .addGlobalMetadata(new HashMap<>())
                .setPixelSizeX(new Length(5, UNITS.MICROMETER))
                .setPixelSizeY(new Length(5, UNITS.MICROMETER))
                .setDimensionOrder(DimensionOrder.XYCTZ)
                .setPixelType(PixelType.UINT8)
                .addChannels(OMEImageMap.get("field1").getImage().getPixels().copyChannelList())
                .setSizeC(3)
                .setSizeT(1)
                .setSizeZ(1)
                .setSizeY(28)
                .setSizeX(28)
                .addPlane(fileMap.get("field1"))
                .setAcquisitionDate(new Timestamp(Instant.now()))
                .build();
        companionFileGenerator.addImage(imageCompanion2, wellId2, plateAcquisitionId1ForPlate2);

        fileMap = new HashMap<>();
        fileMap.put("field1", new PlaneCompanion.Builder().setFile(new File(parentFolderPath, "c2.tif")).build());
        OMEImageMap = Utils.readOMEImage(fileMap);

        ImageCompanion imageCompanion3 = new ImageCompanion.Builder()
                .setName("c2.tif")
                .addGlobalMetadata(new HashMap<>())
                .setPixelSizeX(new Length(5, UNITS.MICROMETER))
                .setPixelSizeY(new Length(5, UNITS.MICROMETER))
                .setDimensionOrder(DimensionOrder.XYCTZ)
                .setPixelType(PixelType.UINT8)
                .addChannels(OMEImageMap.get("field1").getImage().getPixels().copyChannelList())
                .setSizeC(3)
                .setSizeT(1)
                .setSizeZ(1)
                .setSizeY(28)
                .setSizeX(28)
                .addPlane(fileMap.get("field1"))
                .setAcquisitionDate(new Timestamp(Instant.now()))
                .build();
        companionFileGenerator.addImage(imageCompanion3, wellId3, plateAcquisitionId2ForPlate1);

        fileMap = new HashMap<>();
        fileMap.put("field1", new PlaneCompanion.Builder().setFile(new File(parentFolderPath, "b2.tif")).build());
        OMEImageMap = Utils.readOMEImage(fileMap);

        ImageCompanion imageCompanion4 = new ImageCompanion.Builder()
                .setName("a2.tif")
                .addGlobalMetadata(new HashMap<>())
                .setPixelSizeX(new Length(5, UNITS.MICROMETER))
                .setPixelSizeY(new Length(5, UNITS.MICROMETER))
                .setDimensionOrder(DimensionOrder.XYCTZ)
                .setPixelType(PixelType.UINT8)
                .addChannels(OMEImageMap.get("field1").getImage().getPixels().copyChannelList())
                .setSizeC(3)
                .setSizeT(1)
                .setSizeZ(1)
                .setSizeY(28)
                .setSizeX(28)
                .addPlane(fileMap.get("field1"))
                .setAcquisitionDate(new Timestamp(Instant.now()))
                .build();
        companionFileGenerator.addImage(imageCompanion4, wellId4, plateAcquisitionId2ForPlate2);

        return companionFileGenerator.buildCompanionFromImageFolder(parentFolderPath, "myScreen");
    }
}
