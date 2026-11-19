/*-
 * #%L
 * Hold your horses
 * %%
 * Copyright (C) 2019 - 2026 BIOP
 * %%
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as
 * published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public
 * License along with this program.  If not, see
 * <http://www.gnu.org/licenses/gpl-3.0.html>.
 * #L%
 */
package ch.epfl.biop.hcs.companion;


import ch.epfl.biop.IJLogger;
import ome.units.quantity.Length;
import ome.units.quantity.Time;
import ome.xml.model.Channel;
import ome.xml.model.Image;
import ome.xml.model.ImagingEnvironment;
import ome.xml.model.Instrument;
import ome.xml.model.LightPath;
import ome.xml.model.LightSourceSettings;
import ome.xml.model.MapAnnotation;
import ome.xml.model.MapPair;
import ome.xml.model.ObjectiveSettings;
import ome.xml.model.Pixels;
import ome.xml.model.StageLabel;
import ome.xml.model.TagAnnotation;
import ome.xml.model.TiffData;
import ome.xml.model.UUID;
import ome.xml.model.enums.DimensionOrder;
import ome.xml.model.enums.PixelType;
import ome.xml.model.primitives.NonNegativeInteger;
import ome.xml.model.primitives.PositiveInteger;
import ome.xml.model.primitives.Timestamp;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Friendly class to handle the creation of an ome.model.Image,
 * used as referenced object in a companion.ome file
 */
public class ImageCompanion {
    private final String name;
    private final String screenPath;
    private final int id;
    private final Timestamp acquisitionDate;
    private final String description;
    private final Instrument instrument;
    private final ObjectiveSettings objectiveSettings;
    private final ImagingEnvironment imagingEnvironment;
    private final StageLabel stageLabel;
    private final LightSourceSettings lightSourceSettings;
    private final LightPath lightPath;
    private final int sizeX;
    private final int sizeY;
    private final int sizeZ;
    private final int sizeC;
    private final int sizeT;
    private final int samplesPerPixel;
    private final DimensionOrder dimensionOrder;
    private final PixelType pixelType;
    private final Length pixelSizeX;
    private final Length pixelSizeY;
    private final Length pixelSizeZ;
    private final Time timeIncrement;
    private final List<String> tags;
    private final Map<String, Map<String, String>> kvpsMapByNS;
    private final List<Channel> channels;
    private final Map<String, String> globalMetadata;
    private final List<PlaneCompanion> planeList;
    private final Boolean interleaved;
    private final Boolean bigEndian;
    private final PositiveInteger significantBits;


