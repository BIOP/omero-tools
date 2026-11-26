package ch.epfl.biop.hcs.companion;

/*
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


import ch.epfl.biop.IJLogger;
import loci.common.DataTools;
import loci.formats.MetadataTools;
import ome.xml.model.Image;
import ome.xml.model.Instrument;
import ome.xml.model.MapAnnotation;
import ome.xml.model.OME;
import ome.xml.model.Plane;
import ome.xml.model.Plate;
import ome.xml.model.PlateAcquisition;
import ome.xml.model.StructuredAnnotations;
import ome.xml.model.TagAnnotation;
import ome.xml.model.Well;
import ome.xml.model.WellSample;
import ome.xml.model.primitives.NonNegativeInteger;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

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
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The purpose of this class is to generate a .companion.ome file to create an OMERO plate object,
 * with ONLY one image per well. This .companion.ome file can be directly uploaded on OMERO via
 * OMERO.insight software, with screen import option.
 *
 */
class CompanionFileGenerator {

    private StructuredAnnotations annotations;

    /** OME-XML Metadata */
    private OME ome;

    /** XML namespace. */
    private static final String XML_NS = "http://www.openmicroscopy.org/Schemas/OME/2016-06";

    /** XSI namespace. */
    private static final String XSI_NS = "http://www.w3.org/2001/XMLSchema-instance";

    /** XML schema location. */
    private static final String SCHEMA_LOCATION = "http://www.openmicroscopy.org/Schemas/OME/2016-06/ome.xsd";

    /** Separator used by MetadataTools.createLSID() */
    private static final String LSID_SEPARATOR = ":";

    Map<String, List<String>> platePlateAcquisitionMap = new LinkedHashMap<>();
    Map<String, Plate> plateMap = new LinkedHashMap<>();
    Map<String, PlateAcquisition> plateAcquisitionMap = new LinkedHashMap<>();
    Map<String, Well> wellMap = new LinkedHashMap<>();
    Map<String, Image> imageMap = new LinkedHashMap<>();
    Map<String, String> imagePlateAcquisitionMap = new LinkedHashMap<>();
    Map<String, String> imageWellMap = new LinkedHashMap<>();
    Map<String, List<MapAnnotation>> imageKVPsMap = new LinkedHashMap<>();
    Map<String, List<MapAnnotation>> plateKVPsMap = new LinkedHashMap<>();
    Map<String, List<TagAnnotation>> imageTagsMap = new LinkedHashMap<>();
    Map<String, List<String>> plateWellMap = new LinkedHashMap<>();
    Map<String, Integer> plateWellIdsMap = new HashMap<>();
    Map<String, Integer> wellWellSampleIdsMap = new HashMap<>();
    Instrument instrument = null;
    int globalPlateIndex = 0;
    int globalPlateAcquisitionIndex = 0;
    int globalWellSampleIndex = 1;
    int globalImageIndex = 0;
    int instrumentIndex = 0;

    protected CompanionFileGenerator(){

    }

    /**
     * Set the plate object under which well and images are linked
     *
     * @param plateCompanion
     * @return the plate ID
     */
    protected String addPlate(PlateCompanion plateCompanion){
        int plateIndex = globalPlateIndex;
        Plate plate = plateCompanion.createPlate(plateIndex);
        String plateId = plate.getID();
        IJLogger.info(plateId+" with name '"+plate.getName()+"' created");

        plateMap.put(plateId, plate);
        plateWellIdsMap.put(plateId, 0);

        // create key-value pairs
        List<MapAnnotation> keyValues = plateCompanion.createMapAnnotations();
        if(keyValues != null && !keyValues.isEmpty()) {
            plateKVPsMap.put(plateId, keyValues);
        }

        this.globalPlateIndex++;
        return plateId;
    }

    /**
     * Add a new well object under which some images are linked
     *
     * @param wellCompanion
     * @param plateId
     * @return the well iD
     */
    protected String addWell(WellCompanion wellCompanion, String plateId){
        String[] plateIndexParts = parseLSID(plateId);
        int plateIndex = DataTools.parseInteger(plateIndexParts[1]);

        int wellIndex = plateWellIdsMap.get(plateId);
        Well well = wellCompanion.createWell(plateIndex, wellIndex);
        String wellId = well.getID();
        IJLogger.info(wellIndex+" at position R"+well.getRow().getValue()+" C"+well.getColumn().getValue()+" created and linked to "+plateId);

        wellMap.put(wellId, well);
        wellWellSampleIdsMap.put(plateIndex + LSID_SEPARATOR + wellIndex, 0);
        plateWellIdsMap.put(plateId, ++wellIndex);

        return wellId;
    }

