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
 * Code modified and adapted
 * Original code here : https://github.com/ome/bioformats/blob/master/components/formats-bsd/test/loci/formats/utests/SPWModelMock.java
 *
 * @author Rémy Dornier - BIOP - EPFL
 *
 */


import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileFilter;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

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

import ij.CompositeImage;
import ij.IJ;
import ij.ImagePlus;
import ij.plugin.FolderOpener;
import ij.process.LUT;
import loci.formats.FormatException;
import loci.formats.IFormatReader;
import loci.formats.ImageReader;
import loci.formats.Memoizer;
import loci.formats.MetadataTools;
import loci.formats.meta.IMetadata;
import ome.units.UNITS;
import ome.units.quantity.Length;
import ome.xml.model.MapAnnotation;
import ome.xml.model.MapPair;
import ome.xml.model.TiffData;
import ome.xml.model.UUID;
import ome.xml.model.primitives.Color;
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
import ome.xml.model.enums.DimensionOrder;
import ome.xml.model.enums.NamingConvention;
import ome.xml.model.enums.PixelType;
import ome.xml.model.primitives.NonNegativeInteger;
import ome.xml.model.primitives.PositiveInteger;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;


public class osteil_merge_xml_bleach {

    /**
     * Path to images
     */
    public static final String parentFolder = "D:\\Remy\\Github-projects\\user-scripts\\Pierre Osteil\\xml project\\Test images";

    /**
     * Path to inocyute plate scheme
     */
    public static final String incucyteXMLFilePath = "C:\\Users\\dornier\\Downloads\\plate.map.example.PlateMap";

    /**
     * name of the file
     */
    public static final String xmlName = "TestRetest";

    /**
     * global key-value pairs
     */
    public static final int objective = 0;
    public static final String[] objectives = new String[]{"4x", "10x", "20x"};
    public static final double[] pixelSizes = new double[]{2.82, 1.24, 0.62};

    /**
     * Default image parameters - Modified during processing
     */

    public static final String DIMENSION_ORDER = "dimension_order";
    public static final String FILE_NAME = "file_name";
    public static final String IMG_POS_IN_WELL = "img_pos_in_well";

    /**
     * Key-Value pairs namespace
     */
    public static final String GENERAL_ANNOTATION_NAMESPACE = "openmicroscopy.org/omero/client/mapAnnotation";
    private StructuredAnnotations annotations;

    /**
     * Plate details and conventions
     */
    public static final String PLATE_ID = "Plate:0";
    public static final String PLATE_NAME = "Experiment:0";
    public static final PositiveInteger WELL_ROWS = new PositiveInteger(8);
    public static final PositiveInteger WELL_COLS = new PositiveInteger(12);
    public static final NamingConvention WELL_ROW = NamingConvention.LETTER;
    public static final NamingConvention WELL_COL = NamingConvention.NUMBER;

    /**
     * OME-XML Metadata
     */
    private OME ome;

    /**
     * XML namespace.
     */
    public static final String XML_NS = "http://www.openmicroscopy.org/Schemas/OME/2010-06";

    /**
     * XSI namespace.
     */
    public static final String XSI_NS = "http://www.w3.org/2001/XMLSchema-instance";

    /**
     * XML schema location.
     */
    public static final String SCHEMA_LOCATION = "http://www.openmicroscopy.org/Schemas/OME/2010-06/ome.xsd";


    /**
     * create the full XML metadata (plate, images, channels, annotations....)
     *
     * @param wellToImagesMap
     * @param keyValuesPerWell
     * @param globalKeyValues
     * @param pixelSize
     */
    public osteil_merge_xml_bleach(Map<String, List<ImagePlus>> wellToImagesMap, Map<String, List<MapPair>> keyValuesPerWell, List<MapPair> globalKeyValues, double pixelSize) {
        // create a new OME-XML metadata instance
        ome = new OME();

        // create a new structured annotation node (for key-values, tags...)
        annotations = new StructuredAnnotations();

        Map<String, Integer> imgInWellPosToListMap = new HashMap<>();

        int imgCmp = 0;
        for (String wellId : wellToImagesMap.keySet()) {
            // get well position from image name
            List<ImagePlus> imagesWithinWell = wellToImagesMap.get(wellId);

            for (ImagePlus image : imagesWithinWell) {
                // get KVP corresponding to teh current well
                List<MapPair> keyValues = keyValuesPerWell.get(wellId);
                keyValues.addAll(globalKeyValues);

                // create an Image node in the ome-xml
                imgInWellPosToListMap.put(wellId + "_" + image.getProperty(IMG_POS_IN_WELL), imgCmp);
                ome.addImage(makeImage(imgCmp++, image, keyValues, pixelSize));
            }
        }

        // create Plate node
        ome.addPlate(makePlate(wellToImagesMap, imgInWellPosToListMap, pixelSize));

        // add annotation nodes
        ome.setStructuredAnnotations(annotations);
    }