    /**
     * ImageCompanion Constructor. This constructor is private as you need to use the Builder class
     * to generate the ImageCompanion instance. {@link Builder}
     *
     * @param id                    unique identifier of the image
     * @param name                  name of the image that will be displayed on OMERO
     * @param screenPath                  path of the image relative to the companion.ome file
     * @param description           description of the images that will be displayed on OMERO
     * @param sizeX                 image width
     * @param sizeY                 image height
     * @param sizeZ                 stack size
     * @param sizeC                 nChannels
     * @param sizeT                 nTimepoints
     * @param dimensionOrder        The order of how XYCZT are saved for this image
     * @param pixelType             image bit depth
     * @param pixelSizeX            Physical size x
     * @param pixelSizeY            Physical size y
     * @param pixelSizeZ            Physical size z
     * @param samplesPerPixel       how many interleaved values exist for a pixel in a given channel
     * @param timeIncrement         Interval between frames
     * @param acquisitionDate       TimeStamp of the acquisition date
     * @param instrument            Linked instrument object
     * @param imagingEnvironment    Linked imagingEnvironment object
     * @param objectiveSettings     Linked objectiveSettings object
     * @param stageLabel            Linked stageLabel object
     * @param lightSourceSettings   Linked lightSourceSettings object
     * @param lightPath             Linked lightPath object
     * @param channels              list of Channel objects
     * @param globalMetadata        Any metadata to add under the image description
     * @param tags                  List of tags to link to the image on OMERO
     * @param kvpsMapByNS           Map of metadata to add on OMERO, in the specified namespace
     * @param planeList             List of all single planes to stack together
     */
    private ImageCompanion(int id,
                           String name,
                           String screenPath,
                           String description,
                           int sizeX,
                           int sizeY,
                           int sizeZ,
                           int sizeC,
                           int sizeT,
                           DimensionOrder dimensionOrder,
                           PixelType pixelType,
                           Length pixelSizeX,
                           Length pixelSizeY,
                           Length pixelSizeZ,
                           int samplesPerPixel,
                           Boolean bigEndian,
                           Boolean interleaved,
                           PositiveInteger significantBits,
                           Time timeIncrement,
                           Timestamp acquisitionDate,
                           Instrument instrument,
                           ImagingEnvironment imagingEnvironment,
                           ObjectiveSettings objectiveSettings,
                           StageLabel stageLabel,
                           LightSourceSettings lightSourceSettings,
                           LightPath lightPath,
                           List<Channel> channels,
                           Map<String, String> globalMetadata,
                           List<String> tags,
                           Map<String, Map<String, String>> kvpsMapByNS,
                           List<PlaneCompanion> planeList){

        this.id = id;
        this.name = name;
        this.screenPath = screenPath;
        this.description = description;
        this.sizeX = sizeX;
        this.sizeY = sizeY;
        this.sizeZ = sizeZ;
        this.sizeC = sizeC;
        this.sizeT = sizeT;
        this.dimensionOrder = dimensionOrder;
        this.pixelType = pixelType;
        this.pixelSizeX = pixelSizeX;
        this.pixelSizeY = pixelSizeY;
        this.pixelSizeZ = pixelSizeZ;
        this.samplesPerPixel = samplesPerPixel;
        this.bigEndian = bigEndian;
        this.interleaved = interleaved;
        this.significantBits = significantBits;
        this.timeIncrement = timeIncrement;
        this.acquisitionDate = acquisitionDate;
        this.instrument = instrument;
        this.imagingEnvironment = imagingEnvironment;
        this.objectiveSettings = objectiveSettings;
        this.stageLabel = stageLabel;
        this.lightSourceSettings = lightSourceSettings;
        this.lightPath = lightPath;
        this.tags = tags;
        this.kvpsMapByNS = kvpsMapByNS;
        this.globalMetadata = globalMetadata;
        this.channels = channels;
        this.planeList = planeList;
    }


