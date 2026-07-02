package ch.epfl.biop.io;


import ch.epfl.biop.Utils;
import ch.epfl.biop.IJLogger;
import fr.igred.omero.Client;
import fr.igred.omero.repository.ImageWrapper;
import ij.ImagePlus;
import net.imagej.ImageJ;
import omero.gateway.model.ImageData;
import org.scijava.command.Command;
import org.scijava.plugin.Parameter;
import org.scijava.plugin.Plugin;
import java.util.List;

@Plugin(type = Command.class, menuPath = "Plugins>OMERO>Import to Fiji")
public class ImportFromOmeroToFijiCommand implements Command {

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

                for(long imageId: imageIds) {
                    ImageWrapper imageWrapper = this.client.getImage(imageId);
                    IJLogger.info("Opening image '" + imageWrapper.getName() + "': "+imageWrapper.getId());
                    ImagePlus imp = imageWrapper.toImagePlus(this.client);
                    imp.show();
                }
            }
        } catch (Exception e) {
            IJLogger.error("An error has occurred", e);
        } finally {
            if(this.client.isConnected()) {
                this.client.disconnect();
                IJLogger.info("Disconnected from OMERO ");
            }
        }
    }

    public static void main(String... args){
        final ImageJ ij = new ImageJ();
        ij.ui().showUI();
    }
}