    /**
     * create an image xml-element, populated with annotations, channel, pixels and path elements
     *
     * @param index     image ID
     * @param imagePlus
     * @param keyValues
     * @param pixelSize
     * @return an image xml-element
     */
    private Image makeImage(int index, ImagePlus imagePlus, List<MapPair> keyValues, double pixelSize) {
        // Create <Image/>
        Image image = new Image();
        image.setID("Image:" + index);
        image.setName(((String) imagePlus.getProperty(FILE_NAME)).split("\\.")[0]);

        // Create <MapAnnotations/>
        MapAnnotation mapAnnotation = new MapAnnotation();
        mapAnnotation.setID("ImageKeyValueAnnotation:" + index);
        mapAnnotation.setNamespace(GENERAL_ANNOTATION_NAMESPACE);
        mapAnnotation.setValue(keyValues);
        annotations.addMapAnnotation(mapAnnotation); // add the KeyValues to the general structured annotation element
        image.linkAnnotation(mapAnnotation);

        // Create <Pixels/>
        Pixels pixels = new Pixels();
        pixels.setID("Pixels:" + index);
        pixels.setSizeX(new PositiveInteger(imagePlus.getWidth()));
        pixels.setSizeY(new PositiveInteger(imagePlus.getHeight()));
        pixels.setSizeZ(new PositiveInteger(imagePlus.getNSlices()));
        pixels.setSizeC(new PositiveInteger(imagePlus.getNChannels()));
        pixels.setSizeT(new PositiveInteger(imagePlus.getNFrames()));
        pixels.setDimensionOrder((DimensionOrder) imagePlus.getProperty(DIMENSION_ORDER));
        pixels.setType(getPixelType(imagePlus));
        pixels.setPhysicalSizeX(new Length(pixelSize, UNITS.MICROMETER));
        pixels.setPhysicalSizeY(new Length(pixelSize, UNITS.MICROMETER));

        // Create <TiffData/> under <Pixels/>
        TiffData tiffData = new TiffData();
        tiffData.setFirstC(new NonNegativeInteger(0));
        tiffData.setFirstT(new NonNegativeInteger(0));
        tiffData.setFirstZ(new NonNegativeInteger(0));
        tiffData.setPlaneCount(new NonNegativeInteger(imagePlus.getNSlices() * imagePlus.getNChannels() * imagePlus.getNFrames()));

        // Create <UUID/> under <TiffData/>
        UUID uuid = new UUID();
        uuid.setFileName((String) imagePlus.getProperty(FILE_NAME));
        uuid.setValue(java.util.UUID.randomUUID().toString());
        tiffData.setUUID(uuid);

        // Put <TiffData/> under <Pixels/>
        pixels.addTiffData(tiffData);

        // Create <Channel/> under <Pixels/>
        LUT[] luts = imagePlus.getLuts();
        for (int i = 0; i < luts.length; i++) {
            Channel channel = new Channel();
            channel.setID("Channel:" + i);
            channel.setColor(new Color(luts[i].getRed(255), luts[i].getGreen(255), luts[i].getBlue(255), 255));
            pixels.addChannel(channel);
        }

        // Put <Pixels/> under <Image/>
        image.setPixels(pixels);

        return image;
    }


    private PixelType getPixelType(ImagePlus imp) {
        switch (imp.getType()) {
            case ImagePlus.GRAY8:
                return PixelType.UINT8;
            case ImagePlus.GRAY16:
                return PixelType.UINT16;
            case ImagePlus.GRAY32:
                return PixelType.FLOAT;
            default:
                return PixelType.FLOAT;
        }
    }