    /**
     * Transform the current imageCompanion into an Image object,
     * compatible with a companion.ome file
     *
     * @return the Image object
     */
    protected Image createImage(){
        Image image = new Image();

        if(!this.name.isEmpty()) {
            image.setName(this.name);
        }

        // update id => necessary to have coherent indexing in the final companion.ome
        if(this.id >= 0){
            image.setID("Image:" + id);
        }

        // setup image description
        if(!this.description.isEmpty()) {
            image.setDescription(image.getDescription() == null || image.getDescription().isEmpty()  ? this.description : image.getDescription() + "\n" + this.description);
        }
        if(!this.globalMetadata.isEmpty()){
            StringBuilder metadata = new StringBuilder();
            for (String key: this.globalMetadata.keySet()){
                metadata.append("\n").append(key).append(": ").append(this.globalMetadata.get(key));
            }
            if(image.getDescription() == null || image.getDescription().isEmpty()) {
                image.setDescription(metadata.toString());
            } else {
                image.setDescription(image.getDescription() + "\n" + metadata);
            }
        }

        // setup hardware info
        if(this.acquisitionDate != null) {
            image.setAcquisitionDate(this.acquisitionDate);
        }
        if(this.objectiveSettings != null) {
            image.setObjectiveSettings(this.objectiveSettings);
        }
        if(this.imagingEnvironment != null) {
            image.setImagingEnvironment(this.imagingEnvironment);
        }
        if(this.stageLabel != null) {
            image.setStageLabel(this.stageLabel);
        }
        if(this.instrument != null) {
            image.linkInstrument(this.instrument);
        }

        // setup all pixel info
        Pixels pixels;
        if(image.getPixels() != null){
            pixels = image.getPixels();
        }else{
            pixels = new Pixels();
            image.setPixels(pixels);
        }

        // update id =>. necessary to have coherent indexing in the final companion.ome
        pixels.setID("Pixels:" + this.id);

        if(this.sizeX > 0){
            pixels.setSizeX(new PositiveInteger(this.sizeX));
        }
        if(this.sizeY > 0){
            pixels.setSizeY(new PositiveInteger(this.sizeY));
        }
        if(this.sizeZ > 0){
            pixels.setSizeZ(new PositiveInteger(this.sizeZ));
        }
        if(this.sizeC > 0){
            pixels.setSizeC(new PositiveInteger(this.sizeC));
        }
        if(this.sizeT > 0){
            pixels.setSizeT(new PositiveInteger(this.sizeT));
        }
        if(this.dimensionOrder != null){
            pixels.setDimensionOrder(this.dimensionOrder);
        }
        if(this.pixelType != null){
            pixels.setType(this.pixelType);
        }
        if(this.pixelSizeX != null){
            pixels.setPhysicalSizeX(this.pixelSizeX);
        }
        if(this.pixelSizeY != null){
            pixels.setPhysicalSizeY(this.pixelSizeY);
        }
        if(this.pixelSizeZ != null){
            pixels.setPhysicalSizeZ(this.pixelSizeZ);
        }
        if(this.timeIncrement != null){
            pixels.setTimeIncrement(this.timeIncrement);
        }
        if(this.interleaved != null){
            pixels.setInterleaved(this.interleaved);
        }
        if(this.bigEndian != null){
            pixels.setBigEndian(this.bigEndian);
        }
        if(this.significantBits != null){
            pixels.setSignificantBits(this.significantBits);
        }

        List<Channel> channelList;
        if(image.getPixels().sizeOfChannelList() > 0){
            channelList = image.getPixels().copyChannelList();
        }else{
            channelList = this.channels;
        }

        for(PlaneCompanion planeCompanion: this.planeList) {
            // Create <TiffData/> under <Pixels/>
            TiffData tiffData = new TiffData();
            tiffData.setFirstC(new NonNegativeInteger(planeCompanion.getC()));
            tiffData.setFirstT(new NonNegativeInteger(planeCompanion.getT()));
            tiffData.setFirstZ(new NonNegativeInteger(planeCompanion.getZ()));
            tiffData.setPlaneCount(new NonNegativeInteger(planeCompanion.getPlaneCount() / this.samplesPerPixel));

            // Create <UUID/> under <TiffData/>
            UUID uuid = new UUID();
            File imageFile = planeCompanion.getFile();
            if (this.screenPath.isEmpty()) {
                uuid.setFileName(imageFile.getName());
            } else {
                uuid.setFileName(imageFile.getAbsolutePath().replace(this.screenPath, "").replace("\\", "/"));
            }
            uuid.setValue("urn:uuid:" + java.util.UUID.randomUUID());
            tiffData.setUUID(uuid);

            // Put <TiffData/> under <Pixels/>
            pixels.addTiffData(tiffData);
        }

        // remove channels to not add them twice
        pixels.clearChannelList();

        // create channels
        for (int i = 0; i < channelList.size(); i++) {
            Channel channel = channelList.get(i);

            // update id => necessary to have coherent indexing in the final companion.ome
            channel.setID("Channel:" + this.id + ":" + i);

            if(this.samplesPerPixel > 0){
                channel.setSamplesPerPixel(new PositiveInteger(this.samplesPerPixel));
            }

            // Create <LightSourceSettings/> and link to <Channel/>
            if (this.lightSourceSettings != null) {
                channel.setLightSourceSettings(this.lightSourceSettings);
            }
            if (this.lightPath != null) {
                channel.setLightPath(this.lightPath);
            }
            pixels.addChannel(channel);
        }

         // Put <Pixels/> under <Image/>
        image.setPixels(pixels);

        return image;
    }


