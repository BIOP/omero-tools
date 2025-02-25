package ch.epfl.biop.ome.companion;

import ome.xml.model.MapPair;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 *
 * Useful links :
 * https://www.javatpoint.com/how-to-read-xml-file-in-java
 * https://stackoverflow.com/questions/11560173/how-can-i-read-xml-attributes-using-java
 *
 */

/**
 * XML or companion.ome file structure
 *
 * <?xml version="1.0" encoding="utf-8"?>
 * <node0 attribute0="2" attribute1="false">
 *   <node0:0>
 *     <node0:0:0>
 *       <node0:0:0:0 attribute0="txt1" attribute1="cond0" attribute2="cond1" attribute3="color0" />
 *       <node0:0:0:1 attribute0="txt2" attribute1="cond2" attribute2="cond3" attribute3="color1" />
 *     </node0:0:0>
 *   </node0:0>
 *   <node0:1>
 *     <node0:1:0>
 *       <node0:1:0:0 attribute0="0" attribute1="0">
 *         <node0:1:0:0:0>
 *           <node0:1:0:0:0:0 attribute0="txt1">
 *             <node0:1:0:0:0:0:0 attribute0="txt1" attribute1="cond0" attribute2="cond1" attribute3="color0" />
 *           </node0:1:0:0:0:0>
 *         </node0:1:0:0:0>
 *       </node0:1:0:0>
 *     </node0:1:0>
 *   </node0:1>
 * </node0>
 */

/**
 *
 * Example xml file corresponding to plate map for drug condition:
 * src/Ressources/xmlExample.xml
 *
 */


/**
 * This class aims at reading a .xml-like file and extract information (i.e. attributes)
 */
public class XMLParser {

    public static void main(String argv[])
    {
        parseXML("src/Ressources/xmlExample.xml");
    }

    /**
     * Read a xml-like file and extract attributes from nodes.
     * Each attribute is transformed to a keyValue pair.
     *
     * @param xmlPath
     * @return
     */
    public static Map<String, List<MapPair>> parseXML(String xmlPath){
        Map<String, List<MapPair>> drugConditionsPerWell = new HashMap<>();

        // list of node's attributes to look at
        final String typeAttribute = "type";
        final String displayNameAttribute = "displayName";
        final String colorAttribute = "colorArgb";
        final String rowAttribute = "row";
        final String columnAttribute = "col";

        // list of nodes to look at
        final String wellNode = "well";
        final String itemsMode = "items";
        final String wellItemNode = "wellItem";
        final String referenceItemNode = "referenceItem";

        try {
            // create a document
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();

            // read the xml file
            Document doc = dBuilder.parse(new File(xmlPath));
            doc.getDocumentElement().normalize();

            // get all nodes named "well" from the DOCUMENT (including those which might be nested)
            // Be careful to not get nodes like "referenceItemNode" with this method ; it will output 100 nodes (not only the first 4th)
            NodeList wellList = doc.getElementsByTagName(wellNode);

            for(int i = 0; i < wellList.getLength(); i++) {
                // get the well node
                Node well = wellList.item(i);

                // extract well attributes
                String row = well.getAttributes().getNamedItem(rowAttribute).getTextContent();
                String col = well.getAttributes().getNamedItem(columnAttribute).getTextContent();
                String wellNumber = convertNumberToLetter(Integer.parseInt(row)) + col;

                // extract child nodes from well node (items under well, wellItem under items and referenceItem under wellItem)
                if(well instanceof Element) {
                    Node items = ((Element) well).getElementsByTagName(itemsMode).item(0);
                    if(items instanceof Element) {
                        Node wellItem = ((Element) items).getElementsByTagName(wellItemNode).item(0);
                        if(wellItem instanceof Element) {
                            Node referenceItem = ((Element) wellItem).getElementsByTagName(referenceItemNode).item(0);

                            // read referenceItem node's attributes and extract them as hashmaps
                            List<MapPair> drugConditions = new ArrayList<>();
                            drugConditions.add(new MapPair(typeAttribute, referenceItem.getAttributes().getNamedItem(typeAttribute).getTextContent()));
                            drugConditions.add(new MapPair(displayNameAttribute, referenceItem.getAttributes().getNamedItem(displayNameAttribute).getTextContent()));
                            drugConditions.add(new MapPair(colorAttribute, referenceItem.getAttributes().getNamedItem(colorAttribute).getTextContent()));

                            drugConditionsPerWell.put(wellNumber, drugConditions);
                        }
                    }
                }
            }
            return drugConditionsPerWell;
        } catch (Exception e) {
            e.printStackTrace();
            return new HashMap<>();
        }
    }



    /**
     * convert numeric well position to alphanumeric position
     *
     * @param number numeric well row position
     * @return alphanumeric well row position
     */
    private static String convertNumberToLetter(int number){
        switch(number){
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
            default: return "";
        }
    }
}
