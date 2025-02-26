package ch.epfl.biop.ome.companion.wrappers;


import ome.xml.model.Plate;
import ome.xml.model.enums.NamingConvention;
import ome.xml.model.primitives.PositiveInteger;


public class PlateCompanion {

    // Name property
    private String name;

    // ColumnNamingConvention property
    private NamingConvention columnNamingConvention;

    // RowNamingConvention property
    private NamingConvention rowNamingConvention;

    // Rows property
    private int rows;

    // Columns property
    private int columns;

    // Description property
    private String description;

    private Plate plate;


    private PlateCompanion(String name,
                           NamingConvention columnNamingConvention,
                           NamingConvention rowNamingConvention,
                           int rows,
                           int columns,
                           String description){


        this.plate= null;
        this.name = name;
        this.columnNamingConvention = columnNamingConvention;
        this.rowNamingConvention = rowNamingConvention;
        this.rows = rows;
        this.columns = columns;
        this.description = description;
    }

    private PlateCompanion(Plate plate){
        this.plate = plate;
    }

    public Plate createPlate(){
        Plate plate;
        if(this.plate != null){
            plate = this.plate;
        }else{
            plate = new Plate();
            plate.setName(this.name);
            plate.setRows(new PositiveInteger(this.rows));
            plate.setColumns(new PositiveInteger(this.columns));
            plate.setRowNamingConvention(this.columnNamingConvention);
            plate.setColumnNamingConvention(this.rowNamingConvention);
            if(this.description != null)
                plate.setDescription(this.description);
        }

        return plate;
    }


    public static class Builder{
        private String name = "Plate";

        // ColumnNamingConvention property
        private NamingConvention columnNamingConvention = NamingConvention.NUMBER;

        // RowNamingConvention property
        private NamingConvention rowNamingConvention = NamingConvention.LETTER;

        // Rows property
        private int rows = 8;

        // Columns property
        private int columns = 12;

        // Description property
        private String description = null;


        public Builder setName(String name) {
            this.name = name;
            return this;
        }

        // Property ColumnNamingConvention
        public Builder setColumnNamingConvention(NamingConvention columnNamingConvention) {
            this.columnNamingConvention = columnNamingConvention;
            return this;
        }


        public Builder setRowNamingConvention(NamingConvention rowNamingConvention) {
            this.rowNamingConvention = rowNamingConvention;
            return this;
        }

        public Builder setNRows(int rows) {
            this.rows = rows;
            return this;
        }

        public Builder setNColumns(int columns) {
            this.columns = columns;
            return this;
        }

        public Builder setDescription(String description) {
            this.description = description;
            return this;
        }

        public PlateCompanion setPlate(Plate plate){
            return new PlateCompanion(plate);
        }

        public PlateCompanion build(){
            return new PlateCompanion(this.name,
                    this.columnNamingConvention,
                    this.rowNamingConvention,
                    this.rows,
                    this.columns,
                    this.description);
        }
    }



}

