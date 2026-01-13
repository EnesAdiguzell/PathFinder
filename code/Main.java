// Muhammed Enes Adiguzel

// 2023400006




import java.io.File;  // Import File class for file handling
import java.io.FileNotFoundException;  // Import exception class for file not found error handling
import java.io.PrintWriter;  // Import PrintWriter for writing output to a file
import java.util.*;  // Import all utility classes such as List, Set, HashMap, etc.

public class Main {
    private static final int TILE_SIZE = 30;  // The size of each tile in the grid
    private static final double ANIMATION_DELAY = 150;  // Delay time for animation in milliseconds

    // Map to store the tiles of the grid
    private static Tile[][] map;
    private static int rows;  // Number of rows in the map
    private static int columns;  // Number of columns in the map
    private static Map<PathFinder.Edge<Tile, Tile>, Double> travelCosts = new HashMap<>();  // Store travel costs between tiles as key-value pairs
    private static List<Tile> objectives = new ArrayList<>();  // List of objectives (tiles to visit)
    private static Set<Tile> visitedObjectives = new HashSet<>();  // Set to track visited objectives
    private static Tile startingPosition;  // The starting position of the knight
    private static boolean drawMode = false;  // Boolean flag to indicate whether to run in drawing mode
    private static PrintWriter output;  // Output file writer for printing results
    private static int totalSteps = 0;  // Counter for total steps taken
    private static double totalCost = 0.0;  // Counter for total cost incurred

    private static Set<Tile> visitedPath = new HashSet<>();  // Set to store visited path tiles, used for drawing

