// Muhammed Enes Adiguzel

// 2023400006


import java.util.ArrayList; // Imports the ArrayList class, used for storing a dynamic list of neighboring tiles.

public class Tile { // Defines the Tile class, which represents a single tile on the map.
    private int row; // Stores the row index (Y-coordinate) of the tile in the map grid.
    private int column; // Stores the column index (X-coordinate) of the tile in the map grid.
    private int type; // Represents the type of tile: 0 = Grass, 1 = Sand, 2 = Obstacle (impassable).
    private ArrayList<Tile> adjacentTiles; // A list of adjacent (neighbor) tiles that can be accessed from this tile.

    public Tile(int column, int row, int type) { // Constructor: creates a tile with given column, row, and type.
        this.column = column; // Sets the tile's column position.
        this.row = row; // Sets the tile's row position.
        this.type = type; // Sets the tile's type (grass, sand, or obstacle).
        this.adjacentTiles= new ArrayList<>(); // Initializes the list of accessible neighboring tiles as empty.
    }

    public void addAdjacentTiles(Tile tile) { // Adds a tile to the list of accessible neighbors.
        if (!adjacentTiles.contains(tile)) { // Checks to avoid duplicate neighbors.
            adjacentTiles.add(tile); // Adds the neighbor tile to the list.
        }
    }

    @Override
    public String toString() { // Returns a string representation of the tile.
        return "(" + column + ", " + row + ")"; // Example: (3, 5) for a tile at column 3 and row 5.
    }

    public int getRow() { // Getter method for the row field.
        return row; // Returns the Y-coordinate of the tile.
    }

    public int getColumn() { // Getter method for the column field.
        return column; // Returns the X-coordinate of the tile.
    }

    public int getType() { // Getter method for the type field.
        return type; // Returns the type of the tile (0, 1, or 2).
    }

    public ArrayList<Tile> getAdjacentTiles() { // Getter for the neighbor tiles list.
        return adjacentTiles; // Returns the list of tiles that are directly accessible from this one.
    }
}
