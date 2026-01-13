// Muhammed Enes Adiguzel

// 2023400006



// Import necessary Java utilities including collections and data structures
import java.util.*;

// Main class for finding the shortest path between two points on a map
public class PathFinder {
    // The 2D grid representing our map, consisting of Tile objects
    private final Tile[][] map;
    // A map storing the cost of traveling between adjacent tiles
    private final Map<Edge<Tile, Tile>, Double> travelCosts;
    // Dimensions of the map
    private final int rows, columns;

    // Constructor that initializes the PathFinder with necessary data
    public PathFinder(Tile[][] map, Map<Edge<Tile, Tile>, Double> travelCosts, int rows, int columns) {
        // Check if the input parameters are valid
        if (map == null || travelCosts == null) {
            // Throw an exception if map or travelCosts is null
            throw new IllegalArgumentException("Map or travelCosts cannot be null");
        }
        // Store the map grid in the class field
        this.map = map;
        // Store the travel costs between tiles
        this.travelCosts = travelCosts;
        // Store the number of rows in the map
        this.rows = rows;
        // Store the number of columns in the map
        this.columns = columns;
    }

    // Private inner class to track tiles and their distances for the priority queue
    private static class TileDistance implements Comparable<TileDistance> {
        // The tile being tracked
        Tile tile;
        // The calculated distance to this tile from the start
        double distance;

        // Constructor to create a new TileDistance object
        TileDistance(Tile tile, double distance) {
            // Store the tile reference
            this.tile = tile;
            // Store the distance value
            this.distance = distance;
        }

        // Override the compare method to sort TileDistance objects by distance
        @Override
        public int compareTo(TileDistance o) {
            // Compare the distance values of two TileDistance objects
            return Double.compare(this.distance, o.distance);
        }
    }

    // Static inner class representing an edge between two vertices (in this case, tiles)
    static class Edge<K, V> {
        // The starting point of the edge
        private final K source;
        // The ending point of the edge
        private final V destination;

        // Constructor for creating a new edge
        Edge(K source, V destination) {
            // Store the source vertex
            this.source = source;
            // Store the destination vertex
            this.destination = destination;
        }

        // Override equals method to properly compare Edge objects
        @Override
        public boolean equals(Object obj) {
            // Check if this is the same object
            if (this == obj) return true;
            // Check if the other object is an Edge and pattern match it
            if (!(obj instanceof Edge<?, ?> other)) return false;

            // Compare source and destination of both edges for equality
            return Objects.equals(source, other.source) &&
                   Objects.equals(destination, other.destination);
        }

        // Override hashCode to ensure Edge objects work properly in HashMaps
        @Override
        public int hashCode() {
            // Generate a hash code based on source and destination
            return Objects.hash(source, destination);
        }
    }

    // Initialize distances for all tiles in the map for Dijkstra's algorithm
    private Map<Tile, Double> initializeDistances() {
        // Create a new HashMap to store distances
        Map<Tile, Double> distances = new HashMap<>();

        // Loop through each row in the map
        for (int i = 0; i < rows; i++) {
            // Loop through each column in the map
            for (int j = 0; j < columns; j++) {
                // Get the tile at the current position
                Tile tile = map[i][j];
                // Check if the tile exists
                if (tile != null) {
                    // Check if the tile is not of type 2 (which might represent an obstacle)
                    if (tile.getType() != 2) {
                        // Set initial distance to infinity for all tiles
                        distances.put(tile, Double.POSITIVE_INFINITY);
                    }
                }
            }
        }

        // Return the initialized distance map
        return distances;
    }

    // Check if a tile cannot be reached (is null, already visited, or is an obstacle)
    private boolean isUnreachable(Tile tile, Set<Tile> visited) {
        // Check if the tile is null
        if (tile == null) return true;
        // Check if the tile has already been visited
        if (visited.contains(tile)) return true;
        // Check if the tile is of type 2 (likely an obstacle or blocked tile)
        return tile.getType() == 2;
    }

