/*
file name:      CellTests.java
Authors:        Colin Maloney
last modified:  04/08/2026

Provides test functionality for the Cell object.

*/

public class CellTests {
    public static void main(String[] args) {
        // testing Cell()
        {
            // setup
            Cell c1 = new Cell(0,0, 5);
            Cell c2 = new Cell(0,0, 6, true);

            // verify
            System.out.println(c1 + " != null");
            System.out.println(c2 + " != null");

            // test
            assert c1 != null : "Error in Cell::Cell()";
            assert c2 != null : "Error in Cell::Cell()";
        }

        // testing getRow()
        {
            Cell c1 = new Cell(2,0, 5);

            // verify
            System.out.println(c1.getRow()+" == 2");

            //test
            assert c1.getRow() == 2: "Error in Cell:getRow()";
        }

        // testing setValue()
        {
            Cell c1 = new Cell(2,0, 5);
            c1.setValue(4);

            // verify
            System.out.println(c1.getValue()+" == 4");

            //test
            assert c1.getValue() == 4: "Error in Cell:setValue()";
        }

        // testing setLocked()
        {
            Cell c1 = new Cell(2,0, 5);
            c1.setLocked(true);

            // verify
            System.out.println(c1.isLocked()+" == true");

            //test
            assert c1.isLocked() == true: "Error in Cell:setLocked()";
        }
        System.out.println("End of Cell Tests!");
    }
}
