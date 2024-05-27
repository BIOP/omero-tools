package ch.epfl.biop.omero.hcs;

/*
 * #%L
 * BSD implementations of Bio-Formats readers and writers
 * %%
 * Copyright (C) 2005 - 2015 Open Microscopy Environment:
 *   - Board of Regents of the University of Wisconsin-Madison
 *   - Glencoe Software, Inc.
 *   - University of Dundee
 * %%
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice,
 *    this list of conditions and the following disclaimer.
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
 * AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDERS OR CONTRIBUTORS BE
 * LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR
 * CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF
 * SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS
 * INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN
 * CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE)
 * ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE
 * POSSIBILITY OF SUCH DAMAGE.
 * #L%
 *
 * @author Chris Allan <callan at blackcat dot ca>
 *
 * Code modified and adapted from
 * Original code here : https://github.com/ome/bioformats/blob/master/components/formats-bsd/test/loci/formats/utests/SPWModelMock.java
 *
 * * = AUTHOR INFORMATION =
 * Code written by Rémy Dornier, EPFL - SV -PTECH - BIOP
 * 13.01.2023
 *
 * = COPYRIGHT =
 * © All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, BioImaging And Optics Platform (BIOP), 2023
 *
 * Licensed under the BSD-3-Clause License:
 * Redistribution and use in source and binary forms, with or without modification, are permitted provided
 * that the following conditions are met:
 *      1. Redistributions of source code must retain the above copyright notice,
 *          this list of conditions and the following disclaimer.
 *      2. Redistributions in binary form must reproduce the above copyright notice,
 *          this list of conditions and the following disclaimer
 *          in the documentation and/or other materials provided with the distribution.
 *      3. Neither the name of the copyright holder nor the names of its contributors
 *          may be used to endorse or promote products
 *          derived from this software without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
 * AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDERS OR CONTRIBUTORS BE
 * LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR
 * CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF
 * SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS
 * INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN
 * CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE)
 * ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE
 * POSSIBILITY OF SUCH DAMAGE.
 *
 * Ressources :
 * - https://www.openmicroscopy.org/Schemas/Documentation/Generated/OME-2016-06/ome_xsd.html#BinaryFile
 * - https://www.javatpoint.com/how-to-read-xml-file-in-java
 * - https://stackoverflow.com/questions/11560173/how-can-i-read-xml-attributes-using-java
 */


import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Result;
import javax.xml.transform.Source;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import ome.units.UNITS;
import ome.units.quantity.Power;
import ome.xml.model.Arc;
import ome.xml.model.CommentAnnotation;
import ome.xml.model.Detector;
import ome.xml.model.Dichroic;
import ome.xml.model.Filament;
import ome.xml.model.Filter;
import ome.xml.model.FilterSet;
import ome.xml.model.Instrument;
import ome.xml.model.Laser;
import ome.xml.model.LightEmittingDiode;
import ome.xml.model.LightPath;
import ome.xml.model.LightSourceSettings;
import ome.xml.model.MapAnnotation;
import ome.xml.model.MapPair;
import ome.xml.model.Objective;
import ome.xml.model.ObjectiveSettings;
import ome.xml.model.PlateAcquisition;
import ome.xml.model.TagAnnotation;
import ome.xml.model.TiffData;
import ome.xml.model.UUID;
import ome.xml.model.enums.ArcType;
import ome.xml.model.enums.FilamentType;
import ome.xml.model.enums.FilterType;
import ome.xml.model.enums.LaserType;
import ome.xml.model.primitives.Timestamp;
import org.joda.time.DateTime;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import ome.xml.model.Channel;
import ome.xml.model.Image;
import ome.xml.model.OME;
import ome.xml.model.Pixels;
import ome.xml.model.Plate;
import ome.xml.model.StructuredAnnotations;
import ome.xml.model.Well;
import ome.xml.model.WellSample;
import ome.xml.model.enums.NamingConvention;
import ome.xml.model.enums.PixelType;
import ome.xml.model.primitives.NonNegativeInteger;
import ome.xml.model.primitives.PositiveInteger;

