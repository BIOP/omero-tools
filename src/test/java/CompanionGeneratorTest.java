import ch.epfl.biop.ome.companion.CompanionFileGenerator;
import ch.epfl.biop.ome.companion.wrappers.ImageCompanion;
import ch.epfl.biop.ome.companion.wrappers.PlateCompanion;
import ch.epfl.biop.ome.companion.wrappers.WellCompanion;
import ome.units.UNITS;
import ome.units.quantity.Length;
import ome.xml.model.enums.DimensionOrder;
import ome.xml.model.enums.NamingConvention;
import ome.xml.model.enums.PixelType;

public class CompanionGeneratorTest {

    public static void main(String[] args) throws Exception {
        PlateCompanion plateCompanion = new PlateCompanion.Builder()
                .setName("Plate1")
                .setNRows(8)
                .setNColumns(12)
                .setColumnNamingConvention(NamingConvention.LETTER)
                .setRowNamingConvention(NamingConvention.NUMBER)
                .build();


        WellCompanion wellCompanion = new WellCompanion.Builder()
                .setRow(1)
                .setColumn(1)
                .build();


        ImageCompanion imageCompanion = new ImageCompanion.Builder()
                .setName("Image1")
                .setPixelSizeX(new Length(2, UNITS.MICROMETER))
                .setPixelSizeY(new Length(2, UNITS.MICROMETER))
                .setDimensionOrder(DimensionOrder.XYCZT)
                .setPixelType(PixelType.INT8)
                .setSizeC(1)
                .setSizeT(1)
                .setSizeX(512)
                .setSizeY(512)
                .setSizeZ(1)
                .build();


        ImageCompanion imageCompanion2 = new ImageCompanion.Builder()
                .setName("Image2")
                .setPixelSizeX(new Length(3, UNITS.MICROMETER))
                .setPixelSizeY(new Length(3, UNITS.MICROMETER))
                .setDimensionOrder(DimensionOrder.XYCZT)
                .setPixelType(PixelType.INT8)
                .setSizeC(1)
                .setSizeT(1)
                .setSizeX(1024)
                .setSizeY(1024)
                .setSizeZ(3)
                .build();


        CompanionFileGenerator companionFileGenerator = new CompanionFileGenerator();
        int plateId = companionFileGenerator.addPlate(plateCompanion.createPlate());
        int wellId = companionFileGenerator.addWell(wellCompanion.createWell());
        int paId = companionFileGenerator.createPlateAcquisition("Run1", plateId);
        companionFileGenerator.addImage(imageCompanion.createImage(), wellId, paId, null,null);
        companionFileGenerator.addImage(imageCompanion2.createImage(), wellId, paId, null,null);

        companionFileGenerator.buildCompanionFromImageFolder("C:\\Users\\dornier\\Downloads\\testcompanion", "test");

    }
}
