package ch.epfl.biop.ome.companion.wrappers;

import ome.xml.model.Well;
import ome.xml.model.primitives.PositiveInteger;

public class WellCompanion {

    // Rows property
    private int row;

    // Columns property
    private int column;

    private Well well;


    private WellCompanion(int row,
                          int column){


        this.well = null;
        this.row = row;
        this.column = column;

    }

    private WellCompanion(Well well){
        this.well = well;
    }

    public Well createWell(){
        Well well;
        if(this.well != null){
            well = this.well;
        }else{
            well = new Well();
            well.setRow(new PositiveInteger(this.row));
            well.setColumn(new PositiveInteger(this.column));
        }

        return well;
    }


    public static class Builder{

        // Rows property
        private int row = 8;

        // Columns property
        private int column = 12;


        public Builder setRow(int row) {
            this.row = row;
            return this;
        }

        public Builder setColumn(int column) {
            this.column = column;
            return this;
        }

        public WellCompanion setWell(Well well){
            return new WellCompanion(well);
        }

        public WellCompanion build(){
            return new WellCompanion(this.row,
                    this.column);
        }
    }
}