    /**
     * Transform the tags into a list of TagAnnotation objects,
     * compatible with a companion.ome file
     *
     * @return
     */
    protected List<TagAnnotation> createTagAnnotations(){
        // Create <TagAnnotations/> for tags
        List<TagAnnotation> tagAnnotationList = new ArrayList<>();
        int i = 0;
        for(String tag : this.tags) {
            TagAnnotation tagAnnotation = new TagAnnotation();
            tagAnnotation.setID("TagAnnotation:" + i++);
            tagAnnotation.setValue(tag);
            tagAnnotationList.add(tagAnnotation);
        }
        return tagAnnotationList;
    }


    /**
     * Transform the key-values into a list of MapAnnotation objects,
     * compatible with a companion.ome file
     *
     * @return
     */
    protected List<MapAnnotation> createMapAnnotations(){
        // Create <MapAnnotations/> for key-values
        List<MapAnnotation> mapAnnotationList = new ArrayList<>();
        int i = 0;
        for(String namespace : this.kvpsMapByNS.keySet()) {
            List<MapPair> kvp = new ArrayList<>();
            Map<String, String> kvpByNS = this.kvpsMapByNS.get(namespace);
            for(String kvpKey: kvpByNS.keySet()){
                kvp.add(new MapPair(kvpKey, kvpByNS.get(kvpKey)));
            }
            MapAnnotation mapAnnotation = new MapAnnotation();
            mapAnnotation.setID("MapAnnotation:" + i++);
            mapAnnotation.setNamespace(namespace);
            mapAnnotation.setValue(kvp);
            mapAnnotationList.add(mapAnnotation);
        }

        return mapAnnotationList;
    }



    /**
     * This Builder class handles creating {@link ImageCompanion} objects for you
     * <p>
     * If you're curious about the Builder Pattern, you can read Joshua Bloch's excellent <a href="https://www.pearson.com/us/higher-education/program/Bloch-Effective-Java-3rd-Edition/PGM1763855.html">Effective Java Book</a>
     * <p>
     * Use
     * When creating a new ImageCompanion object, call the Builder, add all the options and then call the {@link Builder#build()} method
     * <pre>
     * {@code
     * ImageCompanion imageCompanion = new ImageCompanion.Builder()
     * 									    .setName( name )
     * 									    .setSizeX( 512 )
     * 								        //  Other options here
     * 									    .build();
     * }
     * </pre>
     * Mandatory fields
     * <p>
     * <ul>
     * <li> name </li>
     * <li> sizeX </li>
     * <li> sizeY </li>
     * <li> dimensionOrder </li>
     * <li> pixelType </li>
     * <li> pixelSizeX </li>
     * <li> pixelSizeY </li>
     * <li> channels </li>
     * </ul>
     * <p>
     *
     */
    public static class Builder{
        private String name = "";
        private String screenPath = "";
        private Timestamp acquisitionDate = null;
        private String description = "";
        private Instrument instrument = null;
        private ObjectiveSettings objectiveSettings = null;
        private ImagingEnvironment imagingEnvironment = null;
        private LightSourceSettings lightSourceSettings = null;
        private LightPath lightPath = null;
        private StageLabel stageLabel = null;
        private int sizeX = 0;
        private int sizeY = 0;
        private int sizeZ = 0;
        private int sizeC = 0;
        private int sizeT = 0;
        private DimensionOrder dimensionOrder = null;
        private PixelType pixelType = null;
        private Length pixelSizeX = null;
        private Length pixelSizeY = null;
        private Length pixelSizeZ = null;
        private Time timeIncrement = null;
        private int samplesPerPixel = 0;
        private List<Channel> channels = new ArrayList<>();
        private List<Channel> channelList = new ArrayList<>();
        private Map<String, String> globalMetadata = new HashMap<>();
        private List<String> tags = new ArrayList<>();
        private Map<String, Map<String, String>> kvpsMapByNS = new HashMap<>();
        private int id = -1;
        private List<PlaneCompanion> planeList = new ArrayList<>();
        private boolean fromImage = true;
        private Boolean bigEndian = null;
        private Boolean interleaved = null;
        private PositiveInteger significantBits = null;

