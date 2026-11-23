package ch.epfl.biop.hcs.companion;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class CreateCompanionFromFiles {

    /**
     * Test to check if the parsing of the Operetta XML is correct
     * @param args Not used
     * @throws Exception If something goes wrong in the OME XML parsing
     */
    public static void main(String... args) throws Exception {
        build();
    }

    public static List<String> build() throws  Exception{
        /*
         * DO NOT MODIFY THE VARIABLES ; THEY ARE USED IN THE TEST
         */
        String screen = "myScreen#1";
        String plate1 = "myPlate#1";
        String plate2 = "myPlate#2";
        String run1 = "myRun#1";
        String run2 = "myRun#2";
        String screenPath = "D:\\Remy\\Github-projects\\omero-tools\\src\\main\\resources\\images";

        List<PlaneCompanion> planeCompanionList = new ArrayList<>();
        planeCompanionList.add(new PlaneCompanion.Builder()
                .setFile(new File(screenPath,"1a.tif"))
                .setScreen(screen)
                .setPlate(plate1)
                .setRun(run1)
                .setWell("A2")
                .build()
        );
        planeCompanionList.add(new PlaneCompanion.Builder()
                .setFile(new File(screenPath,"b2.tif"))
                .setScreen(screen)
                .setPlate(plate1)
                .setRun(run2)
                .setWell("B2")
                .build()
        );
        planeCompanionList.add(new PlaneCompanion.Builder()
                .setFile(new File(screenPath,"c2.tif"))
                .setScreen(screen)
                .setPlate(plate2)
                .setRun(run1)
                .setWell("C2")
                .build()
        );

        return PlateGenerator.createCompanionFileFromImages(screenPath, planeCompanionList, WellPlateLayout.WELL_PLATE_96);
    }

}
