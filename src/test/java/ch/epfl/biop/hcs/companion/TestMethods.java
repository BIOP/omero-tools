package ch.epfl.biop.hcs.companion;

import ome.units.UNITS;
import ome.units.quantity.Length;
import ome.xml.model.Channel;
import ome.xml.model.Plate;
import ome.xml.model.enums.DimensionOrder;
import ome.xml.model.enums.NamingConvention;
import ome.xml.model.enums.PixelType;
import ome.xml.model.primitives.Timestamp;
import org.joda.time.Instant;
import org.junit.jupiter.api.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TestMethods {

    @BeforeAll
    static void setUpAll() {
        // runs once before all tests
        System.out.println("Starting tests");
    }
   /* @BeforeEach
    void setUp() {
        // runs before EACH test

    }*/

    @Test
    void testPlateCompanionWithoutName() {
        assertThrows(Exception.class, () -> new PlateCompanion.Builder()
                .setNRows(8)
                .setNColumns(12)
                .setColumnNamingConvention(NamingConvention.NUMBER)
                .setRowNamingConvention(NamingConvention.LETTER)
                .build());
    }

    @Test
    void testPlateCompanionMissingAllFields() {
        PlateCompanion pc = new PlateCompanion.Builder()
                .setName("MyPlate")
                .build();
        Plate plate = pc.createPlate();
        assertEquals(8, plate.getRows().getValue());
        assertEquals(12, plate.getColumns().getValue());
        assertEquals(NamingConvention.LETTER, plate.getRowNamingConvention());
        assertEquals(NamingConvention.NUMBER, plate.getColumnNamingConvention());
    }

    @Test
    void testPlateCompanionMissingFields() {
        PlateCompanion pc = new PlateCompanion.Builder()
                .setName("MyPlate")
                .setNRows(2)
                .setColumnNamingConvention(NamingConvention.LETTER)
                .build();
        Plate plate = pc.createPlate();
        assertEquals(2, plate.getRows().getValue());
        assertEquals(12, plate.getColumns().getValue());
        assertEquals(NamingConvention.LETTER, plate.getRowNamingConvention());
        assertEquals(NamingConvention.LETTER, plate.getColumnNamingConvention());
    }

    @Test
    void testImageCompanionMissingName(){
        List<Channel> channels = new ArrayList<>();
        channels.add(new Channel());
        channels.add(new Channel());
        assertThrows(Exception.class, () -> new ImageCompanion.Builder()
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
                .addChannels(channels)
                .build());
    }

    @Test
    void testImageCompanionMissingPixelSize(){
        List<Channel> channels = new ArrayList<>();
        channels.add(new Channel());
        channels.add(new Channel());
        assertThrows(Exception.class, () -> new ImageCompanion.Builder()
                .setName("Image")
                .addGlobalMetadata(new HashMap<>())
                .setPixelSizeY(new Length(5, UNITS.MICROMETER))
                .setDimensionOrder(DimensionOrder.XYCTZ)
                .setPixelType(PixelType.UINT8)
                .setSizeC(3)
                .setSizeT(1)
                .setSizeZ(1)
                .setSizeY(28)
                .setSizeX(28)
                .setAcquisitionDate(new Timestamp(Instant.now()))
                .addChannels(channels)
                .build());

        assertThrows(Exception.class, () -> new ImageCompanion.Builder()
                .setName("Image")
                .addGlobalMetadata(new HashMap<>())
                .setPixelSizeX(new Length(5, UNITS.MICROMETER))
                .setDimensionOrder(DimensionOrder.XYCTZ)
                .setPixelType(PixelType.UINT8)
                .setSizeC(3)
                .setSizeT(1)
                .setSizeZ(1)
                .setSizeY(28)
                .setSizeX(28)
                .setAcquisitionDate(new Timestamp(Instant.now()))
                .addChannels(channels)
                .build());
    }

    @Test
    void testImageCompanionMissingVoxelSize(){
        List<Channel> channels = new ArrayList<>();
        channels.add(new Channel());
        channels.add(new Channel());
        assertThrows(Exception.class, () -> new ImageCompanion.Builder()
                .setName("Image")
                .addGlobalMetadata(new HashMap<>())
                .setPixelSizeY(new Length(5, UNITS.MICROMETER))
                .setPixelSizeX(new Length(5, UNITS.MICROMETER))
                .setDimensionOrder(DimensionOrder.XYCTZ)
                .setPixelType(PixelType.UINT8)
                .setSizeC(3)
                .setSizeT(1)
                .setSizeZ(3)
                .setSizeY(28)
                .setSizeX(28)
                .setAcquisitionDate(new Timestamp(Instant.now()))
                .addChannels(channels)
                .build());
    }

    @Test
    void testImageCompanionMissingPixelType(){
        List<Channel> channels = new ArrayList<>();
        channels.add(new Channel());
        channels.add(new Channel());
        assertThrows(Exception.class, () -> new ImageCompanion.Builder()
                .setName("Image")
                .addGlobalMetadata(new HashMap<>())
                .setPixelSizeY(new Length(5, UNITS.MICROMETER))
                .setPixelSizeX(new Length(5, UNITS.MICROMETER))
                .setDimensionOrder(DimensionOrder.XYCTZ)
                .setSizeC(3)
                .setSizeT(1)
                .setSizeZ(1)
                .setSizeY(28)
                .setSizeX(28)
                .setAcquisitionDate(new Timestamp(Instant.now()))
                .addChannels(channels)
                .build());
    }

    @Test
    void testImageCompanionMissingDimensionOrder(){
        List<Channel> channels = new ArrayList<>();
        channels.add(new Channel());
        channels.add(new Channel());
        assertThrows(Exception.class, () -> new ImageCompanion.Builder()
                .setName("Image")
                .addGlobalMetadata(new HashMap<>())
                .setPixelSizeY(new Length(5, UNITS.MICROMETER))
                .setPixelSizeX(new Length(5, UNITS.MICROMETER))
                .setPixelType(PixelType.UINT8)
                .setSizeC(3)
                .setSizeT(1)
                .setSizeZ(1)
                .setSizeY(28)
                .setSizeX(28)
                .setAcquisitionDate(new Timestamp(Instant.now()))
                .addChannels(channels)
                .build());
    }

    @Test
    void testImageCompanionMissingImageSize(){
        List<Channel> channels = new ArrayList<>();
        channels.add(new Channel());
        channels.add(new Channel());
        assertThrows(Exception.class, () -> new ImageCompanion.Builder()
                .setName("Image")
                .addGlobalMetadata(new HashMap<>())
                .setPixelSizeY(new Length(5, UNITS.MICROMETER))
                .setPixelSizeX(new Length(5, UNITS.MICROMETER))
                .setDimensionOrder(DimensionOrder.XYCTZ)
                .setPixelType(PixelType.UINT8)
                .setSizeC(3)
                .setSizeT(1)
                .setSizeZ(1)
                .setSizeX(28)
                .setAcquisitionDate(new Timestamp(Instant.now()))
                .addChannels(channels)
                .build());

        assertThrows(Exception.class, () -> new ImageCompanion.Builder()
                .setName("Image")
                .addGlobalMetadata(new HashMap<>())
                .setPixelSizeY(new Length(5, UNITS.MICROMETER))
                .setPixelSizeX(new Length(5, UNITS.MICROMETER))
                .setDimensionOrder(DimensionOrder.XYCTZ)
                .setPixelType(PixelType.UINT8)
                .setSizeC(3)
                .setSizeT(1)
                .setSizeZ(1)
                .setSizeY(28)
                .setAcquisitionDate(new Timestamp(Instant.now()))
                .addChannels(channels)
                .build());
    }

    @Test
    void testImageCompanionMissingTimeIncrement(){
        List<Channel> channels = new ArrayList<>();
        channels.add(new Channel());
        channels.add(new Channel());
        assertThrows(Exception.class, () -> new ImageCompanion.Builder()
                .setName("Image")
                .addGlobalMetadata(new HashMap<>())
                .setPixelSizeY(new Length(5, UNITS.MICROMETER))
                .setPixelSizeX(new Length(5, UNITS.MICROMETER))
                .setPixelType(PixelType.UINT8)
                .setDimensionOrder(DimensionOrder.XYCTZ)
                .setSizeC(3)
                .setSizeT(3)
                .setSizeZ(1)
                .setSizeY(28)
                .setSizeX(28)
                .setAcquisitionDate(new Timestamp(Instant.now()))
                .addChannels(channels)
                .build());
    }

    @Test
    void testImageCompanionMissingChannels(){
        assertThrows(Exception.class, () -> new ImageCompanion.Builder()
                .setName("Image")
                .addGlobalMetadata(new HashMap<>())
                .setPixelSizeY(new Length(5, UNITS.MICROMETER))
                .setPixelSizeX(new Length(5, UNITS.MICROMETER))
                .setDimensionOrder(DimensionOrder.XYCTZ)
                .setPixelType(PixelType.UINT8)
                .setSizeC(3)
                .setSizeT(1)
                .setSizeZ(1)
                .setSizeX(28)
                .setSizeY(28)
                .setAcquisitionDate(new Timestamp(Instant.now()))
                .build());
    }

    @Test
    @Disabled("Not implemented yet")
    void testMultiply() {
        // skipped
    }

  /*  @AfterEach
    void tearDown() {
        // runs after EACH test
        //calculator = null;
    }*/

    @AfterAll
    static void tearDownAll() {
        // runs once after all tests
        System.out.println("Finished tests");
    }
}
