package ch.epfl.biop.hcs.companion;


import ch.epfl.biop.IJLogger;
import java.io.File;

/**
 * Friendly class to handle the image planes i.e. field, channel, slice and frame,
 */
public class PlaneCompanion {
    private final int field;
    private final int c;
    private final int z;
    private final int t;
    private final File file;
    private final String screen;
  //  private final String screenPath;
    private final String plate;
    private final String run;
    private final String well;
    private int nPlanes = 1;

    /**
     * PlaneCompanion Constructor. This constructor is private as you need to use the Builder class
     * to generate the PlaneCompanion instance. {@link PlaneCompanion.Builder}
     *
     * @param file the image file
     * @param c the channel index
     * @param z the slice index
     * @param t the frame index
     * @param field the field index
     */
    private PlaneCompanion(File file, int c, int z, int t, int field, String screen, /*String screenPath,*/
                    String plate, String run, String well){
        this.field = field;
        this.c = c;
        this.z = z;
        this.t = t;
        this.file = file;
        this.screen = screen;
        this.plate = plate;
        this.run = run;
        this.well = well;
       // this.screenPath= screenPath;
    }

    /**
     * getters
     */
    public File getFile() {
        return this.file;
    }

    public int getC() {
        return this.c;
    }

    public int getT() {
        return this.t;
    }

    public int getZ() {
        return this.z;
    }

    public int getField() {
        return this.field;
    }

    public String getPlate() {
        return plate;
    }

    public String getScreen() {
        return screen;
    }

   /* public String getScreenPath() {
        return screenPath;
    }*/

    public String getRun() {
        return run;
    }

    public String getWell() {
        return well;
    }

    public int getPlaneCount() {
        return nPlanes;
    }

    /**
     * set the number of plane for the current image. Default: 1
     *
     * @param nPlanes
     * @return
     */
    protected void setPlaneCount(int nPlanes) {
        this.nPlanes = nPlanes;
    }

    /**
     * This Builder class handles creating {@link PlaneCompanion} objects for you
     * <p>
     * If you're curious about the Builder Pattern, you can read Joshua Bloch's excellent <a href="https://www.pearson.com/us/higher-education/program/Bloch-Effective-Java-3rd-Edition/PGM1763855.html">Effective Java Book</a>
     * <p>
     * Use
     * When creating a new PlateCompanion object, call the Builder, add all the options and then call the {@link PlaneCompanion.Builder#build()} method
     * <pre>
     * {@code
     * PlaneCompanion planeCompanion = new PlaneCompanion.Builder()
     * 									    .setFile( file )
     * 									    .setC( 1 )
     * 								        //  Other options here
     * 									    .build();
     * }
     * </pre>
     * Mandatory fields
     * <p>
     * <ul>
     * <li> file </li>
     * </ul>
     * <p>
     * Optional fields
     * <p>
     * <ul>
     * <li> field: default 0 </li>
     * <li> c: default 0 </li>
     * <li> z: default 0 </li>
     * <li> t: default 0 </li>
     * </ul>
     * <p>
     */
    public static class Builder {
        private int field = 0;
        private int c = 0;
        private int z = 0;
        private int t = 0;
        private String screen = "screen#0";
     //   private String screenPath = "";
        private String plate = "plate#0";
        private String run = "run#0";
        private String well = "A1";
        private File file = null;

        /**
         * channel index of the image. Default: 0
         *
         * @param c
         * @return
         */
        public Builder setC(int c) {
            this.c = c;
            return this;
        }

        /**
         * frame index of the image. Default: 0
         *
         * @param t
         * @return
         */
        public Builder setT(int t) {
            this.t = t;
            return this;
        }

        /**
         * slice index of the image. Default: 0
         *
         * @param z
         * @return
         */
        public Builder setZ(int z) {
            this.z = z;
            return this;
        }

        /**
         * field index of the image. Default: 0
         *
         * @param field
         * @return
         */
        public Builder setField(int field) {
            this.field = field;
            return this;
        }

        /**
         * image file. Default: null
         *
         * @param file
         * @return
         */
        public Builder setFile(File file) {
            this.file = file;
            return this;
        }

        /**
         * attached screen. Default: screen#0
         *
         * @param screenName
         * @return
         */
        public Builder setScreen(String screenName) {
            this.screen = screenName;
            return this;
        }

        /**
         * attached plate. Default: plate#0
         *
         * @param plateName
         * @return
         */
        public Builder setPlate(String plateName) {
            this.plate = plateName;
            return this;
        }

        /**
         * attached run. Default: run#0
         *
         * @param runName
         * @return
         */
        public Builder setRun(String runName) {
            this.run = runName;
            return this;
        }

        /**
         * attached well. Default: A1
         *
         * @param wellName
         * @return
         */
        public Builder setWell(String wellName) {
            this.well = wellName;
            return this;
        }

        /**
         * attached screenPath. Default: empty string
         *
         * @param screenPath
         * @return
         */
       /* public Builder setScreenPath(String screenPath) {
            this.screenPath = screenPath;
            return this;
        }*/


        /**
         * build the PlaneCompanion object based on user inputs
         *
         * @return
         */
        public PlaneCompanion build(){
            IJLogger.info("Creating new plane companion...");
            checkIntegrity();
            return new PlaneCompanion(this.file,
                    this.c,
                    this.z,
                    this.t,
                    this.field,
                    this.screen,
                 //   this.screenPath,
                    this.plate,
                    this.run,
                    this.well);
        }

        private void checkIntegrity(){
            if(this.c < 0){
                throw new RuntimeException("PlaneCompanion - Channel index should be >= 0");
            }
            if(this.t < 0){
                throw new RuntimeException("PlaneCompanion - Frame index should be >= 0");
            }
            if(this.z < 0){
                throw new RuntimeException("PlaneCompanion - Slice index should be >= 0");
            }
            if(this.field < 0){
                throw new RuntimeException("PlaneCompanion - Field index should be >= 0");
            }
        }
    }
}