    /**
     * Create a plate Acquisition object linked to the current plate.
     * The current plate has to be set first. So, we need to call {@link CompanionFileGenerator#addPlate(PlateCompanion)}
     * before calling this method.
     *
     * @param plateAcquisitionName
     * @param plateId
     * @return the plate acquisition ID
     */
    protected String createPlateAcquisition(String plateAcquisitionName, String plateId){
        Plate plate = plateMap.get(plateId);

        if(plate == null) {
            throw new RuntimeException("You first need to set the plate by calling addPlate() method");
        }

        int plateAcquisitionIndex = globalPlateAcquisitionIndex;
        String plateAcquisitionId = MetadataTools.createLSID("PlateAcquisition", plateAcquisitionIndex);
        PlateAcquisition plateAcquisition = new PlateAcquisition();
        plateAcquisition.setID(plateAcquisitionId);
        plateAcquisition.setName(plateAcquisitionName);

        // link the plate acquisition to the current plate
        plateAcquisition.setPlate(plate);
        plate.addPlateAcquisition(plateAcquisition);

        plateAcquisitionMap.put(plateAcquisitionId, plateAcquisition);
        List<String> paIdList;
        if(!platePlateAcquisitionMap.containsKey(plate.getID())){
            paIdList = new ArrayList<>();
        }else{
            paIdList = platePlateAcquisitionMap.get(plate.getID());
        }
        paIdList.add(plateAcquisitionId);
        platePlateAcquisitionMap.put(plate.getID(), paIdList);
        IJLogger.info(plateAcquisitionId+" with name '"+plateAcquisitionName+"' created and linked to "+plateId);

        globalPlateAcquisitionIndex++;
        return plateAcquisitionId;
    }

    /**
     * Add a new Image object, linked to a certain well and a certain plate acquisition.
     *
     * @param imageCompanion
     * @param wellId
     * @param plateAcquisitionId
     * @return the image ID
     */
    protected String addImage(ImageCompanion imageCompanion, String wellId, String plateAcquisitionId){
        int imageIndex = globalImageIndex;
        Image image = imageCompanion.createImage(imageIndex);
        String imageId = image.getID();
        imageMap.put(imageId, image);
        imageWellMap.put(imageId, wellId);
        imagePlateAcquisitionMap.put(imageId, plateAcquisitionId);
        IJLogger.info(imageId+" with name '"+image.getName()+"' created and linked to "+wellId+" and "+plateAcquisitionId);

        // create tags and key-value pairs
        List<MapAnnotation> keyValues = imageCompanion.createMapAnnotations();
        List<TagAnnotation> tags = imageCompanion.createTagAnnotations();
        if(keyValues != null && !keyValues.isEmpty()) {
            imageKVPsMap.put(imageId, keyValues);
        }
        if(tags != null && !tags.isEmpty()) {
            imageTagsMap.put(imageId, tags);
        }

        if(this.instrument == null && image.getLinkedInstrument() != null){
            setInstrument(image.getLinkedInstrument());
        }

        globalImageIndex++;
        return imageId;
    }

    /**
     * Set the instrument object related to the acquisition
     *
     * @param instrument
     */
    private void setInstrument(Instrument instrument){
        String instrumentId = MetadataTools.createLSID("Instrument", instrumentIndex);
        instrument.setID(instrumentId);
        this.instrument = instrument;
        IJLogger.info(instrumentId+" created and set for all images");
    }

    /**
     * read images and metadata, build a companion.ome file and save in the image folder.
     *
     * @param parentPath path to the destination folder
     * @param filename name of the companion.ome file
     *
     * @throws Exception
     */
    protected String buildCompanionFromImageFolder(String parentPath, String filename) throws Exception {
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
        String companionPath = parentPath + File.separator + filename + ".companion.ome";
        try(OutputStream outputStream = new FileOutputStream(companionPath)){
            IJLogger.info("Writing the companion.ome file...");
            outputStream.write(CompanionFileGenerator.asString(document).getBytes());
            IJLogger.info("companion.ome file saved in "+companionPath);
            return companionPath;
        } catch(Exception e){
            e.printStackTrace();
            throw e;
        }
    }

    /**
     * create the full XML metadata (plate, images, channels, annotations....)
     */
    private void build() {
        IJLogger.info("Building companion.ome file...");
        // create a new OME-XML metadata instance
        ome = new OME();

        // create a new structured annotation node (for key-values, tags...)
        annotations = new StructuredAnnotations();

        if(instrument != null) {
            ome.addInstrument(instrument);
            IJLogger.info(instrument.getID()+" added to the companion.ome file...");
        }

        // create Plates node
        if(plateMap.isEmpty()) {
            throw new RuntimeException("You first need to set the plate by calling setPlate() method");
        }
        plateMap.forEach((plateId, plate)->{

            List<MapAnnotation> kvps = new ArrayList<>();
            if(plateKVPsMap.containsKey(plateId)) {
                kvps = plateKVPsMap.get(plateId);
            }

            ome.addPlate(makePlate(plate, plateId, kvps));
            IJLogger.info(plateId+" added to the companion.ome file...");
        });

        for (String imageId : imageMap.keySet()) {
            Image image = imageMap.get(imageId);

            List<MapAnnotation> kvps = new ArrayList<>();
            if(imageKVPsMap.containsKey(imageId)) {
                kvps = imageKVPsMap.get(imageId);
            }

            List<TagAnnotation> tags = new ArrayList<>();
            if(imageTagsMap.containsKey(imageId)) {
                tags = imageTagsMap.get(imageId);
            }

            // create an Image node in the ome-xml
            ome.addImage(makeImage(image, instrument, kvps, tags));
            IJLogger.info(imageId+" added to the companion.ome file...");
        }

        // add annotation nodes
        ome.setStructuredAnnotations(annotations);
    }