    public static void main(String[] args) {
        try {
            String mapFile, travelCostsFile, objectivesFile;

            // Check if command-line arguments are provided
            if (args.length >= 3) {
                int offset = 0;
                if (args[0].equals("-draw")) {  // If "-draw" option is specified, enable drawing mode
                    drawMode = true;
                    offset = 1;  // Adjust the offset to skip the "-draw" argument
                }

                // Assign input file names based on the arguments
                mapFile = args[offset];
                travelCostsFile = args[offset + 1];
                objectivesFile = args[offset + 2];
            } else {
                System.out.println("Usage: java Main [-draw] mapData.txt travelCosts.txt objectives.txt");
                return;  // Exit if incorrect number of arguments are provided
            }

            // Create the output directory if it doesn't exist
            File outDir = new File("out");
            if (!outDir.exists()) {
                outDir.mkdir();  // Create "out" directory for output files
            }

            output = new PrintWriter("out/output.txt");  // Open the output file for writing results

            // Read the input files
            readMapFile(mapFile);
            readTravelCostsFile(travelCostsFile);
            readObjectivesFile(objectivesFile);
            setupAdjacency();  // Setup adjacency (connections between neighboring tiles)

            PathFinder pathFinder = new PathFinder(map, travelCosts, rows, columns);  // Initialize PathFinder object

            if (drawMode) {  // If drawing mode is enabled
                initializeStdDraw();  // Initialize StdDraw for drawing
                drawMap();  // Draw the map initially
            }

            Tile currentPosition = startingPosition;  // Set the starting position of the knight

            // Loop through each objective and calculate the shortest path
            for (int i = 0; i < objectives.size(); i++) {
                Tile objective = objectives.get(i);  // Get the current objective
                List<Tile> path = pathFinder.shortestRoute(currentPosition, objective);  // Find the shortest path to the objective

                if (path == null || path.isEmpty()) {  // If the objective cannot be reached
                    output.println("Objective " + (i + 1) + " cannot be reached!");
                } else {
                    output.println("Starting position: " + currentPosition);  // Print the starting position
                    visitedPath.clear();  // Clear any previous path data
                    followPath(path, currentPosition, i + 1);  // Follow the path to the objective
                    currentPosition = objective;  // Update the current position to the objective
                    visitedObjectives.add(objective);  // Mark the objective as visited
                }
                visitedPath.clear();  // Clear path data for next objective
                if (drawMode) {  // If in draw mode, update the drawing
                    drawMap();
                    drawKnight(currentPosition);  // Redraw the knight at the new position
                    StdDraw.show();  // Display the updated drawing
                }
            }

            // Print the total steps and total cost
            String formatted = String.format("%.2f", totalCost).replace(',', '.');  // Format total cost to 2 decimal places
            output.println("Total Step: " + totalSteps + ", Total Cost: " + formatted);
            output.close();  // Close the output file

        } catch (FileNotFoundException e) {
            System.out.println("Error: File not found - " + e.getMessage());  // Handle file not found error
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());  // Handle other errors
            e.printStackTrace();  // Print stack trace for debugging
        }
    }

    // Method to read the map file and initialize the map array
    private static void readMapFile(String filename) throws FileNotFoundException {
        Scanner scanner = new Scanner(new File(filename));  // Create a scanner to read the map file
        String[] dimensions = scanner.nextLine().split(" ");  // Read the dimensions (columns and rows)
        columns = Integer.parseInt(dimensions[0]);  // Set the number of columns
        rows = Integer.parseInt(dimensions[1]);  // Set the number of rows
        map = new Tile[rows][columns];  // Initialize the map array with the correct size

        // Read the tile data and populate the map array
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine();
            if (line.trim().isEmpty()) continue;  // Skip empty lines
            String[] parts = line.split(" ");  // Split the line into tile data parts
            int x = Integer.parseInt(parts[0]);  // Get the x coordinate of the tile
            int y = Integer.parseInt(parts[1]);  // Get the y coordinate of the tile
            int type = Integer.parseInt(parts[2]);  // Get the type of the tile (0: grass, 1: sand, 2: impassable)
            map[y][x] = new Tile(x, y, type);  // Create a new Tile object and add it to the map array
        }

        scanner.close();  // Close the scanner
    }

    // Method to read the travel costs file and populate the travelCosts map
    private static void readTravelCostsFile(String filename) throws FileNotFoundException {
        Scanner scanner = new Scanner(new File(filename));  // Create a scanner to read the travel costs file

        // Read each line of the travel costs file
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine();
            if (line.trim().isEmpty()) continue;  // Skip empty lines
            String[] parts = line.split(" ");  // Split the line into parts (coordinates and cost)
            int x1 = Integer.parseInt(parts[0]);  // Get the starting x coordinate
            int y1 = Integer.parseInt(parts[1]);  // Get the starting y coordinate
            int x2 = Integer.parseInt(parts[2]);  // Get the ending x coordinate
            int y2 = Integer.parseInt(parts[3]);  // Get the ending y coordinate
            double cost = Double.parseDouble(parts[4]);  // Get the travel cost between the two tiles

            // Retrieve the corresponding Tile objects from the map array
            Tile tile1 = map[y1][x1];
            Tile tile2 = map[y2][x2];

            // Store the travel cost between the two tiles in the travelCosts map
            travelCosts.put(new PathFinder.Edge<>(tile1, tile2), cost);
        }

        scanner.close();  // Close the scanner
    }

    // Method to read the objectives file and initialize the starting position and objectives list
    private static void readObjectivesFile(String filename) throws FileNotFoundException {
        Scanner scanner = new Scanner(new File(filename));  // Create a scanner to read the objectives file

        // Read the starting position from the first line of the file
        String[] startCoords = scanner.nextLine().split(" ");
        int startX = Integer.parseInt(startCoords[0]);  // Get the starting x coordinate
        int startY = Integer.parseInt(startCoords[1]);  // Get the starting y coordinate
        startingPosition = map[startY][startX];  // Set the starting position to the corresponding tile on the map

        // Read the remaining lines for objectives and add them to the objectives list
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine();
            if (line.trim().isEmpty()) continue;  // Skip empty lines

            String[] parts = line.split(" ");  // Split the line into coordinates
            int x = Integer.parseInt(parts[0]);  // Get the x coordinate of the objective
            int y = Integer.parseInt(parts[1]);  // Get the y coordinate of the objective
            objectives.add(map[y][x]);  // Add the corresponding tile to the objectives list
        }

        scanner.close();  // Close the scanner
    }

    // Method to setup adjacency relationships between neighboring tiles
    private static void setupAdjacency() {
        int[] dx = {0, 1, 0, -1};  // Directions for moving in the x-axis (up, right, down, left)
        int[] dy = {-1, 0, 1, 0};  // Directions for moving in the y-axis (up, right, down, left)

        // Loop through each tile in the map
        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < columns; x++) {
                if (map[y][x] == null) continue;  // Skip null tiles

                // Loop through each of the 4 possible neighboring directions
                for (int i = 0; i < 4; i++) {
                    int nx = x + dx[i];  // Calculate new x-coordinate of the neighbor
                    int ny = y + dy[i];  // Calculate new y-coordinate of the neighbor
                    if (nx >= 0 && nx < columns && ny >= 0 && ny < rows && map[ny][nx] != null) {
                        // Check if the neighbor is within bounds and not null
                        if (map[ny][nx].getType() != 2) {  // If the neighbor is not an impassable tile (type 2)
                            map[y][x].addAdjacentTiles(map[ny][nx]);  // Add the neighbor as a linked neighbor
                        }
                    }
                }
            }
        }
    }

    // Method to initialize StdDraw for drawing
    private static void initializeStdDraw() {
        StdDraw.setCanvasSize(columns * TILE_SIZE, rows * TILE_SIZE);  // Set the canvas size based on the map dimensions
        StdDraw.setXscale(0, columns);  // Set the x-axis scale
        StdDraw.setYscale(0, rows);  // Set the y-axis scale
        StdDraw.enableDoubleBuffering();  // Enable double buffering to reduce flickering
    }

    // Method to draw the map based on the current state
    private static void drawMap() {
        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < columns; x++) {
                if (map[y][x] != null) {  // Check if the tile is not null
                    switch (map[y][x].getType()) {  // Check the type of the tile
                        case 0:
                            StdDraw.picture(x + 0.5, rows - y - 0.5, "misc/grassTile.jpeg", 1, 1);  // Draw grass tile
                            break;
                        case 1:
                            StdDraw.picture(x + 0.5, rows - y - 0.5, "misc/sandTile.png", 1, 1);  // Draw sand tile
                            break;
                        case 2:
                            StdDraw.picture(x + 0.5, rows - y - 0.5, "misc/impassableTile.jpeg", 1, 1);  // Draw impassable tile
                            break;
                    }
                }
            }
        }

        // Draw the objectives (coins) that have not been visited yet
        for (Tile objective : objectives) {
            if (!visitedObjectives.contains(objective)) {
                StdDraw.picture(objective.getColumn() + 0.5, rows - objective.getRow() - 0.5, "misc/coin.png", 1, 1);
            }
        }

        // Draw the visited path (in red) for the knight's movement
        StdDraw.setPenColor(StdDraw.RED);  // Set the pen color to red
        for (Tile tile : visitedPath) {  // Loop through each visited tile
            StdDraw.filledCircle(tile.getColumn() + 0.5, rows - tile.getRow() - 0.5, 0.1);  // Draw a small circle at the tile's position
        }

        StdDraw.show();  // Display the updated drawing
    }

    // Method to draw the knight at the given tile position
    private static void drawKnight(Tile tile) {
        StdDraw.picture(tile.getColumn() + 0.5, rows - tile.getRow() - 0.5, "misc/knight.png", 1, 1);  // Draw the knight's image at the tile position
    }

    // Method to follow the given path from the start tile to the objective
    private static void followPath(List<Tile> path, Tile startTile, int objectiveNumber) {
        int stepCount = 0;  // Counter for the number of steps taken
        double cost = 0.0;  // Counter for the total cost of the path

        // Loop through the path from the start tile to the objective
        for (int i = 1; i < path.size(); i++) {
            Tile current = path.get(i);  // Get the current tile in the path
            Tile previous = path.get(i - 1);  // Get the previous tile in the path

            // Get the travel cost from the previous tile to the current tile
            double moveCost = getTravelCost(previous, current);
            cost += moveCost;  // Update the total cost
            stepCount++;  // Increment the step count

            totalSteps++;  // Increment the global step count
            totalCost += moveCost;  // Add the move cost to the global total cost

            // Format the cost to two decimal places and print the step information
            String formatted = String.format("%.2f", cost).replace(',', '.');
            output.println("Step Count: " + stepCount + ", move to " + current + ". Total Cost: " + formatted + ".");

            if (drawMode) {  // If drawing mode is enabled
                visitedPath.add(previous);  // Add the previous tile to the visited path
                drawMap();  // Redraw the map
                drawKnight(current);  // Redraw the knight at the current tile position
                StdDraw.show();  // Display the updated drawing
                try {
                    Thread.sleep((long) ANIMATION_DELAY);  // Wait for the animation delay
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();  // Handle interruption exception
                }
            }
        }

        output.println("Objective " + objectiveNumber + " reached!");  // Print when the objective is reached
    }

    // Method to get the travel cost between two tiles
    private static double getTravelCost(Tile from, Tile to) {
        PathFinder.Edge<Tile, Tile> edge = new PathFinder.Edge<>(from, to);  // Create an edge object for the tiles
        if (travelCosts.containsKey(edge)) {  // If the edge exists in the travelCosts map
            return travelCosts.get(edge);  // Return the travel cost for the edge
        }

        // Check the reverse direction (from 'to' to 'from') if the edge doesn't exist
        PathFinder.Edge<Tile, Tile> reverseEdge = new PathFinder.Edge<>(to, from);
        if (travelCosts.containsKey(reverseEdge)) {  // If the reverse edge exists in the travelCosts map
            return travelCosts.get(reverseEdge);  // Return the reverse travel cost
        }

        return Double.POSITIVE_INFINITY;  // Return a very high cost if the edge doesn't exist
    }
}