/**
 * The purpose of this class is to generate a .companion.ome file to create an OMERO plate object,
 * with ONLY one image per well. This .companion.ome file can be directly uploaded on OMERO via
 * OMERO.insight software, with screen import option.
 *
 * To make the script run
 *  1. Create a parent folder
 *  2. Add all your images inside the parent (max. 96 because 1 image per well)
 *  3. Each image must be .tif or .tiff images
 *  4. Each image must have the same characteristics (XYCZT)
 *  5. Each image have to be formatted like : Z00_name with :
 *      - Z : row of well position (A->H)
 *      - 00 : column of the well position (01->12)
 *      - name : whatever name you want
 *      - Do NOT FORGET the "_" between well position and name
 *  6. You can add an XML file in the parent folder as well and parse it to get key-values
 *      => BE CAREFUL : You need to modify {@link XMLParser} class according to the structure of the .xml file.
 */
public class CompanionFileGenerator {

    /** Path to images */
    private static final String parentFolder = "src/main/resources/Images";

    /** Path to plate map xml file */
    private static final String xmlExamplePath = "src/main/resources/xmlExample.xml";

    /** name of the file */
    private static  final String xmlName = "Test_Experiment";

    /** Annotations declaration & namespace */
    private static final String GENERAL_MAPANNOTATION_NAMESPACE = "openmicroscopy.org/omero/client/mapAnnotation";
    private StructuredAnnotations annotations;
    private static final List<MapPair> globalKeyValues = new ArrayList<MapPair>(){{
        add(new MapPair("globalKey1", "val1"));
        add(new MapPair("globalKey2", "val2"));
    }};

    private static Map<String, List<MapPair>> keyValuesPerWell = new HashMap<String, List<MapPair>>(){{
        put("A3",new ArrayList<MapPair>(){{
            add(new MapPair("wellA3Key1", "val1"));
            add(new MapPair("wellA3Key2", "val2"));
        }});
        put("C1",new ArrayList<MapPair>(){{
            add(new MapPair("wellC1Key1", "val1"));
            add(new MapPair("wellC1Key2", "val2"));
        }});
        put("E11",new ArrayList<MapPair>(){{
            add(new MapPair("wellE11Key1", "val1"));
            add(new MapPair("wellE11Key2", "val2"));
        }});
    }};

    private static final String tagValue = "tag0";

    /** Plate details and conventions */
    private static final String PLATE_ID = "Plate:0";
    private static final String PLATE_NAME = "Experiment:0";
    private static final String PLATE_ACQUISITION_ID_1 = "PlateAcquisition:0";
    private static final String PLATE_ACQUISITION_NAME_1 = "TimePoint:0";
    private static final String PLATE_ACQUISITION_ID_2 = "PlateAcquisition:1";
    private static final String PLATE_ACQUISITION_NAME_2 = "TimePoint:1";
    private static final PositiveInteger WELL_ROWS = new PositiveInteger(8);
    private static final PositiveInteger WELL_COLS = new PositiveInteger(12);
    private static final NamingConvention WELL_ROW = NamingConvention.LETTER;
    private static final NamingConvention WELL_COL = NamingConvention.NUMBER;

