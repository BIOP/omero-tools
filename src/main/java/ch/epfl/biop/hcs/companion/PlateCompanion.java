/*-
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
 */
package ch.epfl.biop.hcs.companion;


import ch.epfl.biop.IJLogger;
import ch.epfl.biop.Utils;
import loci.formats.MetadataTools;
import ome.xml.model.MapAnnotation;
import ome.xml.model.Plate;
import ome.xml.model.enums.NamingConvention;
import ome.xml.model.primitives.PositiveInteger;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Friendly class to handle the creation of an ome.model.Plate,
 * used as referenced object in a companion.ome file
 */
public class PlateCompanion {
    private final String name;
    private final NamingConvention columnNamingConvention;
    private final NamingConvention rowNamingConvention;
    private final int rows;
    private final int columns;
    private final String description;
    private final Plate plate;
    private final Map<String, Map<String, String>> kvpsMapByNS;

    /**
     * PlateCompanion Constructor. This constructor is private as you need to use the Builder class
     * to generate the PlateCompanion instance. {@link Builder}
     *
     * @param plate the Plate object if there is one
     * @param name plate name that will appear on OMERO
     * @param columnNamingConvention if rows are indexed by LETTER or NUMBER
     * @param rowNamingConvention if columns are indexed by LETTER or NUMBER
     * @param rows number of rows in the plate
     * @param columns number of columns in the plate
     * @param description plate description that will appear on omero
     * @param kvpsMapByNS           Map of metadata to add on OMERO, in the specified namespace
     */
    private PlateCompanion(Plate plate,
                           String name,
                           NamingConvention columnNamingConvention,
                           NamingConvention rowNamingConvention,
                           int rows,
                           int columns,
                           String description,
                           Map<String, Map<String, String>> kvpsMapByNS){

        this.plate= plate;
        this.name = name;
        this.columnNamingConvention = columnNamingConvention;
        this.rowNamingConvention = rowNamingConvention;
        this.rows = rows;
        this.columns = columns;
        this.description = description;
        this.kvpsMapByNS = kvpsMapByNS;
    }

    /**
     * Transform the current plateCompanion into a Plate object,
     * compatible with a companion.ome file
     *
     * @return the Plate object
     */
    protected Plate createPlate(int id){
        IJLogger.info("Building plate from plate companion...");

        Plate plate;
        if(this.plate != null) {
            plate = this.plate;
        }else{
            plate = new Plate();
        }

        // setup id
        plate.setID(MetadataTools.createLSID("Plate", id));

        if(!this.name.isEmpty()) {
            plate.setName(this.name);
            plate.setDescription(plate.getDescription() == null || plate.getDescription().isEmpty() ? this.name : plate.getDescription() + "\n" + this.name);
        }
        if(!this.description.isEmpty()) {
            plate.setDescription(plate.getDescription() + "\n" + this.description);
        }
        if(this.rows > 0){
            plate.setRows(new PositiveInteger(this.rows));
        }
        if(this.columns > 0){
            plate.setColumns(new PositiveInteger(this.columns));
        }
        if(this.columnNamingConvention != null){
            plate.setColumnNamingConvention(this.columnNamingConvention);
        }
        if(this.rowNamingConvention != null){
            plate.setRowNamingConvention(this.rowNamingConvention);
        }

        return plate;
    }

    /**
     * Transform the key-values into a list of MapAnnotation objects,
     * compatible with a companion.ome file
     *
     * @return
     */
    protected List<MapAnnotation> createMapAnnotations(){
        return Utils.createMapAnnotations(this.kvpsMapByNS);
    }


    /**
     * This Builder class handles creating {@link PlateCompanion} objects for you
     * <p>
     * If you're curious about the Builder Pattern, you can read Joshua Bloch's excellent <a href="https://www.pearson.com/us/higher-education/program/Bloch-Effective-Java-3rd-Edition/PGM1763855.html">Effective Java Book</a>
     * <p>
     * Use
     * When creating a new PlateCompanion object, call the Builder, add all the options and then call the {@link Builder#build()} method
     * <pre>
     * {@code
     * PlateCompanion plateCompanion = new PlateCompanion.Builder()
     * 									    .setName( name )
     * 									    .setNRows( 8 )
     * 								        //  Other options here
     * 									    .build();
     * }
     * </pre>
     * Mandatory fields
     * <p>
     * <ul>
     * <li> name </li>
     * </ul>
     * <p>
     * Optional fields
     * <p>
     * <ul>
     * <li> columnNamingConvention: default NUMBER </li>
     * <li> rowNamingConvention: default LETTER </li>
     * <li> rows: default 8 </li>
     * <li> columns: default 12 </li>
     * <li> plate: default null </li>
     * </ul>
     * <p>
     */
    public static class Builder{
        private String name = "";
        private NamingConvention columnNamingConvention = null;
        private NamingConvention rowNamingConvention = null;
        private int rows = 0;
        private int columns = 0;
        private String description = "";
        private Plate plate = null;
        private Map<String, Map<String, String>> kvpsMapByNS = new LinkedHashMap<>();

