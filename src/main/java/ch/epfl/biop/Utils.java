package ch.epfl.biop;

import ch.epfl.biop.bdv.img.omero.OmeroHelper;
import com.google.common.io.Files;
import fr.igred.omero.Client;
import fr.igred.omero.repository.ImageWrapper;
import net.imagej.omero.OMEROSession;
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