    /** Instrument details and conventions */
    private static final String INSTRUMENT_ID = "Instrument:0";
    private static final String DETECTOR_ID = "Detector:0";
    private static final String LIGHTSOURCE_LASER_ID = "LightSource:0";
    private static final String LIGHTSOURCE_PUMP_ID = "LightSource:1";
    private static final String LIGHTSOURCE_ARC_ID = "LightSource:2";
    private static final String LIGHTSOURCE_FILAMENT_ID = "LightSource:3";
    private static final String LIGHTSOURCE_LED_ID = "LightSource:4";
    private static final String DICHROIC_ID = "Dichroic:0";
    private static final String FILTERSET_ID = "FilterSet:0";
    private static final String EM_FILTER_ID = "Filter:0";
    private static final String EX_FILTER_ID = "Filter:1";
    private static final String OBJECTIVE_ID = "Objective:0";
    private static final String OTF_ID = "OTF:0";
    private static final String DETECTOR_MODEL = "ReallySensitive!";
    private static final String LIGHTSOURCE_LASER_MODEL = "ReallyBrightLaser!";
    private static final String LIGHTSOURCE_PUMP_MODEL = "ReallyBrightPump!";
    private static final String LIGHTSOURCE_ARC_MODEL = "ReallyBrightArc!";
    private static final String LIGHTSOURCE_FILAMENT_MODEL = "ReallyBrightFilament!";
    private static final String LIGHTSOURCE_LED_MODEL = "ReallyBrightLED!";
    private static final String OBJECTIVE_MODEL = "ReallyClear!";
    private static final String DICHROIC_SN = "0123456789";
    private static final String FILTERSET_LOT = "RandomLot";
    private static final FilterType EM_FILTER_TYPE = FilterType.LONGPASS;
    private static final FilterType EX_FILTER_TYPE = FilterType.NEUTRALDENSITY;
    private static final PixelType OTF_PIXELTYPE = PixelType.FLOAT;
    private static final Double LIGHTSOURCE_LASER_POWER = 1000.0;
    private static final Double LIGHTSOURCE_PUMP_POWER = 100.0;
    private static final Double LIGHTSOURCE_ARC_POWER = 500.0;
    private static final Double LIGHTSOURCE_FILAMENT_POWER = 200.0;
    private static final Double LIGHTSOURCE_LED_POWER = 10.0;
    private static final LaserType LASER_TYPE = LaserType.DYE;
    private static final ArcType ARC_TYPE = ArcType.HGXE;
    private static final FilamentType FILAMENT_TYPE = FilamentType.HALOGEN;

    /** OME-XML Metadata */
    private OME ome;

    /** XML namespace. */
    private static final String XML_NS = "http://www.openmicroscopy.org/Schemas/OME/2010-06";

    /** XSI namespace. */
    private static final String XSI_NS = "http://www.w3.org/2001/XMLSchema-instance";

    /** XML schema location. */
    private static final String SCHEMA_LOCATION = "http://www.openmicroscopy.org/Schemas/OME/2010-06/ome.xsd";


    public static void main(String[] args) throws Exception {
        buildCompanionFromImageFolder(parentFolder, xmlName);
    }

    /**
     * read images & metadata, build a companion.ome file and save in the image folder.
     *
     * @param parentPath
     * @throws Exception
     */
    public static void buildCompanionFromImageFolder(String parentPath, String filename) throws Exception{
        // get the list of image names
        ImageReader imageReader = new ImageReader();
        List<String> imagesName = imageReader.readImages(parentPath);

        keyValuesPerWell = XMLParser.parseXML(xmlExamplePath);

        // generate OME-XML metadata file
        CompanionFileGenerator mock = new CompanionFileGenerator(true, imagesName, imageReader);

        // create xml document
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder parser = factory.newDocumentBuilder();
        Document document = parser.newDocument();

        // Produce a valid OME DOM element hierarchy
        Element root = mock.ome.asXMLElement(document);
        CompanionFileGenerator.postProcess(root, document);

        // Produce string XML
        try(OutputStream outputStream = new FileOutputStream(parentPath + File.separator + filename + ".companion.ome")){
            outputStream.write(CompanionFileGenerator.asString(document).getBytes());
        } catch(Exception e){
            e.printStackTrace();
        }
    }


