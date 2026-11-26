package ch.epfl.biop.hcs.companion;

public class testXCDEReader {


    //public static String xcdePath = "E:/MolDev IXM data test for Rémy/NoZslices/DemoPlate/DemoPlate.xdce";
    public static String xcdePath = "E:/MolDev IXM data test for Rémy/MixSingleSliceAndZslicesAndProjection/DemoPlate/DemoPlate.xdce";

    /**
     * Test to check if the parsing of the Operetta XML is correct
     * @param args Not used
     * @throws Exception If something goes wrong in the OME XML parsing
     */
    public static void main(String... args) throws Exception {
        build();
    }

    public static void build() throws Exception {
        MetaXpressXCDEReader reader = new MetaXpressXCDEReader();
        reader.initFile(xcdePath);
    }

}