        /**
         * Name of the plate.
         *
         * Warning: the plate name is NOT displayed on OMERO, due to a bug of the importer.
         * Therefore, the plate name is added to the plate description.
         *
         * @param name
         * @return
         */
        public Builder setName(String name) {
            this.name = name;
            return this;
        }

        /**
         * set the plate naming convention for columns. Picked from {@link WellPlateLayout}
         *
         * @param columnNamingConvention
         * @return
         */
        public Builder setColumnNamingConvention(NamingConvention columnNamingConvention) {
            this.columnNamingConvention = columnNamingConvention;
            return this;
        }

        /**
         * set the plate naming convention for rows. Picked from {@link WellPlateLayout}
         *
         * @param rowNamingConvention
         * @return
         */
        public Builder setRowNamingConvention(NamingConvention rowNamingConvention) {
            this.rowNamingConvention = rowNamingConvention;
            return this;
        }

        /**
         * set the number of rows in the plate. Picked from {@link WellPlateLayout}
         *
         * @param rows
         * @return
         */
        public Builder setNRows(int rows) {
            this.rows = rows;
            return this;
        }

        /**
         * set the number of columns in the plate. Picked from {@link WellPlateLayout}
         *
         * @param columns
         * @return
         */
        public Builder setNColumns(int columns) {
            this.columns = columns;
            return this;
        }

        /**
         * Description of the plate that will be displayed on OMERO. Default: empty
         *
         * @param description
         * @return
         */
        public Builder setDescription(String description) {
            this.description = description;
            return this;
        }

        /**
         * ome.model.Plate object. Default: null
         *
         * @param plate
         * @return
         */
        public Builder setPlate(Plate plate){
            this.plate = plate;
            return this;
        }

        /**
         * Link key-value pairs to the plate on OMERO, in a specific namespace.
         * Default namespace if null: openmicroscopy.org/omero/client/mapAnnotation
         *
         * @param kvps
         * @param namespace
         */
        public Builder addKVPs(Map<String, String> kvps, String namespace) {
            Utils.populateKVPMap(this.kvpsMapByNS, kvps, namespace);
            return this;
        }

        /**
         * Link one key-value pair to the plate on OMERO, in a specific namespace.
         * Default namespace if null: openmicroscopy.org/omero/client/mapAnnotation
         *
         * @param key
         * @param value
         * @param namespace
         */
        public Builder addKVP(String key, String value, String namespace) {
            Map<String, String> kvps = new HashMap<>();
            kvps.put(key, value);
            Utils.populateKVPMap(this.kvpsMapByNS, kvps, namespace);
            return this;
        }

        /**
         * build the PlateCompanion object based on user inputs
         *
         * @return
         */
        public PlateCompanion build(){
            IJLogger.info("Creating new plate companion...");

            // replace missing fields by their default values, when possible
            if(this.plate == null){
                if(this.rows <= 0){
                    this.rows = 8;
                    IJLogger.warn("Plate Companion", "The number of rows for the plate is not provided ; use 8 rows by default");
                }
                if(this.columns <= 0){
                    this.columns = 12;
                    IJLogger.warn("Plate Companion", "The number of columns for the plate is not provided ; use 12 columns by default");
                }
                if(this.rowNamingConvention == null){
                    this.rowNamingConvention = NamingConvention.LETTER;
                    IJLogger.warn("Plate Companion", "The rowNamingConvention for the plate is not provided ; use LETTER convention by default");
                }
                if(this.columnNamingConvention == null){
                    this.columnNamingConvention = NamingConvention.NUMBER;
                    IJLogger.warn("Plate Companion", "The columnNamingConvention for the plate is not provided ; use NUMBER convention by default");
                }
            }

            checkIntegrity();

            return new PlateCompanion(this.plate,
                    this.name,
                    this.columnNamingConvention,
                    this.rowNamingConvention,
                    this.rows,
                    this.columns,
                    this.description,
                    this.kvpsMapByNS);
        }

        private void checkIntegrity(){
            if(this.plate == null){
                if(this.name.isEmpty()){
                    throw new RuntimeException("No name is given to the plate. Please add .setName() to the builder");
                }
            }
        }
    }
}