    /**
     * create the full XML metadata (plate, images, channels, annotations....)
     *
     * @param imagesName
     */
    private CompanionFileGenerator(boolean makeLightSources, List<String> imagesName, ImageReader imageReader) {
        // create a new OME-XML metadata instance
        ome = new OME();

        // create a new structured annotation node (for key-values, tags...)
        annotations = new StructuredAnnotations();

        ome.addInstrument(makeInstrument(makeLightSources));

        for (int i = 0; i < imagesName.size(); i++) {
            // get well position from image name
            String imageName = imagesName.get(i);
            String well = imageName.split("_")[0];
            well = well.substring(0,1) + Integer.parseInt(well.substring(1));

            // get KVP corresponding to teh current well
            List<MapPair> keyValues = keyValuesPerWell.get(well);
            keyValues.addAll(globalKeyValues);

            // create an Image node in the ome-xml
            ome.addImage(makeImage(i, imageName, keyValues, imageReader));
        }
        // create Plate node
        ome.addPlate(makePlate(imagesName));

        // add annotation nodes
        ome.setStructuredAnnotations(annotations);
    }

    /**
     * create an image xml-element, populated with annotations, channel, pixels and path elements
     *
     * @param index image ID
     * @param imageName
     * @return an image xml-element
     */
    private Image makeImage(int index, String imageName, List<MapPair> keyValues, ImageReader imageReader) {
        // <Instrument/> for later linking, etc.
        Instrument instrument = ome.getInstrument(0);

        // Create <Image/>
        Image image = new Image();
        image.setID("Image:" + index);
        image.setName(imageName.split("\\.")[0]);

        // Create <TagAnnotations/> for tags
        TagAnnotation tagAnnotation = new TagAnnotation();
        tagAnnotation.setID("ImageTagAnnotation:" + index);
        tagAnnotation.setValue(tagValue);
        annotations.addTagAnnotation(tagAnnotation);
        image.linkAnnotation(tagAnnotation);

        // Create <MapAnnotations/> for key-values
        MapAnnotation mapAnnotation = new MapAnnotation();
        mapAnnotation.setID("ImageKeyValueAnnotation:" + index);
        mapAnnotation.setNamespace(GENERAL_MAPANNOTATION_NAMESPACE);
        mapAnnotation.setValue(keyValues);
        annotations.addMapAnnotation(mapAnnotation); // add the KeyValues to the general structured annotation element
        image.linkAnnotation(mapAnnotation);

        // Create <CommentAnnotations/> for comments
        CommentAnnotation commentAnnotation = new CommentAnnotation();
        commentAnnotation.setID("ImageCommentAnnotation:" + index);
        commentAnnotation.setValue("Image:" + index + " annotation.");
        annotations.addCommentAnnotation(commentAnnotation);
        image.linkAnnotation(commentAnnotation);


        /* DOES NOT WORK : companion.ome file is generated but the file does not appear on OMERO.

        // Create <FileAnnotations/> to attach files
        try {
            FileAnnotation fileAnnotation = new FileAnnotation();
            fileAnnotation.setID("ImageFileAnnotation:" + index);
            //fileAnnotation.setNamespace(GENERAL_ANNOTATION_NAMESPACE);

            BinaryFile binaryFile = new BinaryFile();
            binaryFile.setFileName("xmlExample");
            File file = new File(fileAnnotationPath);

            FileInputStream fl = new FileInputStream(file);
            byte[] arr = new byte[(int) file.length()];
            fl.read(arr);
            fl.close();
            BinData binData = new BinData();
            binData.setBase64Binary(arr);
            binData.setLength(new NonNegativeLong((long)arr.length));
            binData.setBigEndian(true);
            binaryFile.setBinData(binData);
            binaryFile.setSize(new NonNegativeLong(file.length()));

            fileAnnotation.setBinaryFile(binaryFile);
            annotations.addFileAnnotation(fileAnnotation);
            image.linkAnnotation(fileAnnotation);
        }catch(Exception e){
            e.printStackTrace();
        }
        */

        // Create <Pixels/>
        Pixels pixels = new Pixels();
        pixels.setID("Pixels:" + index);
        pixels.setSizeX(new PositiveInteger(imageReader.getSizeX()));
        pixels.setSizeY(new PositiveInteger(imageReader.getSizeY()));
        pixels.setSizeZ(new PositiveInteger(imageReader.getSizeZ()));
        pixels.setSizeC(new PositiveInteger(imageReader.getSizeC()));
        pixels.setSizeT(new PositiveInteger(imageReader.getSizeT()));
        pixels.setDimensionOrder(imageReader.getDimensionOrder());
        pixels.setType(imageReader.getPixelType());
        pixels.setPhysicalSizeX(imageReader.getPixelSizeX());
        pixels.setPhysicalSizeY(imageReader.getPixelSizeY());

        // Create <TiffData/> under <Pixels/>
        TiffData tiffData = new TiffData();
        tiffData.setFirstC(new NonNegativeInteger(0));
        tiffData.setFirstT(new NonNegativeInteger(0));
        tiffData.setFirstZ(new NonNegativeInteger(0));
        tiffData.setPlaneCount(new NonNegativeInteger(imageReader.getPlateCount()));

        // Create <UUID/> under <TiffData/>
        UUID uuid = new UUID();
        uuid.setFileName(imageName);
        uuid.setValue(java.util.UUID.randomUUID().toString());
        tiffData.setUUID(uuid);

        // Put <TiffData/> under <Pixels/>
        pixels.addTiffData(tiffData);

        // Create <Channel/> under <Pixels/>
        for (int i = 0; i < imageReader.getSizeC(); i++) {
            Channel channel = new Channel();
            channel.setID("Channel:" + i);
            channel.setColor((imageReader.getChannelColors()[i]));

            // Create <LightSourceSettings/> and link to <Channel/>
            LightSourceSettings settings = new LightSourceSettings();
            settings.setID(LIGHTSOURCE_LASER_ID);
            channel.setLightSourceSettings(settings);

            // Create <LightPath/> and link to <Channel/>
            LightPath lightPath = new LightPath();
            lightPath.linkEmissionFilter(instrument.getFilter(0));
            lightPath.linkExcitationFilter(instrument.getFilter(1));
            channel.setLightPath(lightPath);

            pixels.addChannel(channel);
        }

        // Put <Pixels/> under <Image/>
        image.setPixels(pixels);

        // Link <Instrument/> to <Image/>
        image.linkInstrument(instrument);

        // Create <ObjectiveSettings/> and link to <Image/>
        ObjectiveSettings settings = new ObjectiveSettings();
        settings.setID(OBJECTIVE_ID);
        image.setObjectiveSettings(settings);

        return image;
    }

