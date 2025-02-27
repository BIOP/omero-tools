import ij.CompositeImage;
import ij.IJ;
import ij.ImagePlus;
import ij.process.LUT;
import loci.formats.FormatException;
import loci.formats.IFormatReader;
import loci.formats.Memoizer;
import loci.formats.MetadataTools;
import loci.formats.meta.IMetadata;
import ome.units.UNITS;
import ome.units.quantity.Length;
import ome.xml.meta.OMEXMLMetadataRoot;
import ome.xml.model.enums.DimensionOrder;
import ome.xml.model.enums.PixelType;
import ome.xml.model.primitives.Color;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * ImageReader class aims at reading images from a folder, as well as reading its metadata.
 * It uses BioFormats reader and, for the case of composite images, ImageJ reader.
 *
 * It only reads images inside a folder. All images must have the same metadata (XYCZT, pixel type, colors...)
 * Metadata are extracted from the first read image.
 *
 */
public class ImageReader {

    private  Integer SIZE_X = 512;
    private  Integer SIZE_Y = 512;
    private  Integer SIZE_Z = 1;
    private  Integer SIZE_C = 1;
    private  Integer SIZE_T = 1;
    private Integer PLATECOUNT = 1;
    private DimensionOrder DIMENSION_ORDER = DimensionOrder.XYCZT;
    private PixelType PIXEL_TYPE = PixelType.UINT16;
    private Length pixelSizeX = new Length(1, UNITS.PIXEL);
    private Length pixelSizeY = new Length(1, UNITS.PIXEL);
    private Color[] CHANNEL_COLORS = new Color[]{};
    private OMEXMLMetadataRoot root = null;

    public ImageReader(){

    }

    /**
     * get BioFormats reader This reader has access to
     * all image metadata.
     *
     * @param dataLocation image's path
     * @return BioFormats reader
     */
    private static IFormatReader getNewReader(String dataLocation) {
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
     * Read images in a parent folder.
     * All images must be .tif images.
     * All images should have the same characteristics (size XYCZT, pixel type, colors).
     * Extract metadata from the first image
     *
     * @param path parent folder
     * @return the list of image's name
     */
    public  List<String> readImages(String path){
        // list file in the parent folder
        File parent = new File(path);
        File[] children = parent.listFiles();
        if(children == null)
            return Collections.emptyList();

        // filter only tif images
        List<File> childrenList = Arrays.stream(children).filter(e -> e.getName().endsWith(".tif") || e.getName().endsWith(".tiff")).collect(Collectors.toList());

        // open BioFormats reader and extract metadata
        try (IFormatReader reader = getNewReader(childrenList.get(0).getAbsolutePath())) {
            SIZE_C = reader.getSizeC();
            SIZE_T = reader.getSizeT();
            SIZE_Z = reader.getSizeZ();
            SIZE_X = reader.getSizeX();
            SIZE_Y = reader.getSizeY();
            PLATECOUNT = SIZE_C * SIZE_T * SIZE_Z;

            IMetadata omexmlMetadata = (IMetadata) reader.getMetadataStore();
            root = (OMEXMLMetadataRoot) (omexmlMetadata.getRoot());

            omexmlMetadata.getChannelName(0, 0);
            PIXEL_TYPE = omexmlMetadata.getPixelsType(0);
            DIMENSION_ORDER = DimensionOrder.valueOf(reader.getDimensionOrder());
            pixelSizeX = omexmlMetadata.getPixelsPhysicalSizeX(0);
            pixelSizeY = omexmlMetadata.getPixelsPhysicalSizeY(0);

           /* Color[] channelColors = new Color[SIZE_C];

            // read image with ImageJ to get the correct color for channels
            // TODO see why we cannot have access to channel color with bioformats
            // https://github.com/BIOP/bigdataviewer-image-loaders/issues/8
            ImagePlus imp = IJ.openVirtual(childrenList.get(0).getAbsolutePath());
            for(int i = 0; i < SIZE_C; i++) {
                // get color with bioformats reader
                channelColors[i] = omexmlMetadata.getChannelColor(0, i);

                // get color with ImageJ reader of composite images
                if(channelColors[i] == null && imp instanceof CompositeImage) {
                    LUT lut = ((CompositeImage) imp).getChannelLut(i + 1);
                    int ind = lut.getMapSize() - 1;
                    java.awt.Color javaColor = new java.awt.Color(lut.getRGB(ind));
                    channelColors[i] = new Color(javaColor.getRed(), javaColor.getGreen(), javaColor.getBlue(), 255);
                }
            }

            CHANNEL_COLORS = channelColors;*/
        }
        catch(Exception e){
            e.printStackTrace();
        }


        // open BioFormats reader and extract metadata
       /* List<String> channels = new ArrayList<>();
        if(channels.isEmpty()) {
            try (IFormatReader reader = getNewReader(childrenList.get(0).getAbsolutePath())) {
                IMetadata omexmlMetadata = (IMetadata) reader.getMetadataStore();

                int nChannels = omexmlMetadata.getChannelCount(0);
                for (int i = 0; i < nChannels; i++)
                    channels.add(omexmlMetadata.getChannelName(0, i));
            } catch (Exception e) {
                e.printStackTrace();
            }

            // remove .bfmemo files, generated when opening the reader
            File[] bfmemo = parent.listFiles();
            if (bfmemo != null && bfmemo.length > 0)
                Arrays.stream(bfmemo).filter(e -> e.getName().contains(".bfmemo")).collect(Collectors.toList()).forEach(File::delete);
        }*/

        // remove .bfmemo files, generated when opening the reader
        File[] bfmemo = parent.listFiles();
        if (bfmemo != null && bfmemo.length > 0)
            Arrays.stream(bfmemo).filter(e -> e.getName().contains(".bfmemo")).collect(Collectors.toList()).forEach(File::delete);

        // filter image names
        return childrenList.stream().sorted(Comparator.naturalOrder()).map(File::getName).collect(Collectors.toList());
    }

    /** getters */
    public  int getSizeX(){return SIZE_X;}
    public  int getSizeY(){return SIZE_Y;}
    public  int getSizeC(){return SIZE_C;}
    public  int getSizeZ(){return SIZE_Z;}
    public  int getSizeT(){return SIZE_T;}
    public  int getPlateCount(){return PLATECOUNT;}
    public  DimensionOrder getDimensionOrder(){return DIMENSION_ORDER;}
    public  PixelType getPixelType(){return PIXEL_TYPE;}
    public  Length getPixelSizeX(){return pixelSizeX;}
    public  Length getPixelSizeY(){return pixelSizeY;}
    public  Color[] getChannelColors(){return CHANNEL_COLORS;}
    public OMEXMLMetadataRoot getMetadata(){return root;}
}
