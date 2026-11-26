package ch.epfl.biop;

import ch.epfl.biop.bdv.img.omero.OmeroHelper;
import ch.epfl.biop.hcs.companion.PlaneCompanion;
import ch.epfl.biop.hcs.companion.PlateGenerator;
import com.google.common.io.Files;
import fr.igred.omero.Client;
import fr.igred.omero.repository.ImageWrapper;
import loci.formats.FormatException;
import loci.formats.IFormatReader;
import loci.formats.Memoizer;
import loci.formats.MetadataTools;
import loci.formats.meta.IMetadata;
import net.imagej.omero.OMEROSession;
import ome.xml.meta.OMEXMLMetadataRoot;
import ome.xml.model.Image;
import ome.xml.model.MapAnnotation;
import ome.xml.model.MapPair;
import ome.xml.model.TagAnnotation;
import omero.gateway.Gateway;
import omero.gateway.LoginCredentials;
import omero.gateway.exception.DSAccessException;
import omero.gateway.exception.DSOutOfServiceException;
import omero.gateway.model.DataObject;
import org.scijava.Context;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

public class Utils {

    /**
     * Get or create the OMERO session object to handle the OMERO connection
     *
     * @param client
     * @param context
     * @param host
     * @param port
     * @return
     */
    public static boolean connectToOmero(Client client, Context context, String host, int port){
        OMEROSession OmeroSession = null;
        try {
            OmeroSession = OmeroHelper.getGatewayAndSecurityContext(context, host);
        } catch (Exception e) {
            IJLogger.error("Cannot connect to OMERO", e);
            IJLogger.showErrorMessage("OMERO connections", "OMERO connection fails. Please check host, port and credentials");
            return false;
        }

        assert OmeroSession!=null;

        try {
            // get the current session ID
            Gateway gateway = OmeroSession.getGateway();
            String sessionID = gateway.getSessionId(OmeroSession.getExperimenter());

            // connect a simple-omero-client object to the current omero session
            LoginCredentials loginCredentials = new LoginCredentials(sessionID, sessionID, host, port);
            client.connect(loginCredentials);
            IJLogger.info("Connected to "+OmeroSession.getSecurityContext().getServerInformation().getHost());
            return true;
        } catch (DSOutOfServiceException e) {
            IJLogger.error("Cannot connect to OMERO", e);
            IJLogger.showErrorMessage("OMERO connections", "OMERO connection fails. Please check host, port and credentials");
            return false;
        }
    }


    public static void moveImagesOutsideFolders(File directory, Map<String, List<String>> omeroFolders) throws IOException {
        Map<String, Integer> imageNameList = new HashMap<>();

        // list all downloaded filesets
        for(File fileset: directory.listFiles()){
            File[] images = fileset.listFiles();
            if(images != null){

                // list images within the fileset
                for(File image: images){
                    String imageName = image.getName();
                    String finalImageName = "";

                    // check if images has the same name. If yes, add an index before moving
                    if(imageNameList.containsKey(imageName)){
                        int idx = imageNameList.get(imageName) + 1;
                        String nameWithoutExtension = imageName.split("\\.")[0];
                        finalImageName = imageName.replace(nameWithoutExtension, nameWithoutExtension + "_" + idx);
                        imageNameList.put(imageName, idx);
                    }else{
                        finalImageName = imageName;
                        imageNameList.put(imageName, 0);
                    }

                    // move the file to the destination
                    File destination = directory;
                    if(omeroFolders.containsKey(fileset.getName())){
                        String omeroHierarchy = String.join(File.separator, omeroFolders.get(fileset.getName()));
                        destination = new File(directory.getAbsolutePath() + File.separator + omeroHierarchy);
                        if(!destination.exists()){
                            destination.mkdirs();
                        }
                    }

                    IJLogger.info("Moving "+fileset.getName()+"/"+imageName+" to "+
                            directory.toURI().relativize(destination.toURI()).getPath()+finalImageName+"...");
                    destination = new File(destination, finalImageName);
                    Files.move(image, destination);
                }

                // delete fileset directory
                File[] remainingImages = fileset.listFiles();
                if(remainingImages != null && remainingImages.length == 0){
                    IJLogger.info("Deleting "+fileset.getName()+"...");
                    if(!fileset.delete()){
                        IJLogger.error("Cannot delete "+fileset.getName());
                    }
                }
            }
        }
    }

    public static List<Long> parseIds(Client omeroClient, String url) {
        List<Long> omeroIds = new ArrayList<>();

        // parse url
        if (url.contains(Constants.URL.SCHEME)) {
            omeroIds.addAll(parseURL(omeroClient, url));
        } else {
            throw new RuntimeException("The URL '"+url+"' is not correct. Please check that " +
                    "it is a valid OMERO URL.");
        }

        return omeroIds;
    }