    /**
     * create an instrument xml-element, populated with detectors, light sources, filters and objectives elements
     *
     * @param makeLightSources
     * @return an instrument xml-element
     */
    private Instrument makeInstrument(boolean makeLightSources) {
        // Create <Instrument/>
        Instrument instrument = new Instrument();
        instrument.setID(INSTRUMENT_ID);

        // Create <Detector/> under <Instrument/>
        Detector detector = new Detector();
        detector.setID(DETECTOR_ID);
        detector.setModel(DETECTOR_MODEL);
        instrument.addDetector(detector);

        if (makeLightSources) {
            // Create <Laser/> under <Instrument/>
            Laser laser = new Laser();
            laser.setID(LIGHTSOURCE_LASER_ID);
            laser.setModel(LIGHTSOURCE_LASER_MODEL);
            laser.setType(LASER_TYPE);
            laser.setPower(new Power(LIGHTSOURCE_LASER_POWER, UNITS.MILLIWATT));

            // with a <Pump/>
            Laser laserPump = new Laser();
            laserPump.setID(LIGHTSOURCE_PUMP_ID);
            laserPump.setModel(LIGHTSOURCE_PUMP_MODEL);
            laserPump.setType(LASER_TYPE);
            laserPump.setPower(new Power(LIGHTSOURCE_PUMP_POWER, UNITS.MILLIWATT));

            laser.linkPump(laserPump);

            instrument.addLightSource(laser);
            instrument.addLightSource(laserPump);

            // Create <Arc/> under <Instrument/>
            Arc arc = new Arc();
            arc.setID(LIGHTSOURCE_ARC_ID);
            arc.setModel(LIGHTSOURCE_ARC_MODEL);
            arc.setType(ARC_TYPE);
            arc.setPower(new Power(LIGHTSOURCE_ARC_POWER, UNITS.MILLIWATT));
            instrument.addLightSource(arc);

            // Create <Filament/> under <Instrument/>
            Filament filament = new Filament();
            filament.setID(LIGHTSOURCE_FILAMENT_ID);
            filament.setModel(LIGHTSOURCE_FILAMENT_MODEL);
            filament.setType(FILAMENT_TYPE);
            filament.setPower(new Power(LIGHTSOURCE_FILAMENT_POWER, UNITS.MILLIWATT));
            instrument.addLightSource(filament);

            // Create <LightEmittingDiode/> under <Instrument/>
            LightEmittingDiode led = new LightEmittingDiode();
            led.setID(LIGHTSOURCE_LED_ID);
            led.setModel(LIGHTSOURCE_LED_MODEL);
            led.setPower(new Power(LIGHTSOURCE_LED_POWER, UNITS.MILLIWATT));
            instrument.addLightSource(led);
        }

        // Create <Dichroic/> under <Instrument/>
        Dichroic dichroic = new Dichroic();
        dichroic.setID(DICHROIC_ID);
        dichroic.setSerialNumber(DICHROIC_SN);

        // Create <FilterSet/> under <Dichroic/>
        FilterSet filterSet = new FilterSet();
        filterSet.setID(FILTERSET_ID);
        filterSet.setLotNumber(FILTERSET_LOT);
        filterSet.linkDichroic(dichroic);

        Filter emFilter = new Filter();
        Filter exFilter = new Filter();

        // Create <Objective/> under <Instrument/>
        Objective objective = new Objective();
        objective.setID(OBJECTIVE_ID);
        objective.setModel(OBJECTIVE_MODEL);

        emFilter.setID(EM_FILTER_ID);
        emFilter.setType(EM_FILTER_TYPE);
        exFilter.setID(EX_FILTER_ID);
        exFilter.setType(EX_FILTER_TYPE);

        instrument.addFilter(emFilter);
        instrument.addFilter(exFilter);
        instrument.addObjective(objective);

        filterSet.linkEmissionFilter(emFilter);
        filterSet.linkExcitationFilter(exFilter);
        filterSet.linkDichroic(dichroic);
        instrument.addFilterSet(filterSet);
        instrument.addDichroic(dichroic);

        return instrument;
    }


