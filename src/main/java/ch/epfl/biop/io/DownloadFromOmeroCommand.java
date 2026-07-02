package ch.epfl.biop.io;


import ch.epfl.biop.IJLogger;
import ch.epfl.biop.Utils;
import fr.igred.omero.Client;
import fr.igred.omero.repository.DatasetWrapper;
import fr.igred.omero.repository.ImageWrapper;
import fr.igred.omero.repository.ProjectWrapper;
import net.imagej.ImageJ;
import omero.gateway.model.ImageData;
import org.scijava.command.Command;
import org.scijava.plugin.Parameter;
import org.scijava.plugin.Plugin;
import org.scijava.widget.FileWidget;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Plugin(type = Command.class, menuPath = "Plugins>OMERO>Download from OMERO")
public class DownloadFromOmeroCommand implements Command {

    final private Client client = new Client();

    @Parameter(
            label = "OMERO host"
    )
    String host = "omero-server.epfl.ch";
    @Parameter(
            label = "Enter your username"
    )
    String username;
    @Parameter(
            label = "Enter your password",
            style = "password",
            persist = false
    )
    String password;
    int port = 4064;

    @Parameter(
            label = "Object(s) URL (images, datasets or projects)",
            persist = false
    )
    String url;

    @Parameter(label = "Save directory", style = FileWidget.DIRECTORY_STYLE, callback = "checkFile")
    File saveDirectory = new File(System.getProperty("user.home") + File.separator);

    @Override
    public void run() {

        if (!Utils.connectToOmero(this.client, this.host, this.port, this.username, this.password.toCharArray())) {
            this.password = null;
            IJLogger.error("Not connected to OMERO");
            IJLogger.info("Stopping there");
            return;
        }

        try {
            this.password = null;
            List<Long> imageIds = Utils.parseIds(this.client, this.url);
            if(imageIds.isEmpty()){
                IJLogger.error("No images to process");
                IJLogger.info("Stopping there");
            }else{
                // get the group ID and switch context to that group
                ImageData img = (ImageData) this.client.getBrowseFacility().findObject(this.client.getCtx(), "ImageData", imageIds.get(0), true);
                long groupId = img.getGroupId();

                if(groupId > 0) {
                    if (this.client.getCurrentGroupId() != groupId)
                        this.client.switchGroup(groupId);
                }

                // create a new directory to download images
                File downloadFolder = new File(this.saveDirectory.getAbsolutePath(), "omero-download");
                if(!downloadFolder.exists()){
                    downloadFolder.mkdir();
                }


                Map<String, List<String>> fileset2OmeroFolders = new HashMap<>();
                for(long imageId: imageIds) {
                    // get the image
                    ImageWrapper imageWrapper = this.client.getImage(imageId);

                    // download the image
                    IJLogger.info("Downloading image '" + imageWrapper.getName() + "': "+imageWrapper.getId());
                    List<File> files = imageWrapper.download(this.client, downloadFolder.getAbsolutePath());

                    // get the parent dataset
                    List<DatasetWrapper> parentDatasets = imageWrapper.getDatasets(this.client);
                    List<String> omeroFolders = new ArrayList<>();
                    String parentDatasetName = "orphanedImages";
                    if(!parentDatasets.isEmpty()){
                        parentDatasetName = parentDatasets.get(0).getName();

                        // get the parent project
                        List<ProjectWrapper> parentProjects = parentDatasets.get(0).getProjects(this.client);
                        if(!parentProjects.isEmpty()){
                            omeroFolders.add(parentProjects.get(0).getName());
                        }
                    }
                    omeroFolders.add(parentDatasetName);

                    if(!files.isEmpty()){
                        fileset2OmeroFolders.put(files.get(0).getParentFile().getName(), omeroFolders);
                    }
                }

                //move the images outside the fileset folders, with the right OMERO hierarchy
                Utils.moveImagesOutsideFolders(downloadFolder, fileset2OmeroFolders);
            }
        } catch (Exception e) {
            IJLogger.error("An error has occurred", e);
        } finally {
            if(this.client.isConnected()) {
                this.client.disconnect();
                IJLogger.info("Disconnected from "+this.host);
            }
        }
    }


    /**
     * check that the selected directory is actually existing or not
     */
    public void checkFile(){
       if(!this.saveDirectory.exists()){
           IJLogger.showErrorMessage("File not found", "The directory "+this.saveDirectory.getAbsolutePath()+" doesn't exist.");
           this.saveDirectory = new File(System.getProperty("user.home") + File.separator);
       }
    }

    public static void main(String... args){
        final ImageJ ij = new ImageJ();
        ij.ui().showUI();
    }
}
