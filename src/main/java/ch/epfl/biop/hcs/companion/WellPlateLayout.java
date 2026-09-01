package ch.epfl.biop.hcs.companion;

import ome.xml.model.enums.NamingConvention;

/**
 * List the different sizes of supported plates on OMERO
 */
public enum WellPlateLayout {

    WELL_PLATE_2("2-well-plate",
            8,
            12,
            NamingConvention.LETTER,
            NamingConvention.NUMBER),

    WELL_PLATE_4("4-well-plate",
            8,
            12,
            NamingConvention.LETTER,
            NamingConvention.NUMBER),

    WELL_PLATE_6("6-well-plate",
            8,
            12,
            NamingConvention.LETTER,
            NamingConvention.NUMBER),

    WELL_PLATE_8("8-well-plate",
            8,
            12,
            NamingConvention.LETTER,
            NamingConvention.NUMBER),

    WELL_PLATE_12("12-well-plate",
            8,
            12,
            NamingConvention.LETTER,
            NamingConvention.NUMBER),

    WELL_PLATE_24("24-well-plate",
            8,
            12,
            NamingConvention.LETTER,
            NamingConvention.NUMBER),

    WELL_PLATE_48("48-well-plate",
            8,
            12,
            NamingConvention.LETTER,
            NamingConvention.NUMBER),

    WELL_PLATE_96("96-well-plate",
            8,
            12,
            NamingConvention.LETTER,
            NamingConvention.NUMBER),

    WELL_PLATE_384("384-well-plate",
            16,
            24,
            NamingConvention.LETTER,
            NamingConvention.NUMBER),

    WELL_PLATE_1536("1536-well-plate",
            32,
            48,
            NamingConvention.LETTER,
            NamingConvention.NUMBER);

    final String name;
    final int rows;
    final int columns;
    final NamingConvention columnNamingConvention;
    final NamingConvention rowNamingConvention;

    WellPlateLayout(String name, int rows, int columns, NamingConvention rowConv, NamingConvention colConv){
        this.name = name;
        this.rows = rows;
        this.columns = columns;
        this.columnNamingConvention = colConv;
        this.rowNamingConvention = rowConv;
    }
}