    private PlateAcquisition makePlateAcquisition(Plate plate, String plateId, String plateName){
        PlateAcquisition plateAcquisition = new PlateAcquisition();
        plateAcquisition.setPlate(plate);
        plateAcquisition.setID(plateId);
        plateAcquisition.setName(plateName);
        //plateAcquisition.setEndTime(new Timestamp(new DateTime(2024,5,27,15,2,0)));
        //plateAcquisition.setStartTime(new Timestamp(new DateTime(2024,5,27,15,2,0)));
        return plateAcquisition;
    }


    /**
     * create a Plate xml-element, populated with wells and their attributes
     * @param imagesName
     * @return Plate xml-element
     */
    private Plate makePlate(List<String> imagesName) {
        // Create <Plate/>
        Plate plate = new Plate();
        plate.setName(PLATE_NAME);
        plate.setID(PLATE_ID);
        plate.setRows(WELL_ROWS);
        plate.setColumns(WELL_COLS);
        plate.setRowNamingConvention(WELL_ROW);
        plate.setColumnNamingConvention(WELL_COL);

        int wellSampleIndex = 0;
        Map<String, PlateAcquisition> plateAcquisitionMap = new HashMap<>();
        Map<String, Well> wellMap = new HashMap<>();

        // for each image (one image per well)
        for (String name : imagesName) {
            // get well position from image name
            String[] wellNumber = name.split("_");
            int row = convertLetterToNumber(wellNumber[0].substring(0, 1));
            int col = Integer.parseInt(wellNumber[0].substring(1)) - 1;

            // get the current plate acquisition
            String currentRun = wellNumber[1];
            PlateAcquisition plateAcquisition;
            if(plateAcquisitionMap.containsKey(currentRun)){
                plateAcquisition = plateAcquisitionMap.get(currentRun);
            }else{
                // create a new plate acquisition
                plateAcquisition = makePlateAcquisition(plate, currentRun, currentRun);
                plateAcquisitionMap.put(currentRun, plateAcquisition);

                // link the plate acquisition to the current plate
                plate.addPlateAcquisition(plateAcquisition);
            }

            // row and col should correspond to a real well
            if(row >= 0 && col >= 0 && col < 12) {
                // Create <Well/> under <Plate/>
                Well well;
                String wellId = String.format("Well:%d_%d", row, col);

                // get the current well
                if(wellMap.containsKey(wellId)){
                    well = wellMap.get(wellId);
                }else{
                    // create a new well
                    well = new Well();
                    well.setID(wellId);
                    well.setRow(new NonNegativeInteger(row));
                    well.setColumn(new NonNegativeInteger(col));
                    wellMap.put(wellId, well);

                    // link the well to the current plate
                    plate.addWell(well);
                }

                // Create <WellSample/>
                WellSample sample = new WellSample();
                sample.setID(String.format("WellSample:%d_%d_%s", row, col, currentRun));
                sample.setIndex(new NonNegativeInteger(wellSampleIndex));

                // link the wellSample to the current image
                sample.linkImage(ome.getImage(wellSampleIndex));

                // link the well sample to the plate acquisition
                sample.linkPlateAcquisition(plateAcquisition);
                plateAcquisition.linkWellSample(sample);

                // Put <WellSample/> under <Well/>
                well.addWellSample(sample);
            }
            wellSampleIndex++;
        }
        return plate;
    }