    private static List<Long> parseURL(Client omeroClient, String url) {
        String[] tokens = url.split(Constants.URL.QUERY);
        List<Long> imageIds = new ArrayList<>();

        // check if url is correctly formatted
        if(tokens.length > 1){
            String imageTokenIds = tokens[1];
            // split multiple ids
            String[] imageTokensArray = imageTokenIds.split("\\"+Constants.URL.IMAGE_SEPARATOR);
            long groupId = -1;
            for(String imageToken:imageTokensArray) {
                String[] nameIdToken = imageToken.split(Constants.URL.ID_SEPARATOR);

                // check if the URL is compatible with supported types (images, dataset and project)
                switch (nameIdToken[0]){
                    case Constants.URL.PROJECT:
                        try{
                            // extract the OMERO id of the well
                            long projectId = Long.parseLong(nameIdToken[1]);
                            if(groupId < 0) groupId = checkAndSwitchGroup(omeroClient, "ProjectData", projectId);

                            imageIds.addAll(omeroClient.getProject(projectId)
                                    .getImages(omeroClient)
                                    .stream()
                                    .map(ImageWrapper::getId)
                                    .collect(Collectors.toList())
                            );
                        } catch (DSOutOfServiceException | DSAccessException | ExecutionException e) {
                            throw new RuntimeException("Error while retrieving the group id of the current dataset "+nameIdToken[1], e);
                        }
                        break;

                    case Constants.URL.DATASET:
                        try {
                            // extract the OMERO id of the images within the dataset
                            long datasetId = Long.parseLong(nameIdToken[1]);
                            if(groupId < 0) groupId = checkAndSwitchGroup(omeroClient, "DatasetData", datasetId);

                            imageIds.addAll(omeroClient.getDataset(datasetId)
                                    .getImages()
                                    .stream()
                                    .map(ImageWrapper::getId)
                                    .collect(Collectors.toList())
                            );
                        } catch (DSOutOfServiceException | DSAccessException | ExecutionException e) {
                            throw new RuntimeException("Error while retrieving the group id of the current dataset "+nameIdToken[1], e);
                        }
                        break;

                    case Constants.URL.IMAGE:
                        try {
                            // extract the OMERO id of the image
                            long imageId = Long.parseLong(nameIdToken[1]);
                            if(groupId < 0) groupId = checkAndSwitchGroup(omeroClient, "ImageData", imageId);

                            imageIds.add(imageId);
                        } catch (NumberFormatException e) {
                            throw new RuntimeException("The ID " + nameIdToken[1] + " is not correct. Please check that " +
                                    "it does not contains any letters or special characters", e);
                        } catch (DSOutOfServiceException | DSAccessException | ExecutionException e) {
                            throw new RuntimeException("Error while retrieving the group id of the current image "+nameIdToken[1], e);
                        }
                        break;
                    default:
                        throw new RuntimeException(nameIdToken[0]+" is not supported. Only images, datasets & projects are supported");
                }
            }
        }else{
            throw new RuntimeException("The give URL '" + url + "' does not correspond to the URL of an OMERO image");
        }
        return imageIds;
    }

    private static Long checkAndSwitchGroup(Client client, String dataType, Long dataId)
            throws ExecutionException, DSOutOfServiceException, DSAccessException {
        // get the group ID and switch context to that group
        DataObject img = client.getBrowseFacility().findObject(client.getCtx(), dataType, dataId, true);
        long groupId = img.getGroupId();

        if(groupId > 0) {
            if (client.getCurrentGroupId() != groupId)
                client.switchGroup(groupId);
        }
        return groupId;
    }

    public static Map<String, PlateGenerator.ImageWithMetadata> readOMEImage(Map<String, PlaneCompanion> planeCompanionMap){
        // read the image files with BioFormats reader and collect their Image object and global metadata
        return planeCompanionMap.entrySet().parallelStream()
                .map(plane -> {
                    try (IFormatReader reader = getNewReader(plane.getValue().getFile().getAbsolutePath())) {
                        IMetadata omexmlMetadata = (IMetadata) reader.getMetadataStore();
                        OMEXMLMetadataRoot root = (OMEXMLMetadataRoot) omexmlMetadata.getRoot();

                        // read the Image
                        Image image = root.getImage(0);

                        // read the metadata
                        Map<String, String> globalMetadataMap = reader.getGlobalMetadata()
                                .entrySet()
                                .stream()
                                .collect(Collectors.toMap(Map.Entry::getKey, e -> e.getValue().toString()));

                        return new AbstractMap.SimpleEntry<>(plane.getKey(), new PlateGenerator.ImageWithMetadata(image, globalMetadataMap));
                    } catch (Exception e) {
                        e.printStackTrace();
                        return new AbstractMap.SimpleEntry<String, PlateGenerator.ImageWithMetadata>(null, null);
                    }
                })
                .filter(entry -> entry.getValue() != null)
                .collect(Collectors.toConcurrentMap(
                        AbstractMap.SimpleEntry::getKey,
                        AbstractMap.SimpleEntry::getValue
                ));
    }


