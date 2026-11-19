package ch.epfl.biop.hcs.companion;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class CreateCompanionFromFilesWithTAndZ {

    /**
     * Test to check if the parsing of the Operetta XML is correct
     * @param args Not used
     * @throws Exception If something goes wrong in the OME XML parsing
     */
    public static void main(String... args) throws Exception {
        build();
    }

    public static String build() throws  Exception{
        String screen = "myScreen#2";
        String plate1 = "myPlate#1";
        String run2 = "myRun#1";
        String well1 = "A2";
        String well2 = "B10";
        String screenPath = "D:\\Remy\\Github-projects\\omero-tools\\src\\main\\resources\\images";

        List<PlaneCompanion> planeCompanionList = new ArrayList<>();
        planeCompanionList.add(new PlaneCompanion.Builder()
                .setFile(new File(screenPath,"1a.tif"))
                .setScreen(screen)
                .setPlate(plate1)
                .setRun(run2)
                .setWell(well1)
           //     .setScreenPath(screenPath)
                .setField(0)
                .setT(0)
                .build()
        );
        planeCompanionList.add(new PlaneCompanion.Builder()
                .setFile(new File(screenPath,"b2.tif"))
                .setScreen(screen)
                .setPlate(plate1)
                .setRun(run2)
                .setWell(well1)
           //     .setScreenPath(screenPath)
                .setField(0)
                .setT(1)
                .build()
        );
        planeCompanionList.add(new PlaneCompanion.Builder()
                .setFile(new File(screenPath,"6b.tif"))
                .setScreen(screen)
                .setPlate(plate1)
                .setRun(run2)
                .setWell(well1)
           //     .setScreenPath(screenPath)
                .setField(0)
                .setT(2)
                .build()
        );
        planeCompanionList.add(new PlaneCompanion.Builder()
                .setFile(new File(screenPath,"c2.tif"))
                .setScreen(screen)
                .setPlate(plate1)
                .setRun(run2)
                .setWell(well1)
             //   .setScreenPath(screenPath)
                .setField(0)
                .setT(3)
                .build()
        );

        planeCompanionList.add(new PlaneCompanion.Builder()
                .setFile(new File(screenPath,"sub/1b.tif"))
                .setScreen(screen)
                .setPlate(plate1)
                .setRun(run2)
                .setWell(well2)
           //     .setScreenPath(screenPath)
                .setField(0)
                .setZ(0)
                .build()
        );
        planeCompanionList.add(new PlaneCompanion.Builder()
                .setFile(new File(screenPath,"sub/b3.tif"))
                .setScreen(screen)
                .setPlate(plate1)
                .setRun(run2)
                .setWell(well2)
            //    .setScreenPath(screenPath)
                .setField(0)
                .setZ(1)
                .build()
        );
        planeCompanionList.add(new PlaneCompanion.Builder()
                .setFile(new File(screenPath,"sub/c3.tif"))
                .setScreen(screen)
                .setPlate(plate1)
                .setRun(run2)
                .setWell(well2)
         //       .setScreenPath(screenPath)
                .setField(0)
                .setZ(2)
                .build()
        );

        PlateGenerator.createCompanionFileFromImages(screenPath, planeCompanionList, WellPlateLayout.WELL_PLATE_96);

        return screenPath + File.separator + screen+".companion.ome";
    }

}
