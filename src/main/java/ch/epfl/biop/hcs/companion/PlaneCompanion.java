package ch.epfl.biop.hcs.companion;


import ch.epfl.biop.IJLogger;
import ome.units.quantity.Length;
import ome.units.quantity.Time;
import ome.xml.model.Channel;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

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
    private final List<Channel> channels;
    private final String plate;
    private final String run;
    private final String well;
    private final Time exposure;
    private final Length positionX, positionY, positionZ;
    private int nPlanes = 1;
    private int sizeT = 1;
    private int sizeZ = 1;
    private int sizeC = 1;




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
    private PlaneCompanion(File file, int c, int z, int t, int field, String screen,
                    String plate, String run, String well, List<Channel> channels, Time exposure,
                           Length positionX, Length positionY, Length positionZ){
        this.field = field;
        this.c = c;
        this.z = z;
        this.t = t;
        this.file = file;
        this.screen = screen;
        this.plate = plate;
        this.run = run;
        this.well = well;
        this.channels = channels;
        this.exposure = exposure;
        this.positionX = positionX;
        this.positionY = positionY;
        this.positionZ = positionZ;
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
        return this.plate;
    }

    public String getScreen() {
        return this.screen;
    }

    public String getRun() {
        return this.run;
    }

    public String getWell() {
        return this.well;
    }

    public int getPlaneCount() {
        return this.nPlanes;
    }

    public List<Channel> getChannels() {
        return this.channels;
    }

    public int getSizeT() {
        return this.sizeT;
    }

    public int getSizeZ() {
        return this.sizeZ;
    }

    public Time getExposure() {
        return exposure;
    }

    public Length getPositionX() {
        return positionX;
    }

    public Length getPositionY() {
        return positionY;
    }

    public Length getPositionZ() {
        return positionZ;
    }

    /**
     * set the plane count
     * the planeCount counts all planes (i.e. 3 planes for RGB image), and doesn't take into account
     * the samplePerPixel
     *
     * @return
     */
    private void setPlaneCount() {
        this.nPlanes = this.sizeT * this.sizeZ * this.sizeC;
    }

    /**
     *  Number of frames. Default 1
     *
     * @param sizeT
     * @return
     */
    protected void setSizeT(int sizeT) {
        this.sizeT = sizeT;
        setPlaneCount();
    }

    /**
     *  Number of slices. Default 1
     *
     * @param sizeZ
     * @return
     */
    protected void setSizeZ(int sizeZ) {
        this.sizeZ = sizeZ;
        setPlaneCount();
    }

    /**
     *  Number of channels. Default 1
     *
     * @param sizeC
     * @return
     */
    protected void setSizeC(int sizeC) {
        this.sizeC = sizeC;
        setPlaneCount();
    }

    /**
     * add one channel to the plane
     *
     * @param channel
     * @return
     */
    protected void addChannel(Channel channel){
        this.channels.add(channel);
        setPlaneCount();
    }


    /**
     * add multiple channels to the plane
     *
     * @param channels
     * @return
     */
    protected void addChannels(List<Channel> channels){
        this.channels.addAll(channels);
        setPlaneCount();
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
        private Time exposure = null;
        private String screen = "screen#0";
        private String plate = "plate#0";
        private String run = "run#0";
        private String well = "A1";
        private File file = null;
        private Length positionX, positionY, positionZ = null;

        private final List<Channel> channels = new ArrayList<>();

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
         * channel exposureTime Default: null
         *
         * @param exposure
         * @return
         */
        public Builder setExposureTime(Time exposure) {
            this.exposure = exposure;
            return this;
        }

        /**
         * X position of the plane in the well Default: null
         *
         * @param positionX
         * @return
         */
        public Builder setPositionX(Length positionX) {
            this.positionX = positionX;
            return this;
        }

        /**
         * Y position of the plane in the well Default: null
         *
         * @param positionY
         * @return
         */
        public Builder setPositionY(Length positionY) {
            this.positionY = positionY;
            return this;
        }

        /**
         * Z position of the plane in the well Default: null
         *
         * @param positionZ
         * @return
         */
        public Builder setPositionZ(Length positionZ) {
            this.positionZ = positionZ;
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
         * add one channel to the image
         *
         * @param channel
         * @return
         */
        public Builder addChannel(Channel channel){
            this.channels.add(channel);
            return this;
        }


        /**
         * add multiple channels to the image
         *
         * @param channels
         * @return
         */
        public Builder addChannels(List<Channel> channels){
            this.channels.addAll(channels);
            return this;
        }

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
                    this.plate,
                    this.run,
                    this.well,
                    this.channels,
                    this.exposure,
                    this.positionX,
                    this.positionY,
                    this.positionZ);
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
