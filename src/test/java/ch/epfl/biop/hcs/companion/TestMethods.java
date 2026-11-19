package ch.epfl.biop.hcs.companion;

import ch.epfl.biop.Utils;
import loci.formats.IFormatReader;
import loci.formats.meta.IMetadata;
import ome.units.UNITS;
import ome.units.quantity.Length;
import ome.xml.meta.OMEXMLMetadataRoot;
import ome.xml.model.Channel;
import ome.xml.model.ImagingEnvironment;
import ome.xml.model.LightPath;
import ome.xml.model.LightSourceSettings;
import ome.xml.model.ObjectiveSettings;
import ome.xml.model.Plate;
import ome.xml.model.PlateAcquisition;
import ome.xml.model.StageLabel;
import ome.xml.model.Well;
import ome.xml.model.enums.DimensionOrder;
import ome.xml.model.enums.NamingConvention;
import ome.xml.model.enums.PixelType;
import ome.xml.model.primitives.Timestamp;
import org.joda.time.Instant;
import org.junit.jupiter.api.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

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
        PlaneCompanion planeCompanion = new PlaneCompanion.Builder().build();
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
                .addPlane(planeCompanion)
                .setAcquisitionDate(new Timestamp(Instant.now()))
                .addChannels(channels)
                .build());
    }

    @Test
    void testImageCompanionMissingPixelSize(){
        List<Channel> channels = new ArrayList<>();
        channels.add(new Channel());
        channels.add(new Channel());
        PlaneCompanion planeCompanion = new PlaneCompanion.Builder().build();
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
                .addPlane(planeCompanion)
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
        PlaneCompanion planeCompanion = new PlaneCompanion.Builder().build();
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
                .addPlane(planeCompanion)
                .setAcquisitionDate(new Timestamp(Instant.now()))
                .addChannels(channels)
                .build());
    }

    @Test
    void testImageCompanionMissingPixelType(){
        List<Channel> channels = new ArrayList<>();
        channels.add(new Channel());
        channels.add(new Channel());
        PlaneCompanion planeCompanion = new PlaneCompanion.Builder().build();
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
                .addPlane(planeCompanion)
                .setAcquisitionDate(new Timestamp(Instant.now()))
                .addChannels(channels)
                .build());
    }

    @Test
    void testImageCompanionMissingDimensionOrder(){
        List<Channel> channels = new ArrayList<>();
        channels.add(new Channel());
        channels.add(new Channel());
        PlaneCompanion planeCompanion = new PlaneCompanion.Builder().build();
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
                .addPlane(planeCompanion)
                .setAcquisitionDate(new Timestamp(Instant.now()))
                .addChannels(channels)
                .build());
    }

    @Test
    void testImageCompanionMissingImageSize(){
        List<Channel> channels = new ArrayList<>();
        channels.add(new Channel());
        channels.add(new Channel());
        PlaneCompanion planeCompanion = new PlaneCompanion.Builder().build();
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
                .addPlane(planeCompanion)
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
                .addPlane(planeCompanion)
                .setAcquisitionDate(new Timestamp(Instant.now()))
                .addChannels(channels)
                .build());
    }

    @Test
    void testImageCompanionMissingTimeIncrement(){
        List<Channel> channels = new ArrayList<>();
        channels.add(new Channel());
        channels.add(new Channel());
        PlaneCompanion planeCompanion = new PlaneCompanion.Builder().build();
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
                .addPlane(planeCompanion)
                .setAcquisitionDate(new Timestamp(Instant.now()))
                .addChannels(channels)
                .build());
    }

    @Test
    void testImageCompanionMissingPlane(){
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
                .setSizeT(1)
                .setSizeZ(1)
                .setSizeY(28)
                .setSizeX(28)
                .setAcquisitionDate(new Timestamp(Instant.now()))
                .addChannels(channels)
                .build());
    }

    @Test
    void testImageCompanionMissingChannels(){
        PlaneCompanion planeCompanion = new PlaneCompanion.Builder().build();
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
                .addPlane(planeCompanion)
                .setAcquisitionDate(new Timestamp(Instant.now()))
                .build());
    }

    @Test
    void testImageCompanionMissingDescriptionButNotMetadata(){
        List<Channel> channels = new ArrayList<>();
        channels.add(new Channel());
        channels.add(new Channel());
        Map<String, String> metadata = new HashMap<>();
        metadata.put("test,", "test");
        PlaneCompanion planeCompanion = new PlaneCompanion.Builder().build();
        assertDoesNotThrow(() -> new ImageCompanion.Builder()
                .setName("Image")
                .addGlobalMetadata(metadata)
                .setPixelSizeY(new Length(5, UNITS.MICROMETER))
                .setPixelSizeX(new Length(5, UNITS.MICROMETER))
                .setPixelType(PixelType.UINT8)
                .setDimensionOrder(DimensionOrder.XYCTZ)
                .setSizeC(3)
                .setSizeT(1)
                .setSizeZ(1)
                .setSizeY(28)
                .setSizeX(28)
                .addPlane(planeCompanion)
                .setAcquisitionDate(new Timestamp(Instant.now()))
                .addChannels(channels)
                .build());
    }

    @Test
    void testImageCompanionMissingInstrument(){
        List<Channel> channels = new ArrayList<>();
        channels.add(new Channel());
        channels.add(new Channel());
        PlaneCompanion planeCompanion = new PlaneCompanion.Builder().build();
        assertThrows(Exception.class, () -> new ImageCompanion.Builder()
                .setName("Image")
                .addGlobalMetadata(new HashMap<>())
                .setPixelSizeY(new Length(5, UNITS.MICROMETER))
                .setPixelSizeX(new Length(5, UNITS.MICROMETER))
                .setPixelType(PixelType.UINT8)
                .setDimensionOrder(DimensionOrder.XYCTZ)
                .setSizeC(3)
                .setSizeT(1)
                .setSizeZ(1)
                .setSizeY(28)
                .setSizeX(28)
                .addPlane(planeCompanion)
                .setAcquisitionDate(new Timestamp(Instant.now()))
                .setObjectiveSettings(new ObjectiveSettings())
                .addChannels(channels)
                .build());

        assertThrows(Exception.class, () -> new ImageCompanion.Builder()
                .setName("Image")
                .addGlobalMetadata(new HashMap<>())
                .setPixelSizeY(new Length(5, UNITS.MICROMETER))
                .setPixelSizeX(new Length(5, UNITS.MICROMETER))
                .setPixelType(PixelType.UINT8)
                .setDimensionOrder(DimensionOrder.XYCTZ)
                .setSizeC(3)
                .setSizeT(1)
                .setSizeZ(1)
                .setSizeY(28)
                .setSizeX(28)
                .addPlane(planeCompanion)
                .setAcquisitionDate(new Timestamp(Instant.now()))
                .setLightPath(new LightPath())
                .addChannels(channels)
                .build());

        assertThrows(Exception.class, () -> new ImageCompanion.Builder()
                .setName("Image")
                .addGlobalMetadata(new HashMap<>())
                .setPixelSizeY(new Length(5, UNITS.MICROMETER))
                .setPixelSizeX(new Length(5, UNITS.MICROMETER))
                .setPixelType(PixelType.UINT8)
                .setDimensionOrder(DimensionOrder.XYCTZ)
                .setSizeC(3)
                .setSizeT(1)
                .setSizeZ(1)
                .setSizeY(28)
                .setSizeX(28)
                .addPlane(planeCompanion)
                .setAcquisitionDate(new Timestamp(Instant.now()))
                .setImagingEnvironment(new ImagingEnvironment())
                .addChannels(channels)
                .build());

        assertThrows(Exception.class, () -> new ImageCompanion.Builder()
                .setName("Image")
                .addGlobalMetadata(new HashMap<>())
                .setPixelSizeY(new Length(5, UNITS.MICROMETER))
                .setPixelSizeX(new Length(5, UNITS.MICROMETER))
                .setPixelType(PixelType.UINT8)
                .setDimensionOrder(DimensionOrder.XYCTZ)
                .setSizeC(3)
                .setSizeT(1)
                .setSizeZ(1)
                .setSizeY(28)
                .setSizeX(28)
                .addPlane(planeCompanion)
                .setAcquisitionDate(new Timestamp(Instant.now()))
                .setLightSourceSettings(new LightSourceSettings())
                .addChannels(channels)
                .build());

        assertThrows(Exception.class, () -> new ImageCompanion.Builder()
                .setName("Image")
                .addGlobalMetadata(new HashMap<>())
                .setPixelSizeY(new Length(5, UNITS.MICROMETER))
                .setPixelSizeX(new Length(5, UNITS.MICROMETER))
                .setPixelType(PixelType.UINT8)
                .setDimensionOrder(DimensionOrder.XYCTZ)
                .setSizeC(3)
                .setSizeT(1)
                .setSizeZ(1)
                .setSizeY(28)
                .setSizeX(28)
                .addPlane(planeCompanion)
                .setAcquisitionDate(new Timestamp(Instant.now()))
                .setStageLabel(new StageLabel())
                .addChannels(channels)
                .build());
    }

    @Test
    void TestOnePlateCreation(){
        AtomicReference<String> filePath = new AtomicReference<>("");
        assertDoesNotThrow(()-> {
            filePath.set(CreateOnePlate.build());
        } );

        try (IFormatReader reader = Utils.getNewReader(filePath.get())) {
            IMetadata omexmlMetadata = (IMetadata) reader.getMetadataStore();
            OMEXMLMetadataRoot r = (OMEXMLMetadataRoot) omexmlMetadata.getRoot();

            Plate plate = r.getPlate(0);
            assertNotNull(plate);
            assertThrows(Exception.class, () -> r.getPlate(1));

            List<Well> wellList = plate.copyWellList();
            assertEquals(2, wellList.size());

            wellList.forEach(well-> {
                if( (well.getRow().getValue() == CreateOnePlate.well1Row && well.getColumn().getValue() == CreateOnePlate.well1Column) ||
                        (well.getRow().getValue() == CreateOnePlate.well2Row && well.getColumn().getValue() == CreateOnePlate.well2Column)){
                    assertEquals(1,1);
                }else{
                    assertEquals(0,1);
                }
            });

            PlateAcquisition pa = plate.getPlateAcquisition(0);
            assertNotNull(pa);
            assertThrows(Exception.class, () -> plate.getPlateAcquisition(1));

        } catch (Exception e) {
            e.printStackTrace();
            assertNotNull(null);
        }
    }

    @Test
    void TestMultiplePlatesCreation(){
        AtomicReference<String> filePath = new AtomicReference<>("");
        assertDoesNotThrow(()-> {
            filePath.set(CreateMultiplePlates.build());
        } );

        try (IFormatReader reader = Utils.getNewReader(filePath.get())) {
            IMetadata omexmlMetadata = (IMetadata) reader.getMetadataStore();
            OMEXMLMetadataRoot r = (OMEXMLMetadataRoot) omexmlMetadata.getRoot();

            Plate plate1 = r.getPlate(0);
            Plate plate2 = r.getPlate(1);
            assertNotNull(plate1);
            assertNotNull(plate2);
            assertThrows(Exception.class, () -> r.getPlate(2));

            List<Well> well1List = plate1.copyWellList();
            assertEquals(1, well1List.size());
            well1List.forEach(well-> {
                if( (well.getRow().getValue() == CreateMultiplePlates.well1Row && well.getColumn().getValue() == CreateMultiplePlates.well1Column)){
                    assertEquals(1,1);
                }else{
                    assertEquals(0,1);
                }
            });

            List<Well> well2List = plate2.copyWellList();
            assertEquals(1, well2List.size());
            well2List.forEach(well-> {
                if( (well.getRow().getValue() == CreateMultiplePlates.well2Row && well.getColumn().getValue() == CreateMultiplePlates.well2Column)){
                    assertEquals(1,1);
                }else{
                    assertEquals(0,1);
                }
            });

            PlateAcquisition pa1 = plate1.getPlateAcquisition(0);
            assertNotNull(pa1);
            assertThrows(Exception.class, () -> plate1.getPlateAcquisition(1));

            PlateAcquisition pa2 = plate1.getPlateAcquisition(0);
            assertNotNull(pa2);
            assertThrows(Exception.class, () -> plate2.getPlateAcquisition(1));

        } catch (Exception e) {
            e.printStackTrace();
            assertNotNull(null);
        }
    }

    @Test
    void TestMultipleRunsCreation(){
        AtomicReference<String> filePath = new AtomicReference<>("");
        assertDoesNotThrow(()-> {
            filePath.set(CreateMultipleRuns.build());
        } );

        try (IFormatReader reader = Utils.getNewReader(filePath.get())) {
            IMetadata omexmlMetadata = (IMetadata) reader.getMetadataStore();
            OMEXMLMetadataRoot r = (OMEXMLMetadataRoot) omexmlMetadata.getRoot();

            Plate plate1 = r.getPlate(0);
            assertNotNull(plate1);
            assertThrows(Exception.class, () -> r.getPlate(1));

            List<Well> well1List = plate1.copyWellList();
            assertEquals(2, well1List.size());
            well1List.forEach(well-> {
                if( (well.getRow().getValue() == CreateMultipleRuns.well1Row && well.getColumn().getValue() == CreateMultipleRuns.well1Column) ||
                        (well.getRow().getValue() == CreateMultipleRuns.well2Row && well.getColumn().getValue() == CreateMultipleRuns.well2Column)){
                    assertEquals(1,1);
                }else{
                    assertEquals(0,1);
                }
            });

            PlateAcquisition pa1 = plate1.getPlateAcquisition(0);
            PlateAcquisition pa2 = plate1.getPlateAcquisition(1);
            assertNotNull(pa1);
            assertNotNull(pa2);
            assertThrows(Exception.class, () -> plate1.getPlateAcquisition(2));

        } catch (Exception e) {
            e.printStackTrace();
            assertNotNull(null);
        }
    }

    @Test
    void TestMultipleRunsPlatesCreation(){
        AtomicReference<String> filePath = new AtomicReference<>("");
        assertDoesNotThrow(()-> {
            filePath.set(CreateMultipleRunsPlates.build());
        } );

        try (IFormatReader reader = Utils.getNewReader(filePath.get())) {
            IMetadata omexmlMetadata = (IMetadata) reader.getMetadataStore();
            OMEXMLMetadataRoot r = (OMEXMLMetadataRoot) omexmlMetadata.getRoot();

            Plate plate1 = r.getPlate(0);
            Plate plate2 = r.getPlate(1);
            assertNotNull(plate1);
            assertNotNull(plate2);
            assertThrows(Exception.class, () -> r.getPlate(2));

            List<Well> well1List = plate1.copyWellList();
            assertEquals(2, well1List.size());
            well1List.forEach(well-> {
                if( (well.getRow().getValue() == CreateMultipleRunsPlates.well1Row && well.getColumn().getValue() == CreateMultipleRunsPlates.well1Column) ||
                        (well.getRow().getValue() == CreateMultipleRunsPlates.well3Row && well.getColumn().getValue() == CreateMultipleRunsPlates.well3Column)){
                    assertEquals(1,1);
                }else{
                    assertEquals(0,1);
                }
            });

            List<Well> well2List = plate2.copyWellList();
            assertEquals(2, well2List.size());
            well2List.forEach(well-> {
                if( (well.getRow().getValue() == CreateMultipleRunsPlates.well2Row && well.getColumn().getValue() == CreateMultipleRunsPlates.well2Column) ||
                        (well.getRow().getValue() == CreateMultipleRunsPlates.well4Row && well.getColumn().getValue() == CreateMultipleRunsPlates.well4Column)){
                    assertEquals(1,1);
                }else{
                    assertEquals(0,1);
                }
            });

            PlateAcquisition pa11 = plate1.getPlateAcquisition(0);
            PlateAcquisition pa21 = plate1.getPlateAcquisition(1);
            assertNotNull(pa11);
            assertNotNull(pa21);
            assertThrows(Exception.class, () -> plate1.getPlateAcquisition(2));

            PlateAcquisition pa12 = plate2.getPlateAcquisition(0);
            PlateAcquisition pa22 = plate2.getPlateAcquisition(1);
            assertNotNull(pa12);
            assertNotNull(pa22);
            assertThrows(Exception.class, () -> plate2.getPlateAcquisition(2));

        } catch (Exception e) {
            e.printStackTrace();
            assertNotNull(null);
        }
    }

    @Test
    void TestPlateCreationFromFile(){
        AtomicReference<String> filePath = new AtomicReference<>("");
        assertDoesNotThrow(()-> {
            filePath.set(CreateCompanionFromFiles.build());
        } );

        try (IFormatReader reader = Utils.getNewReader(filePath.get())) {
            IMetadata omexmlMetadata = (IMetadata) reader.getMetadataStore();
            OMEXMLMetadataRoot r = (OMEXMLMetadataRoot) omexmlMetadata.getRoot();

            Plate plate1 = r.getPlate(0);
            Plate plate2 = r.getPlate(1);
            assertNotNull(plate1);
            assertNotNull(plate2);
            assertThrows(Exception.class, () -> r.getPlate(2));

            List<Well> well1List = plate1.copyWellList();
            assertEquals(2, well1List.size());
            well1List.forEach(well-> {
                if( (well.getRow().getValue() == 0 && well.getColumn().getValue() == 1) ||
                        (well.getRow().getValue() == 2 && well.getColumn().getValue() == 1)){
                    assertEquals(1,1);
                }else{
                    assertEquals(0,1);
                }
            });

            List<Well> well2List = plate2.copyWellList();
            assertEquals(1, well2List.size());
            well2List.forEach(well-> {
                if( (well.getRow().getValue() == 1 && well.getColumn().getValue() == 1)){
                    assertEquals(1,1);
                }else{
                    assertEquals(0,1);
                }
            });

            PlateAcquisition pa11 = plate1.getPlateAcquisition(0);
            PlateAcquisition pa21 = plate1.getPlateAcquisition(1);
            assertNotNull(pa11);
            assertNotNull(pa21);
            assertEquals("T1", pa11.getName());
            assertEquals("T2", pa21.getName());
            assertThrows(Exception.class, () -> plate1.getPlateAcquisition(2));

            PlateAcquisition pa12 = plate2.getPlateAcquisition(0);
            assertNotNull(pa12);
            assertEquals("T3", pa12.getName());
            assertThrows(Exception.class, () -> plate2.getPlateAcquisition(1));

        } catch (Exception e) {
            e.printStackTrace();
            assertNotNull(null);
        }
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
