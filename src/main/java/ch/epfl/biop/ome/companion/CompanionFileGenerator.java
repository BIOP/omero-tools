package ch.epfl.biop.ome.companion;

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
import java.util.Random;
import java.util.UUID;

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
import ome.xml.model.enums.ArcType;
import ome.xml.model.enums.FilamentType;
import ome.xml.model.enums.FilterType;
import ome.xml.model.enums.LaserType;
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

    /** OME-XML Metadata */
    private OME ome;

    /** XML namespace. */
    private static final String XML_NS = "http://www.openmicroscopy.org/Schemas/OME/2010-06";

    /** XSI namespace. */
    private static final String XSI_NS = "http://www.w3.org/2001/XMLSchema-instance";

    /** XML schema location. */
    private static final String SCHEMA_LOCATION = "http://www.openmicroscopy.org/Schemas/OME/2010-06/ome.xsd";

    Map<Integer, Plate> plateMap = new HashMap<>();
    Map<Integer, PlateAcquisition> plateAcquisitionMap = new HashMap<>();
    Map<Integer, Well> wellMap = new HashMap<>();
    Map<Integer, Image> imageMap = new HashMap<>();
    Map<Integer, Instrument> instrumentMap = new HashMap<>();
    Map<Integer, Integer> plateAcquisitionPlateMap = new HashMap<>();
    Map<Integer, Integer> imagePlateAcquisitionMap = new HashMap<>();
    Map<Integer, Integer> imageWellMap = new HashMap<>();
    Map<Integer, Integer> imageInstrumentMap = new HashMap<>();
    Map<Integer, List<MapAnnotation>> imageKVPsMap = new HashMap<>();
    Map<Integer, List<TagAnnotation>> imageTagsMap = new HashMap<>();
    Map<Integer, List<Integer>> plateWellMap = new HashMap<>();


   /* public static void main(String[] args) throws Exception {
        buildCompanionFromImageFolder(parentFolder, xmlName);
    }*/

    public int addPlate(Plate plate){
        int id = Math.abs(new Random().nextInt());
        plate.setID(String.valueOf(id));
        plateMap.put(id, plate);
        return id;
    }

    public int addWell(Well well){
        int id = Math.abs(new Random().nextInt());
        well.setID(String.valueOf(id));
        wellMap.put(id, well);
        return id;
    }

    public int createPlateAcquisition(String plateAcquisitionName, int plateId){
        int id = Math.abs(new Random().nextInt());
        PlateAcquisition plateAcquisition = new PlateAcquisition();
        plateAcquisition.setID(String.valueOf(id));
        plateAcquisition.setName(plateAcquisitionName);

        // link the plate acquisition to the current plate
        Plate plate = plateMap.get(plateId);
        plateAcquisition.setPlate(plate);
        plate.addPlateAcquisition(plateAcquisition);

        plateAcquisitionMap.put(id, plateAcquisition);
        plateAcquisitionPlateMap.put(id, plateId);
        return id;
    }

    public int addImage(Image image, int wellId, int plateAcquisitionId, List<MapAnnotation> keyValues, List<TagAnnotation> tags){
        int id = Math.abs(new Random().nextInt());
        image.setID(String.valueOf(id));
        imageMap.put(id, image);
        imageWellMap.put(id, wellId);
        imagePlateAcquisitionMap.put(id, plateAcquisitionId);
        if(keyValues != null && !keyValues.isEmpty())
            imageKVPsMap.put(id, keyValues);
        if(tags != null && !tags.isEmpty())
            imageTagsMap.put(id, tags);
        return id;
    }

    /**
     * read images & metadata, build a companion.ome file and save in the image folder.
     *
     * @param parentPath
     * @throws Exception
     */
    public void buildCompanionFromImageFolder(String parentPath, String filename) throws Exception{

        // generate OME-XML metadata file
       build();

        // create xml document
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder parser = factory.newDocumentBuilder();
        Document document = parser.newDocument();

        // Produce a valid OME DOM element hierarchy
        Element root = this.ome.asXMLElement(document);
        CompanionFileGenerator.postProcess(root, document);

        // Produce string XML
        try(OutputStream outputStream = new FileOutputStream(parentPath + File.separator + filename + ".companion.ome")){
            outputStream.write(CompanionFileGenerator.asString(document).getBytes());
        } catch(Exception e){
            e.printStackTrace();
        }
    }


    public CompanionFileGenerator(){

    }
    /**
     * create the full XML metadata (plate, images, channels, annotations....)
     *
     */
    private void build() {
        // create a new OME-XML metadata instance
        ome = new OME();

        // create a new structured annotation node (for key-values, tags...)
        annotations = new StructuredAnnotations();

       // ome.addInstrument(makeInstrument(makeLightSources));

        for (int imageId : imageMap.keySet()) {
            Image image = imageMap.get(imageId);

            List<MapAnnotation> kvps = new ArrayList<>();
            if(imageKVPsMap.containsKey(imageId))
                kvps = imageKVPsMap.get(imageId);

            List<TagAnnotation> tags = new ArrayList<>();
            if(imageTagsMap.containsKey(imageId))
                tags = imageTagsMap.get(imageId);

            // create an Image node in the ome-xml
            ome.addImage(makeImage(image, kvps, tags));
        }
        // create Plate node
        for(int plateId:plateMap.keySet())
            ome.addPlate(makePlate(plateMap.get(plateId), plateId));

        // add annotation nodes
        ome.setStructuredAnnotations(annotations);
    }

    /**
     * create an image xml-element, populated with annotations, channel, pixels and path elements
     *
     * @return an image xml-element
     */
    private Image makeImage(Image image, List<MapAnnotation> keyValues, List<TagAnnotation> tags) {
        for(TagAnnotation tagAnnotation: tags) {
            annotations.addTagAnnotation(tagAnnotation);
            image.linkAnnotation(tagAnnotation);
        }

        for(MapAnnotation mapAnnotation: keyValues) {
            annotations.addMapAnnotation(mapAnnotation); // add the KeyValues to the general structured annotation element
            image.linkAnnotation(mapAnnotation);
        }

        return image;
    }


    /**
     * create a Plate xml-element, populated with wells and their attributes
     * @return Plate xml-element
     */
    private Plate makePlate(Plate plate, int plateId) {

        // for each image (one image per well)
        for (int imageId : imageMap.keySet()) {
            int plateAcquisitionId = imagePlateAcquisitionMap.get(imageId);

            if(plateAcquisitionPlateMap.get(plateAcquisitionId) != plateId)
                continue;

            PlateAcquisition plateAcquisition = plateAcquisitionMap.get(plateAcquisitionId);

            int wellId = imageWellMap.get(imageId);
            Well well = wellMap.get(wellId);

            if(!plateWellMap.containsKey(plateId)){
                List<Integer> wellList = new ArrayList<>();
                wellList.add(wellId);
                plateWellMap.put(plateId, wellList);
                plate.addWell(well);
            }else{
                List<Integer> wellList = plateWellMap.get(plateId);
                if(!wellList.contains(wellId)){
                    wellList.add(wellId);
                    plateWellMap.put(plateId, wellList);
                    plate.addWell(well);
                }
            }

            // Create <WellSample/>
            WellSample sample = new WellSample();
            sample.setID("WS:" + imageId);
            sample.setIndex(new NonNegativeInteger(imageId));

            // link the wellSample to the current image
            sample.linkImage(imageMap.get(imageId));

            // link the well sample to the plate acquisition
            sample.linkPlateAcquisition(plateAcquisition);
            plateAcquisition.linkWellSample(sample);

            // Put <WellSample/> under <Well/>
            well.addWellSample(sample);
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
}