    /**
     * create a Plate xml-element, populated with wells and their attributes
     *
     * @param wellToImagesMap
     * @return Plate xml-element
     */
    private Plate makePlate(Map<String, List<ImagePlus>> wellToImagesMap, Map<String, Integer> imgPosInListMap, double pixelSize) {
        // Create <Plate/>
        Plate plate = new Plate();
        plate.setName(PLATE_NAME);
        plate.setID(PLATE_ID);
        plate.setRows(WELL_ROWS);
        plate.setColumns(WELL_COLS);
        plate.setRowNamingConvention(WELL_ROW);
        plate.setColumnNamingConvention(WELL_COL);

        // for each image (one image per well)
        for (String wellId : wellToImagesMap.keySet()) {
            // get well position from image name
            List<ImagePlus> imagesWithinWell = wellToImagesMap.get(wellId);

            // get well position from image name
            int row = convertLetterToNumber(wellId.substring(0, 1));
            int col = Integer.parseInt(wellId.substring(1)) - 1;

            // row and col should correspond to a real well
            if (row >= 0 && col >= 0 && col < 12) {
                // Create <Well/> under <Plate/>
                Well well = new Well();
                well.setID(String.format("Well:%d_%d", row, col));
                well.setRow(new NonNegativeInteger(row));
                well.setColumn(new NonNegativeInteger(col));

                for (ImagePlus imagePlus : imagesWithinWell) {
                    int wellSampleIndex = imgPosInListMap.get(wellId + "_" + imagePlus.getProperty(IMG_POS_IN_WELL));

                    // Create <WellSample/> under <Well/>
                    WellSample sample = new WellSample();
                    sample.setID(String.format("WellSample:%d", wellSampleIndex));
                    sample.setIndex(new NonNegativeInteger(wellSampleIndex));
                    if (imagePlus.getCalibration() != null) {
                        sample.setPositionX(new Length(imagePlus.getCalibration().xOrigin * pixelSize, UNITS.MICROMETER));
                        sample.setPositionY(new Length(imagePlus.getCalibration().yOrigin * pixelSize, UNITS.MICROMETER));
                    }
                    sample.linkImage(ome.getImage(wellSampleIndex));

                    // Put <WellSample/> under <Well/>
                    well.addWellSample(sample);
                }

                // Put <Well/> under <Plate/>
                plate.addWell(well);
            }
        }
        return plate;
    }

    /**
     * convert the XML metadata document into string
     *
     * @param document
     * @return
     * @throws TransformerException
     */
    public static String asString(Document document) throws TransformerException {
        TransformerFactory transformerFactory = TransformerFactory.newInstance();
        Transformer transformer = transformerFactory.newTransformer();

        //Setup indenting to "pretty print"
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");

        Source source = new DOMSource(document);
        ByteArrayOutputStream os = new ByteArrayOutputStream();
        Result result = new StreamResult(new OutputStreamWriter(os, StandardCharsets.UTF_8));
        transformer.transform(source, result);

        return os.toString();
    }

    /**
     * add document header
     *
     * @param root
     * @param document
     */
    public static void postProcess(Element root, Document document) {
        root.setAttribute("xmlns", XML_NS);
        root.setAttribute("xmlns:xsi", XSI_NS);
        root.setAttribute("xsi:schemaLocation", XML_NS + " " + SCHEMA_LOCATION);
        root.setAttribute("UUID", java.util.UUID.randomUUID().toString());
        document.appendChild(root);
    }

    /**
     * Read images in a parent folder.
     * All images must be .tif images.
     * All images should have the same characteristics (size XYCZT, pixel type, colors).
     * Extract metadata from the first image
     *
     * @param path parent folder
     * @return the list of image's name
     */
    private static Map<String, List<ImagePlus>> readImages(String path) {
        // list file in the parent folder
        File parent = new File(path);
        File[] children = parent.listFiles();
        if (children == null)
            return new HashMap<>();

        // filter only tif images
        List<File> childrenList = Arrays.stream(children).filter(e -> e.getName().endsWith(".tif") || e.getName().endsWith(".tiff")).collect(Collectors.toList());
        Map<String, List<ImagePlus>> imagesToProcess = new HashMap<>();

        for (File image : childrenList) {
            ImagePlus imp = IJ.openVirtual(image.getAbsolutePath());

            String well = image.getName().split("_")[0];
            well = well.substring(0, 1) + Integer.parseInt(well.substring(1));
            int imgPosInWell = Integer.parseInt(image.getName().split("_")[1]);

            // default lut to grays = white , change if green or red
            LUT lut = LUT.createLutFromColor(java.awt.Color.white);
            imp.setC(1);
            imp.setLut(lut);
            lut = LUT.createLutFromColor(java.awt.Color.green);
            imp.setC(2);
            imp.setLut(lut);
            lut = LUT.createLutFromColor(java.awt.Color.red);
            imp.setC(3);
            imp.setLut(lut);

            imp.setProperty(DIMENSION_ORDER, DimensionOrder.XYCZT);
            imp.setProperty(FILE_NAME, image.getName());
            imp.setProperty(IMG_POS_IN_WELL, imgPosInWell);

            if (imagesToProcess.containsKey(well)) {
                List<ImagePlus> impList = imagesToProcess.get(well);
                List<ImagePlus> newList = new ArrayList<>(impList);
                newList.add(imp);
                imagesToProcess.put(well, newList);
            } else
                imagesToProcess.put(well, Collections.singletonList(imp));
        }

        // filter image names
        return imagesToProcess;
    }