    // Get the cost of traveling from one tile to another
    public double getTravelCost(Tile from, Tile to) {
        // If either tile is null, return infinity (impossible to travel)
        if (from == null || to == null) {
            return Double.POSITIVE_INFINITY;
        }

        // Create an edge representing the path from source to destination
        Edge<Tile, Tile> edge = new Edge<>(from, to);
        // Check if we have a stored cost for this edge
        if (travelCosts.containsKey(edge)) {
            // Return the stored cost
            return travelCosts.get(edge);
        }

        // If not found, try the reverse direction (from destination to source)
        Edge<Tile, Tile> reverse = new Edge<>(to, from);
        // Return the cost of the reverse edge or infinity if not found
        return travelCosts.getOrDefault(reverse, Double.POSITIVE_INFINITY);
    }

    // Construct the final path from the came-from map used in Dijkstra's algorithm
    private List<Tile> buildPath(Map<Tile, Tile> cameFrom, Tile start, Tile goal) {
        // Create a linked list to store the path (allows efficient insertion at beginning)
        LinkedList<Tile> path = new LinkedList<>();
        // Start from the goal
        Tile current = goal;

        // Work backwards from goal to start
        while (current != null) {
            // Add the current tile to the front of the path list
            path.addFirst(current);
            // If we've reached the start, we're done
            if (start.equals(current)) {
                break;
            }

            // Move to the next tile that led to the current one
            current = cameFrom.get(current);

            // Safety check to prevent infinite loops
            if (path.size() > rows * columns) {
                return null; // Prevent infinite loop
            }
        }

        // If the path is empty, return null (no path found)
        if (path.isEmpty()) {
            return null;
        }

        // Return the completed path from start to goal
        return path;
    }

    // Find the shortest route from start tile to goal tile using Dijkstra's algorithm
    public List<Tile> shortestRoute(Tile start, Tile goal) {
        // Check if start or goal is null
        if (start == null || goal == null) {
            return null;
        }

        // Initialize the distance map for all tiles
        Map<Tile, Double> distanceMap = initializeDistances();
        // Check if start and goal are valid tiles in our distance map
        if (!distanceMap.containsKey(start) || !distanceMap.containsKey(goal)) {
            return null;
        }

        // Map to track which tile we came from to reach each tile
        Map<Tile, Tile> cameFrom = new HashMap<>();
        // Set to keep track of visited tiles
        Set<Tile> visited = new HashSet<>();
        // Priority queue to always process the closest unvisited tile next
        PriorityQueue<TileDistance> queue = new PriorityQueue<>();

        // The start tile has a distance of 0 to itself
        distanceMap.put(start, 0.0);
        // Add the start tile to the queue with distance 0
        queue.add(new TileDistance(start, 0.0));

        // Main Dijkstra's algorithm loop
        while (!queue.isEmpty()) {
            // Get the tile with the smallest distance from the queue
            TileDistance current = queue.poll();
            // Extract the tile object from the TileDistance
            Tile currentTile = current.tile;

            // Skip if we've already processed this tile
            if (visited.contains(currentTile)) {
                continue;
            }

            // Mark this tile as visited
            visited.add(currentTile);

            // If we've reached the goal, build and return the path
            if (currentTile.equals(goal)) {
                return buildPath(cameFrom, start, goal);
            }

            // Check all neighboring tiles
            for (Tile neighbor : currentTile.getAdjacentTiles()) {
                // Skip unreachable neighbors (null, visited, or obstacles)
                if (isUnreachable(neighbor, visited)) {
                    continue;
                }

                // Get the cost of moving to this neighbor
                double travelCost = getTravelCost(currentTile, neighbor);
                // Skip if travel cost is infinity (impossible to move there)
                if (travelCost == Double.POSITIVE_INFINITY) {
                    continue;
                }

                // Calculate the total distance to this neighbor through current tile
                double newDist = distanceMap.get(currentTile) + travelCost;

                // If we found a shorter path to this neighbor
                if (newDist < distanceMap.get(neighbor)) {
                    // Update the distance to this neighbor
                    distanceMap.put(neighbor, newDist);
                    // Record that we got to this neighbor from current tile
                    cameFrom.put(neighbor, currentTile);
                    // Add this neighbor to the queue with its new distance
                    queue.add(new TileDistance(neighbor, newDist));
                }
            }
        }

        // If we exit the loop without finding the goal, no path exists
        return null;
    }
}