        /**
         * id of the image ; should be unique across the whole companion.ome file
         *
         * @param id
         * @return
         */
        public Builder setId(int id) {
            this.id = id;
            return this;
        }

        /**
         * name of the image that will be displayed on OMERO
         *
         * @param name
         * @return
         */
        public Builder setName(String name) {
            this.name = name;
            return this;
        }

        /**
         * Path to the companion.ome file. Default: empty string
         *
         * @param screenPath
         * @return
         */
        public Builder setScreenPath(String screenPath) {
            this.screenPath = screenPath;
            return this;
        }

        /**
         * Image width
         *
         * @param sizeX
         * @return
         */
        public Builder setSizeX(int sizeX) {
            this.sizeX = sizeX;
            return this;
        }

        /**
         * Image height
         *
         * @param sizeY
         * @return
         */
        public Builder setSizeY(int sizeY) {
            this.sizeY = sizeY;
            return this;
        }

        /**
         * Stack size. Default 1
         *
         * @param sizeZ
         * @return
         */
        public Builder setSizeZ(int sizeZ) {
            this.sizeZ = sizeZ;
            return this;
        }

        /**
         * Number of channels for the image. Default 1
         *
         * @param sizeC
         * @return
         */
        public Builder setSizeC(int sizeC) {
            this.sizeC = sizeC;
            return this;
        }

        /**
         * Number of frames. Default 1
         *
         * @param sizeT
         * @return
         */
        public Builder setSizeT(int sizeT) {
            this.sizeT = sizeT;
            return this;
        }

        /**
         * Description of the image that will be displayed on OMERO. Default: empty
         *
         * @param description
         * @return
         */
        public Builder setDescription(String description) {
            this.description = description;
            return this;
        }

        /**
         * instrument linked to the image. Default: null
         *
         * @param instrument
         * @return
         */
        public Builder setInstrument(Instrument instrument) {
            this.instrument = instrument;
            return this;
        }

        /**
         * acquisition date of the image. Default: null
         *
         * @param acquisitionDate
         * @return
         */
        public Builder setAcquisitionDate(Timestamp acquisitionDate) {
            this.acquisitionDate = acquisitionDate;
            return this;
        }

        /**
         * objectiveSettings linked to the image. Default: null
         *
         * @param objectiveSettings
         * @return
         */
        public Builder setObjectiveSettings(ObjectiveSettings objectiveSettings) {
            this.objectiveSettings = objectiveSettings;
            return this;
        }

        /**
         * imagingEnvironment linked to the image. Default: null
         *
         * @param imagingEnvironment
         * @return
         */
        public Builder setImagingEnvironment(ImagingEnvironment imagingEnvironment) {
            this.imagingEnvironment = imagingEnvironment;
            return this;
        }

        /**
         * stageLabel linked to the image. Default: null
         *
         * @param stageLabel
         * @return
         */
        public Builder setStageLabel(StageLabel stageLabel) {
            this.stageLabel = stageLabel;
            return this;
        }

        /**
         * lightPath linked to the image. Default: null
         *
         * @param lightPath
         * @return
         */
        public Builder setLightPath(LightPath lightPath) {
            this.lightPath = lightPath;
            return this;
        }