    /**
     * create an image xml-element, populated with annotations, channel, pixels and path elements
     *
     * @param image the Image object to convert
     * @param instrument the Instrument object used to acquire the image
     * @param keyValues the list of KVPs to link to the current image
     * @param tags the list of tags to link to the current image
     * @return Image xml-element
     */
    private Image makeImage(Image image, Instrument instrument, List<MapAnnotation> keyValues, List<TagAnnotation> tags) {
        int currentSize = annotations.sizeOfTagAnnotationList();
        for(TagAnnotation tagAnnotation: tags) {
            tagAnnotation.setID(MetadataTools.createLSID("TagAnnotation", currentSize++));
            annotations.addTagAnnotation(tagAnnotation);
            image.linkAnnotation(tagAnnotation);
        }

        currentSize = annotations.sizeOfMapAnnotationList();
        for(MapAnnotation mapAnnotation: keyValues) {
            mapAnnotation.setID(MetadataTools.createLSID("MapAnnotation:", currentSize++));
            annotations.addMapAnnotation(mapAnnotation); // add the KeyValues to the general structured annotation element
            image.linkAnnotation(mapAnnotation);
        }

        if(instrument != null) {
            image.linkInstrument(instrument);
        }

        return image;
    }


    /**
     * create a Plate xml-element, populated with wells and their attributes
     *
     * @param plate the Plate object to convert
     * @param plateId the plate id
     * @return Plate xml-element
     */
    private Plate makePlate(Plate plate, String plateId, List<MapAnnotation> keyValues) {
        List<String> plateAcquisitionIds = platePlateAcquisitionMap.get(plateId);

        // for each image (one image per well)
        for (String imageId : imageMap.keySet()) {
            String plateAcquisitionId = imagePlateAcquisitionMap.get(imageId);

            if (plateAcquisitionIds.contains(plateAcquisitionId)) {
                PlateAcquisition plateAcquisition = plateAcquisitionMap.get(plateAcquisitionId);

                String wellId = imageWellMap.get(imageId);
                Well well = wellMap.get(wellId);

                if (!plateWellMap.containsKey(plateId)) {
                    List<String> wellList = new ArrayList<>();
                    wellList.add(wellId);
                    plateWellMap.put(plateId, wellList);
                    plate.addWell(well);
                } else {
                    List<String> wellList = plateWellMap.get(plateId);
                    if (!wellList.contains(wellId)) {
                        wellList.add(wellId);
                        plateWellMap.put(plateId, wellList);
                        plate.addWell(well);
                    }
                }

                // Create <WellSample/>
                String[] wellIndexParts = parseLSID(wellId);
                int plateIndex = DataTools.parseInteger(wellIndexParts[1]);
                int wellIndex = DataTools.parseInteger(wellIndexParts[2]);
                String wellUniqueIndex = plateIndex + LSID_SEPARATOR + wellIndex;
                int wellSampleIndex = wellWellSampleIdsMap.get(wellUniqueIndex);

                WellSample sample = new WellSample();
                sample.setID(MetadataTools.createLSID("WellSample", plateIndex, wellIndex, wellSampleIndex));
                sample.setIndex(new NonNegativeInteger(this.globalWellSampleIndex++));
                wellWellSampleIdsMap.put(wellUniqueIndex, ++wellSampleIndex);

                // link the wellSample to the current image
                sample.linkImage(imageMap.get(imageId));
                imageMap.get(imageId).linkWellSample(sample);

                // link the position of the image in the plate map
                if(imageMap.get(imageId).getPixels().sizeOfPlaneList() > 0){
                    Plane plane = imageMap.get(imageId).getPixels().getPlane(0);
                    if(plane.getPositionX() != null && plane.getPositionY() != null){
                        sample.setPositionX(plane.getPositionX());
                        sample.setPositionY(plane.getPositionY());
                    }
                }

                // link the well sample to the plate acquisition
                sample.linkPlateAcquisition(plateAcquisition);
                plateAcquisition.linkWellSample(sample);

                // Put <WellSample/> under <Well/>
                well.addWellSample(sample);
            }
        }

        int currentSize = annotations.sizeOfMapAnnotationList();
        for(MapAnnotation mapAnnotation: keyValues) {
            mapAnnotation.setID(MetadataTools.createLSID("MapAnnotation", currentSize++));
            annotations.addMapAnnotation(mapAnnotation); // add the KeyValues to the general structured annotation element
            plate.linkAnnotation(mapAnnotation);
        }

        return plate;
    }

    /**
     * convert the XML metadata document into string
     *
     * @param document
     * @return
     *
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

    private static String[] parseLSID(String lsid) {
        return lsid.split(LSID_SEPARATOR);
    }
}
