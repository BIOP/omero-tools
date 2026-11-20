package ch.epfl.biop.hcs.companion;

import ome.xml.model.Channel;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class CreateCompanionFromFilesWithTAndC {

    /**
     * Test to check if the parsing of the Operetta XML is correct
     * @param args Not used
     * @throws Exception If something goes wrong in the OME XML parsing
     */
    public static void main(String... args) throws Exception {
        build();
    }

    public static String build() throws  Exception{
        String screen = "myScreen#3";
        String plate1 = "myPlate#1";
        String run2 = "myRun#1";
        String well1 = "A2";
        String well2 = "B10";
        String screenPath = "D:\\Remy\\Github-projects\\omero-tools\\src\\main\\resources\\images";



        List<PlaneCompanion> planeCompanionList = new ArrayList<>();
        planeCompanionList.add(new PlaneCompanion.Builder()
                .setFile(new File(screenPath,"1a-8.tif"))
                .setScreen(screen)
                .setPlate(plate1)
                .setRun(run2)
                .setWell(well1)
                .setField(0)
                .setT(0)
                .build()
        );
        planeCompanionList.add(new PlaneCompanion.Builder()
                .setFile(new File(screenPath,"b2-8.tif"))
                .setScreen(screen)
                .setPlate(plate1)
                .setRun(run2)
                .setWell(well1)
                .setField(0)
                .setT(1)
                .build()
        );
        planeCompanionList.add(new PlaneCompanion.Builder()
                .setFile(new File(screenPath,"6b-8.tif"))
                .setScreen(screen)
                .setPlate(plate1)
                .setRun(run2)
                .setWell(well1)
                .setField(0)
                .setT(2)
                .build()
        );
        planeCompanionList.add(new PlaneCompanion.Builder()
                .setFile(new File(screenPath,"c2-8.tif"))
                .setScreen(screen)
                .setPlate(plate1)
                .setRun(run2)
                .setWell(well1)
                .setField(0)
                .setT(3)
                .build()
        );
        Channel channel1 = new Channel();
        channel1.setName("DAPI");
        planeCompanionList.add(new PlaneCompanion.Builder()
                .setFile(new File(screenPath,"sub/1b-8.tif"))
                .setScreen(screen)
                .setPlate(plate1)
                .setRun(run2)
                .setWell(well2)
                .setField(0)
                .setC(0)
                .addChannel(channel1)
                .build()
        );
        Channel channel2 = new Channel();
        channel2.setName("FITC");
        planeCompanionList.add(new PlaneCompanion.Builder()
                .setFile(new File(screenPath,"sub/b3-8.tif"))
                .setScreen(screen)
                .setPlate(plate1)
                .setRun(run2)
                .setWell(well2)
                .setField(0)
                .setC(1)
                .addChannel(channel2)
                .build()
        );
        Channel channel3 = new Channel();
        channel3.setName("CY3");
        planeCompanionList.add(new PlaneCompanion.Builder()
                .setFile(new File(screenPath,"sub/c3-8.tif"))
                .setScreen(screen)
                .setPlate(plate1)
                .setRun(run2)
                .setWell(well2)
                .setField(0)
                .addChannel(channel3)
                .setC(2)
                .build()
        );

        PlateGenerator.createCompanionFileFromImages(screenPath, planeCompanionList, WellPlateLayout.WELL_PLATE_96);

        return screenPath + File.separator + screen+".companion.ome";
    }

}