        /**
         * lightPath linked to the image. Default: null
         *
         * @param lightSourceSettings
         * @return
         */
        public Builder setLightSourceSettings(LightSourceSettings lightSourceSettings) {
            this.lightSourceSettings = lightSourceSettings;
            return this;
        }

        /**
         * Bit-depth of the image (i.e. 8-bit, 16-bit, etc)
         *
         * @param pixelType
         * @return
         */
        public Builder setPixelType(PixelType pixelType) {
            this.pixelType = pixelType;
            return this;
        }

        /**
         * how many interleaved values exist for a pixel in a given channel
         *
         * @param samplesPerPixel
         * @return
         */
        public Builder setSamplesPerPixel(int samplesPerPixel) {
            this.samplesPerPixel = samplesPerPixel;
            return this;
        }

        /**
         * The order of how XYCZT are saved for this image
         *
         * @param dimensionOrder
         * @return
         */
        public Builder setDimensionOrder(DimensionOrder dimensionOrder) {
            this.dimensionOrder = dimensionOrder;
            return this;
        }

        /**
         * Physical size x
         *
         * @param pixelSizeX
         * @return
         */
        public Builder setPixelSizeX(Length pixelSizeX) {
            this.pixelSizeX = pixelSizeX;
            return this;
        }

        /**
         * Physical size y
         *
         * @param pixelSizeY
         * @return
         */
        public Builder setPixelSizeY(Length pixelSizeY) {
            this.pixelSizeY = pixelSizeY;
            return this;
        }

        /**
         * Physical size z. Default: null
         *
         * @param pixelSizeZ
         * @return
         */
        public Builder setPixelSizeZ(Length pixelSizeZ) {
            this.pixelSizeZ = pixelSizeZ;
            return this;
        }

        /**
         * Time interval between two frames. Default: null
         *
         * @param timeIncrement
         * @return
         */
        public Builder setTimeIncrement(Time timeIncrement) {
            this.timeIncrement = timeIncrement;
            return this;
        }

        /**
         * Pixel endianness.
         * This is true if the pixels data was written in BigEndian order
         * Default: null
         *
         * @param bigEndian
         * @return
         */
        public Builder setBigEndian(boolean bigEndian) {
            this.bigEndian = bigEndian;
            return this;
        }

        /**
         * How the channels are arranged within the data block:
         * true if channels are stored RGBRGBRGB...;
         * false if channels are stored RRR...GGG...BBB...
         * Default: null
         *
         * @param interleaved
         * @return
         */
        public Builder setInterleaved(Boolean interleaved) {
            this.interleaved = interleaved;
            return this;
        }

        /**
         * How many bits are encoded in the image dynamic range. Default: null
         *
         * @param significantBits
         * @return
         */
        public Builder setSignificantBits(PositiveInteger significantBits) {
            this.significantBits = significantBits;
            return this;
        }