    /**
     * convert the XML metadata document into string
     *
     * @param document
     * @return
     * @throws TransformerException
     * @throws UnsupportedEncodingException
     */
    private static String asString(Document document) throws TransformerException, UnsupportedEncodingException {
        TransformerFactory transformerFactory = TransformerFactory.newInstance();
        Transformer transformer = transformerFactory.newTransformer();

        //Setup indenting to "pretty print"
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");

        Source source = new DOMSource(document);
        ByteArrayOutputStream os = new ByteArrayOutputStream();
        Result result = new StreamResult(new OutputStreamWriter(os, "utf-8"));
        transformer.transform(source, result);

        return os.toString();
    }

    /**
     * add document header
     *
     * @param root
     * @param document
     */
    private static void postProcess(Element root, Document document) {
        root.setAttribute("xmlns", XML_NS);
        root.setAttribute("xmlns:xsi", XSI_NS);
        root.setAttribute("xsi:schemaLocation", XML_NS + " " + SCHEMA_LOCATION);
        root.setAttribute("UUID", java.util.UUID.randomUUID().toString());
        document.appendChild(root);
    }


    /**
     * convert alphanumeric well position to numeric position
     *
     * @param letter
     * @return
     */
    private int convertLetterToNumber(String letter){
        switch(letter){
            case "A":
                return 0;
            case "B":
                return 1;
            case "C":
                return 2;
            case "D":
                return 3;
            case "E":
                return 4;
            case "F":
                return 5;
            case "G":
                return 6;
            case "H":
                return 7;
            default: return -1;
        }
    }
}