    /**
     * read Incucyte plate-scheme XML file, extract attributes per well and convert attributes to OMERO-compatible
     * keys-value pairs XML elements.
     *
     * @param path Incucyte plate-scheme XML file path
     * @return Map of OME-XML compatible key-values per well
     */
    public static Map<String, List<MapPair>> parseIncucyteXML(String path) {
        Map<String, List<MapPair>> keyValuesPerWell = new HashMap<>();

        final String typeAttribute = "type";
        final String displayNameAttribute = "displayName";
        final String colorAttribute = "colorArgb";
        final String rowAttribute = "row";
        final String columnAttribute = "col";

        final String wellNode = "well";
        final String itemsNode = "items";
        final String wellItemNode = "wellItem";
        final String referenceItemNode = "referenceItem";

        try {
            // create an document
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();

            // read the xml file
            Document doc = dBuilder.parse(new File(path));
            doc.getDocumentElement().normalize();

            // get all "well" nodes
            NodeList wellList = doc.getElementsByTagName(wellNode);

            for (int i = 0; i < wellList.getLength(); i++) {
                Node well = wellList.item(i);

                // extract well attributes
                String row = well.getAttributes().getNamedItem(rowAttribute).getTextContent();
                String col = well.getAttributes().getNamedItem(columnAttribute).getTextContent();
                String wellNumber = convertNumberToLetter(Integer.parseInt(row)) + (Integer.parseInt(col) + 1);

                // extract items node, under well node
                Node items = ((Element) well).getElementsByTagName(itemsNode).item(0);
                // extract wellItem node, under items node
                Node wellItem = ((Element) items).getElementsByTagName(wellItemNode).item(0);
                // extract referenceItem node, under wellItem node
                Node referenceItem = ((Element) wellItem).getElementsByTagName(referenceItemNode).item(0);

                // read referenceItem node's attributes and convert them into key-values
                List<MapPair> keyValues = new ArrayList<>();
                keyValues.add(new MapPair(typeAttribute, referenceItem.getAttributes().getNamedItem(typeAttribute).getTextContent()));
                keyValues.add(new MapPair(displayNameAttribute, referenceItem.getAttributes().getNamedItem(displayNameAttribute).getTextContent()));
                keyValues.add(new MapPair(colorAttribute, referenceItem.getAttributes().getNamedItem(colorAttribute).getTextContent()));

                keyValuesPerWell.put(wellNumber, keyValues);
            }
            return keyValuesPerWell;
        } catch (Exception e) {
            e.printStackTrace();
            return new HashMap<>();
        }
    }

    /**
     * make a list of all key-values that are common to all images
     *
     * @param objective
     * @return a list of OME-XML key-values
     */
    private static List<MapPair> getGlobalKeyValues(int objective) {
        List<MapPair> keyValues = new ArrayList<>();
        keyValues.add(new MapPair("Objective", objectives[objective]));
        return keyValues;
    }

    /**
     * convert alphanumeric well position to numeric position
     *
     * @param letter
     * @return
     */
    private int convertLetterToNumber(String letter) {
        switch (letter) {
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
            default:
                return -1;
        }
    }

    /**
     * convert numeric well position to alphanumeric position
     *
     * @param number
     * @return
     */
    private static String convertNumberToLetter(int number) {
        switch (number) {
            case 0:
                return "A";
            case 1:
                return "B";
            case 2:
                return "C";
            case 3:
                return "D";
            case 4:
                return "E";
            case 5:
                return "F";
            case 6:
                return "G";
            case 7:
                return "H";
            default:
                return "";
        }
    }

    public static void main(String[] args) throws Exception {
        // get the list of image names
        Map<String, List<ImagePlus>> wellToImagesMap = readImages(parentFolder);

        // get plate scheme as key-values
        Map<String, List<MapPair>> keyValuesPerWell = parseIncucyteXML(incucyteXMLFilePath);

        // get global key-values
        List<MapPair> globalKeyValues = getGlobalKeyValues(objective);
        double pixelSize = pixelSizes[objective];

        // generate OME-XML metadata file
        osteil_merge_xml_bleach mock = new osteil_merge_xml_bleach(wellToImagesMap, keyValuesPerWell, globalKeyValues, pixelSize);

        // create xml document
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder parser = factory.newDocumentBuilder();
        Document document = parser.newDocument();

        // Produce a valid OME DOM element hierarchy
        Element root = mock.ome.asXMLElement(document);
        osteil_merge_xml_bleach.postProcess(root, document);

        // Produce string XML
        try (OutputStream outputStream = new FileOutputStream(parentFolder + File.separator + xmlName + ".companion.ome")) {
            outputStream.write(osteil_merge_xml_bleach.asString(document).getBytes());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}