        /**
         * ome.model.Image object representing the image file. Default: null
         *
         * @param image
         * @return
         */
        public Builder fromImage(Image image){
            this.fromImage = true;
            this.name = image.getName();
            this.stageLabel = image.getStageLabel();
            this.instrument = image.getLinkedInstrument();
            this.imagingEnvironment = image.getImagingEnvironment();
            this.description = image.getDescription();
            this.acquisitionDate = image.getAcquisitionDate();
            this.objectiveSettings = image.getObjectiveSettings();
            Pixels pixels = image.getPixels();
            this.sizeX = pixels.getSizeX().getValue();
            this.sizeY = pixels.getSizeY().getValue();
            this.sizeZ = pixels.getSizeZ().getValue();
            this.sizeT = pixels.getSizeT().getValue();
            this.sizeC = pixels.getSizeC().getValue();
            this.pixelType = pixels.getType();
            this.pixelSizeX = pixels.getPhysicalSizeX();
            this.pixelSizeY = pixels.getPhysicalSizeY();
            this.pixelSizeZ = pixels.getPhysicalSizeZ();
            this.timeIncrement = pixels.getTimeIncrement();
            this.dimensionOrder = pixels.getDimensionOrder();
            this.channelList = pixels.copyChannelList();
            this.samplesPerPixel = this.channelList.isEmpty() ? 1 : pixels.getChannel(0).getSamplesPerPixel().getValue();
            this.bigEndian = pixels.getBigEndian();
            this.interleaved = pixels.getInterleaved();
            this.significantBits = pixels.getSignificantBits();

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
         * add a new plane to the image
         *
         * @param planeCompanion
         * @return
         */
        public Builder addPlane(PlaneCompanion planeCompanion){
            this.planeList.add(planeCompanion);
            return this;
        }

        /**
         * add multiple new planes to the image
         *
         * @param planeCompanionList
         * @return
         */
        public Builder addPlanes(List<PlaneCompanion> planeCompanionList){
            this.planeList.addAll(planeCompanionList);
            return this;
        }

        /**
         * adds all metadata read from image metadata to the image description, displayed on OMERO
         *
         * @param globalMetadata
         * @return
         */
        public Builder addGlobalMetadata(Map<String, String> globalMetadata){
            this.globalMetadata.putAll(globalMetadata);
            return this;
        }

        /**
         * adds specific metadata to the image description, displayed on OMERO
         *
         * @param key
         * @param value
         * @return
         */
        public Builder addGlobalMetadata(String key, String value){
            this.globalMetadata.put(key, value);
            return this;
        }

        /**
         * Link a tag to the image on OMERO
         *
         * @param tag
         */
        public void addTag(String tag) {
            this.tags.add(tag);
        }

        /**
         * Link tags to the image on OMERO
         *
         * @param tags
         */
        public void addTags(List<String> tags) {
            this.tags.addAll(tags);
        }

        /**
         * Link key-value pairs to the image on OMERO, in a specific namespace.
         * Default namespace if null: openmicroscopy.org/omero/client/mapAnnotation
         *
         * @param kvps
         * @param namespace
         */
        public void addKVPs(Map<String, String> kvps, String namespace) {
            if(namespace == null) {
                namespace = "openmicroscopy.org/omero/client/mapAnnotation";
            }
            if (this.kvpsMapByNS.containsKey(namespace)) {
                Map<String, String> kvp = this.kvpsMapByNS.get(namespace);
                kvp.putAll(kvps);
                this.kvpsMapByNS.put(namespace, kvp);
            }else{
                this.kvpsMapByNS.put(namespace, kvps);
            }
        }

        /**
         * Link one key-value pair to the image on OMERO, in a specific namespace.
         * Default namespace if null: openmicroscopy.org/omero/client/mapAnnotation
         *
         * @param key
         * @param value
         * @param namespace
         */
        public void addKVP(String key, String value, String namespace) {
            Map<String, String> kvp;
            if(namespace == null) {
                namespace = "openmicroscopy.org/omero/client/mapAnnotation";
            }
            if (this.kvpsMapByNS.containsKey(namespace)) {
                kvp = this.kvpsMapByNS.get(namespace);
            }else{
                kvp = new HashMap<>();
            }
            kvp.put(key, value);
            this.kvpsMapByNS.put(namespace, kvp);
        }

        /**
         * build the ImageCompanion object based on user inputs
         *
         * @return
         */
        public ImageCompanion build(){
            IJLogger.info("Creating new image companion...");

            // if no channel is added by the user, take the channels from the Image object
            if(this.channels.isEmpty()){
                this.channels = this.channelList;
            }

            // replace missing fields by their default values, when possible
            if(this.sizeZ == 0){
                this.sizeZ = 1;
            }
            if(this.sizeC == 0){
                if(this.channels.isEmpty()) {
                    this.sizeC = 1;
                }else{
                    IJLogger.warn("Image Companion", "The sizeC for the image is not provided ; use "+this.channels.size()+" instead");
                    this.sizeC = this.channels.size();
                }
            }
            if(this.sizeT == 0){
                this.sizeT = 1;
            }

            checkIntegrity();

            return new ImageCompanion(this.id,
                    this.name,
                    this.screenPath,
                    this.description,
                    this.sizeX,
                    this.sizeY,
                    this.sizeZ,
                    this.sizeC,
                    this.sizeT,
                    this.dimensionOrder,
                    this.pixelType,
                    this.pixelSizeX,
                    this.pixelSizeY,
                    this.pixelSizeZ,
                    this.samplesPerPixel,
                    this.bigEndian,
                    this.interleaved,
                    this.significantBits,
                    this.timeIncrement,
                    this.acquisitionDate,
                    this.instrument,
                    this.imagingEnvironment,
                    this.objectiveSettings,
                    this.stageLabel,
                    this.lightSourceSettings,
                    this.lightPath,
                    this.channels,
                    this.globalMetadata,
                    this.tags,
                    this.kvpsMapByNS,
                    this.planeList
            );
        }

        private void checkIntegrity(){
            if(!this.fromImage) {
                if (this.name.isEmpty()) {
                    throw new RuntimeException("No name is given to the image. Please add .setName() to the builder");
                }
                if (this.pixelSizeX == null) {
                    throw new RuntimeException("Pixel size in X is no provided for the image. Please add .setPixelSizeX() to the builder");
                }
                if (this.pixelSizeY == null) {
                    throw new RuntimeException("Pixel size in Y is no provided for the image. Please add .setPixelSizeY() to the builder");
                }
                if (this.pixelSizeZ == null && this.sizeZ > 1) {
                    throw new RuntimeException("Pixel size in Z is no provided for the image. Please add .setPixelSizeZ() to the builder");
                }
                if (this.timeIncrement == null && this.sizeT > 1) {
                    throw new RuntimeException("TimeIncrement is no provided for the image. Please add .setTimeIncrement() to the builder");
                }
                if (this.pixelType == null) {
                    throw new RuntimeException("PixelType is no provided for the image. Please add .setPixelType() to the builder");
                }
                if (this.dimensionOrder == null) {
                    throw new RuntimeException("DimensionOrder is no provided for the image. Please add .setDimensionOrder() to the builder");
                }
                if (this.sizeX < 1) {
                    throw new RuntimeException("Image width is no provided for the image. Please add .setSizeX() to the builder");
                }
                if (this.sizeY < 1) {
                    throw new RuntimeException("Image height is no provided for the image. Please add .setSizeY() to the builder");
                }
                if (this.channels.isEmpty()) {
                    throw new RuntimeException("No channels are no provided for the image. Please give least one channel by adding .addChannel() or .addChannels() to the builder");
                }
                if (this.instrument == null && this.objectiveSettings != null) {
                    throw new RuntimeException("ObjectiveSettings are provided without any instrument. You also need to set the instrument");
                }
                if (this.instrument == null && this.lightSourceSettings != null) {
                    throw new RuntimeException("LightSourceSettings are provided without any instrument. You also need to set the instrument");
                }
                if (this.instrument == null && this.imagingEnvironment != null) {
                    throw new RuntimeException("ImagingEnvironment are provided without any instrument. You also need to set the instrument");
                }
                if (this.instrument == null && this.lightPath != null) {
                    throw new RuntimeException("LightPath are provided without any instrument. You also need to set the instrument");
                }
                if (this.instrument == null && this.stageLabel != null) {
                    throw new RuntimeException("StageLabel are provided without any instrument. You also need to set the instrument");
                }
            }
            if(this.planeList.isEmpty()){
                throw new RuntimeException("There is no plane to add in the xml. Please add at least one image plane by using .addPlane() in the builder");
            }
        }
    }
}