    /**
     * Add new key-value pairs to the given map, in the given namespace
     * Default namespace if null: openmicroscopy.org/omero/client/mapAnnotation
     *
     * @param kvps
     * @param namespace
     */
    public static void populateKVPMap(Map<String, Map<String, String>> kvpsMapByNS, Map<String, String> kvps, String namespace) {
        if(namespace == null) {
            namespace = "openmicroscopy.org/omero/client/mapAnnotation";
        }
        if (kvpsMapByNS.containsKey(namespace)) {
            Map<String, String> kvp = kvpsMapByNS.get(namespace);
            kvp.putAll(kvps);
            kvpsMapByNS.put(namespace, kvp);
        }else{
            kvpsMapByNS.put(namespace, kvps);
        }
    }


    /**
     * Transform the key-values into a list of MapAnnotation objects,
     * compatible with a companion.ome file
     * Create <MapAnnotations/> tag
     *
     * @param kvpsMapByNS Map of key-value pairs sorted by namespace
     *
     * @return
     */
    public static List<MapAnnotation> createMapAnnotations(Map<String, Map<String, String>> kvpsMapByNS){
        List<MapAnnotation> mapAnnotationList = new ArrayList<>();

        for(String namespace : kvpsMapByNS.keySet()) {
            List<MapPair> kvp = new ArrayList<>();
            Map<String, String> kvpByNS = kvpsMapByNS.get(namespace);
            for(String kvpKey: kvpByNS.keySet()){
                kvp.add(new MapPair(kvpKey, kvpByNS.get(kvpKey)));
            }
            MapAnnotation mapAnnotation = new MapAnnotation();
            mapAnnotation.setNamespace(namespace);
            mapAnnotation.setValue(kvp);
            mapAnnotationList.add(mapAnnotation);
        }

        return mapAnnotationList;
    }


    /**
     * Transform the tags into a list of TagAnnotation objects,
     * compatible with a companion.ome file
     * Create <TagAnnotations/> for tags
     *
     * @param tags list of tags
     *
     * @return
     */
    public static  List<TagAnnotation> createTagAnnotations(List<String> tags){
        List<TagAnnotation> tagAnnotationList = new ArrayList<>();

        for(String tag : tags) {
            TagAnnotation tagAnnotation = new TagAnnotation();
            tagAnnotation.setValue(tag);
            tagAnnotationList.add(tagAnnotation);
        }

        return tagAnnotationList;
    }


    /**
     * Initializes the reader for this series and makes sure to use Memoization
     *
     * @param id the String path to the xml file
     * @return a BioFormats Reader with memoization
     * @throws IOException     an error while reading the data
     * @throws FormatException and error regarding the data's format
     */
    /**
     * get BioFormats reader This reader has access to
     * all image metadata.
     *
     * @param dataLocation image's path
     * @return BioFormats reader
     */
    public static IFormatReader getNewReader(String dataLocation) {
        IFormatReader reader = new loci.formats.ImageReader();
        reader.setFlattenedResolutions(false);

        Memoizer memo = new Memoizer(reader);

        // get OMEXML-metadata
        final IMetadata omeMetaIdxOmeXml = MetadataTools.createOMEXMLMetadata();
        memo.setMetadataStore(omeMetaIdxOmeXml);

        try {
            memo.setId(dataLocation); // take some time
            memo.setSeries(0); // because one opener per serie
        } catch (FormatException | IOException e) {
            e.printStackTrace();
        }
        return memo;
    }


    /**
     * Generate the current date and hour in the format aaaammdd-hhHmmMss
     * @return
     */
    public static String getCurrentDateAndHour(){
        LocalDateTime localDateTime = LocalDateTime.now();
        LocalTime localTime = localDateTime.toLocalTime();
        LocalDate localDate = localDateTime.toLocalDate();
        return String.valueOf(localDate.getYear())+
                (localDate.getMonthValue() < 10 ? "0"+localDate.getMonthValue():localDate.getMonthValue()) +
                (localDate.getDayOfMonth() < 10 ? "0"+localDate.getDayOfMonth():localDate.getDayOfMonth())+"-"+
                (localTime.getHour() < 10 ? "0"+localTime.getHour():localTime.getHour())+"h"+
                (localTime.getMinute() < 10 ? "0"+localTime.getMinute():localTime.getMinute())+"m"+
                (localTime.getSecond() < 10 ? "0"+localTime.getSecond():localTime.getSecond());

    }
    public static String getErrorStackTraceAsString(Exception e){
        return Arrays.stream(e.getStackTrace()).map(StackTraceElement::toString).reduce("",(a, b)->a + "     at "+b+"\n");
    }
}
