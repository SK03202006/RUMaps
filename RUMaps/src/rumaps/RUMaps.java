package rumaps;

import java.util.*;

/**
 * This class represents the information that can be attained from the Rutgers University Map.
 * 
 * The RUMaps class is responsible for initializing the network, streets, blocks, and intersections in the map.
 * 
 * You will complete methods to initialize blocks and intersections, calculate block lengths, find reachable intersections,
 * minimize intersections between two points, find the fastest path between two points, and calculate a path's information.
 * 
 * Provided is a Network object that contains all the streets and intersections in the map
 * 
 * @author Vian Miranda
 * @author Anna Lu
 */
public class RUMaps {
    
    private Network rutgers;

    /**
     * **DO NOT MODIFY THIS METHOD**
     * 
     * Constructor for the RUMaps class. Initializes the streets and intersections in the map.
     * For each block in every street, sets the block's length, traffic factor, and traffic value.
     * 
     * @param mapPanel The map panel to display the map
     * @param filename The name of the file containing the street information
     */
    public RUMaps(MapPanel mapPanel, String filename) {
        StdIn.setFile(filename);
        int numIntersections = StdIn.readInt();
        int numStreets = StdIn.readInt();
        StdIn.readLine();
        rutgers = new Network(numIntersections, mapPanel);
        ArrayList<Block> blocks = initializeBlocks(numStreets);
        initializeIntersections(blocks);

        for (Block block: rutgers.getAdjacencyList()) {
            Block ptr = block;
            while (ptr != null) {
                ptr.setLength(blockLength(ptr));
                ptr.setTrafficFactor(blockTrafficFactor(ptr));
                ptr.setTraffic(blockTraffic(ptr));
                ptr = ptr.getNext();
            }
        }
    }

    /**
     * **DO NOT MODIFY THIS METHOD**
     * 
     * Overloaded constructor for testing.
     * 
     * @param filename The name of the file containing the street information
     */
    public RUMaps(String filename) {
        this(null, filename);
    }

    /**
     * **DO NOT MODIFY THIS METHOD**
     * 
     * Overloaded constructor for testing.
     */
    public RUMaps() { 
        
    }

    /**
     * Initializes all blocks, given a number of streets.
     * the file was opened by the constructor - use StdIn to continue reading the file
     * @param numStreets the number of streets
     * @return an ArrayList of blocks
     */
    public ArrayList<Block> initializeBlocks(int numStreets) {
        // WRITE YOUR CODE HERE
         ArrayList<Block> newList = new ArrayList<>();
        for(int n = 0; n < numStreets; n++) {
            String name = StdIn.readLine();
            int numBlock = StdIn.readInt();
            StdIn.readLine();
            for(int i = 0; i < numBlock; i++) {
                int blockCode = StdIn.readInt();
                StdIn.readLine();
                
                int blockPoints = StdIn.readInt();
                StdIn.readLine();

                double roadSize = StdIn.readDouble();
                StdIn.readLine();

                Block temp = new Block(roadSize, name, blockCode);

                for(int j = 0; j < blockPoints; j++)  {
                    int point1 = StdIn.readInt();
                    int point2 = StdIn.readInt();

                    StdIn.readLine();
                    Coordinate coord = new Coordinate(point1, point2);
                    if(j == 0) {
                        temp.startPoint(coord);
                    } else {
                        temp.nextPoint(coord);
                    }
                }
                newList.add(temp);
            }
        }
        
        return newList;
    }

    /**
     * This method traverses through each block and finds
     * the block's start and end points to create intersections. 
     * 
     * It then adds intersections as vertices to the "rutgers" graph if
     * they are not already present, and adds UNDIRECTED edges to the adjacency
     * list.
     * 
     * Note that .addEdge(__) ONLY adds edges in one direction (a -> b). 
     */
    public void initializeIntersections(ArrayList<Block> blocks) {
        for(int i = 0; i < blocks.size(); i++) {
            ArrayList<Coordinate> coords = blocks.get(i).getCoordinatePoints();
            Coordinate start = coords.get(0);
            Coordinate end = coords.get(coords.size()-1);

              if(rutgers.findIntersection(end) == -1) {

                Intersection tempInter = new Intersection(end);

                rutgers.addIntersection(tempInter);
            } else {

                Intersection tempInter = new Intersection(end);

                Intersection[] inters = rutgers.getIntersections();

                inters[(rutgers.findIntersection(end))] = tempInter;

                rutgers.setIntersections(inters);
            }
            if(rutgers.findIntersection(start) == -1) {

                Intersection tempInter = new Intersection(start);

                rutgers.addIntersection(tempInter);
            } else {
                Intersection tempInter = new Intersection(start);

                Intersection[] inters = rutgers.getIntersections();

                inters[(rutgers.findIntersection(start))] = tempInter;

                rutgers.setIntersections(inters);
            }
          

            Block temp = blocks.get(i).copy();
            Block temp2 = blocks.get(i).copy();
            temp.setFirstEndpoint(rutgers.getIntersections()[(rutgers.findIntersection(start))]);
            temp.setLastEndpoint(rutgers.getIntersections()[(rutgers.findIntersection(end))]);
            temp2.setLastEndpoint(rutgers.getIntersections()[(rutgers.findIntersection(start))]);
            temp2.setFirstEndpoint(rutgers.getIntersections()[(rutgers.findIntersection(end))]);
            rutgers.addEdge(rutgers.findIntersection(coords.get(0)), temp);
            rutgers.addEdge(rutgers.findIntersection(coords.get(coords.size()-1)), temp2);
     }
    }
    /**
     * Calculates the length of a block by summing the distances between consecutive points for all points in the block.
     * 
     * @param block The block whose length is being calculated
     * @return The total length of the block
     */
    public double blockLength(Block block) {
        // WRITE YOUR CODE HERE
        ArrayList<Coordinate> coords = block.getCoordinatePoints();
        double sum = 0;
        for(int i = 1; i < coords.size(); i++){
            double distance = coordinateDistance(coords.get(i-1), coords.get(i));
            sum += distance;
            
        }



        
        return sum; // Replace this line, it is provided so the code compiles
    }

    /**
     * Use a DFS to traverse through blocks, and find the order of intersections
     * traversed starting from a given intersection (as source).
     * 
     * Implement this method recursively, using a helper method.
     */
    private ArrayList<Intersection> DFS(ArrayList<Intersection> temp,Intersection source) {    
        
        Block main = rutgers.adj(rutgers.findIntersection(source.getCoordinate()));
        temp.add(source);
        Block curr = main;
        while(curr != null) {
            if(curr.getFirstEndpoint() == source && temp.contains(curr.getLastEndpoint()) != true) {
                DFS(temp, curr.getLastEndpoint());
            }
            if(curr.getLastEndpoint() == source && temp.contains(curr.getFirstEndpoint()) != true) {
                DFS(temp, curr.getFirstEndpoint());
            }
            curr = curr.getNext();
        }
        
        return temp;
    } 
    public ArrayList<Intersection> reachableIntersections(Intersection source) {
        // WRITE YOUR CODE HERE
        ArrayList<Intersection> temp = new ArrayList<>();
        return DFS(temp, source);

    }
 
     

    /**
     * Finds and returns the path with the least number of intersections (nodes) from the start to the end intersection.
     * 
     * - If no path exists, return an empty ArrayList.
     * - This graph is large. Find a way to eliminate searching through intersections that have already been visited.
     * 
     * @param start The starting intersection
     * @param end The destination intersection
     * @return The path with the least number of turns, or an empty ArrayList if no path exists
     */
    public ArrayList<Intersection> minimizeIntersections(Intersection start, Intersection end) {
        int length = rutgers.getIntersections().length;
        ArrayList<Intersection> done = new ArrayList<>();
        Queue<Intersection> queue = new Queue<>();
        Intersection[] edges = new Intersection[length];
        queue.enqueue(start);
        done.add(start);
       
        while(queue.isEmpty() == false) {
            
            Intersection curr = queue.dequeue();
           
            Block temp = rutgers.adj(rutgers.findIntersection(curr.getCoordinate()));
            Block curr2 = temp;
            if(curr.equals(end)) {
                break;
            }
            
            
            while(curr2 != null) {
                Intersection othInt= curr2.other(curr);

                if(done.contains(othInt) == false) {
                    done.add(othInt);
                    queue.enqueue(othInt);
                    edges[rutgers.findIntersection(othInt.getCoordinate())] = curr;
                }
                curr2 = curr2.getNext();
            }
        }
        ArrayList<Intersection> finalPath = new ArrayList<>();
        Intersection back = end;
        
        while(back != null) {
            finalPath.add(back);
            back = edges[rutgers.findIntersection(back.getCoordinate())];
        }
        Collections.reverse(finalPath);
        return finalPath; 
    }

    /**
     * Finds the path with the least traffic from the start to the end intersection using a variant of Dijkstra's algorithm.
     * The traffic is calculated as the sum of traffic of the blocks along the path.
     * 
     * What is this variant of Dijkstra?
     * - We are using traffic as a cost - we extract the lowest cost intersection from the fringe.
     * - Once we add the target to the done set, we're done. 
     * 
     * @param start The starting intersection
     * @param end The destination intersection
     * @return The path with the least traffic, or an empty ArrayList if no path exists
     */
    public ArrayList<Intersection> fastestPath(Intersection start, Intersection end) {
        ArrayList<Block> search  = new ArrayList<>();
        ArrayList<Intersection> done = new ArrayList<>();
        Intersection[] edges = new Intersection[rutgers.getIntersections().length];
        done.add(start);
        while(true) {
            Intersection currentInter = null;
            if(search.size() > 0) {
                double minNum = Double.MAX_VALUE;
                int minIndx = 0;
                for(int i = 0; i < search.size(); i++) {
                    double num = blockTraffic(search.get(i));
                    Intersection markedInter = null;
                    if(done.contains(search.get(i).getFirstEndpoint())) {
                        markedInter = search.get(i).getFirstEndpoint();
                    } else {markedInter = search.get(i).getLastEndpoint();}
                    for(Intersection e = markedInter; !e.equals(start); e = edges[rutgers.findIntersection(e.getCoordinate())]) {
                        
                        int indx = rutgers.findIntersection(e.getCoordinate());
                        Block adj = rutgers.adj(indx);
                        for(Block p = adj; p != null; p = p.getNext()) {
                            if(p.getFirstEndpoint().equals(edges[indx]) || p.getLastEndpoint().equals(edges[indx])) {
                                num += blockTraffic(p);
                            }
                            
                        }
                    }
                    if(i == 0) {System.out.println(search.get(i).getStreetName()+search.get(i).getBlockNumber()); System.out.println(blockTraffic(search.get(i)));}
                    if(num < minNum) {
                        minNum = num;
                        minIndx = i;
                    }
                }
                System.out.println(minNum);
                Block minBlock = search.remove(minIndx);
                for(int i = 0; i < done.size(); i++) {
                    if(minBlock.getFirstEndpoint().equals(done.get(i))) {
                        currentInter = minBlock.getLastEndpoint();
                    }
                    if(minBlock.getLastEndpoint().equals(done.get(i))) {
                        currentInter = minBlock.getFirstEndpoint();
                    }
                }
            } else { currentInter = start; }
            done.add(currentInter);
            
            int index = rutgers.findIntersection(currentInter.getCoordinate());
            Block adj = rutgers.adj(index);
            if(currentInter.equals(end)) {
                break;
            }
            for(Block p = adj; p != null; p = p.getNext()) {
                Intersection other = p.other(currentInter);
                if(!done.contains(other)) {
                    search.add(p);
                    edges[rutgers.findIntersection(other.getCoordinate())] = currentInter;
                }
            }
            if(search.size() <= 0) {
                break;
            }
        }
        
        Intersection endP = end;
        ArrayList<Intersection> route = new ArrayList<>();
        while(endP != null) {
            route.add(endP);
            endP = edges[rutgers.findIntersection(endP.getCoordinate())];
        }
        Collections.reverse(route);
        return route;
    }

    /**
     * Calculates the total length, average experienced traffic factor, and total traffic for a given path of blocks.
     * 
     * You're given a list of intersections (vertices); you'll need to find the edge in between each pair.
     * 
     * Compute the average experienced traffic factor by dividing total traffic by total length.
     *  
     * @param path The list of intersections representing the path
     * @return A double array containing the total length, average experienced traffic factor, and total traffic of the path (in that order)
     */
    public double[] pathInformation(ArrayList<Intersection> path) {
        double[] data = new double[3];

        for(int i = 1; i < path.size(); i++) {

            Block temp = rutgers.adj(rutgers.findIntersection(path.get(i-1).getCoordinate()));
            Block curr = temp;

            while(curr != null) {
                if( (curr.getLastEndpoint().equals(path.get(i)) && curr.getFirstEndpoint().equals(path.get(i-1))) || (curr.getFirstEndpoint().equals(path.get(i)) && curr.getLastEndpoint().equals(path.get(i-1)))) {
                    data[0] += blockLength(curr);
                    data[2] += curr.getTraffic();
                }
                curr = curr.getNext();
            }
        }
        data[1] = data[2] / data[0];
        return data; // Replace this line, it is provided so the code compiles
    }

    /**
     * Calculates the Euclidean distance between two coordinates.
     * PROVIDED - do not modify
     * 
     * @param a The first coordinate
     * @param b The second coordinate
     * @return The Euclidean distance between the two coordinates
     */
    private double coordinateDistance(Coordinate a, Coordinate b) {
        // PROVIDED METHOD

        double dx = a.getX() - b.getX();
        double dy = a.getY() - b.getY();
        return Math.sqrt(dx * dx + dy * dy);
    }

    /**
     * **DO NOT MODIFY THIS METHOD**
     * 
     * Calculates and returns a randomized traffic factor for the block based on a Gaussian distribution.
     * 
     * This method generates a random traffic factor to simulate varying traffic conditions for each block:
     * - < 1 for good (faster) conditions
     * - = 1 for normal conditions
     * - > 1 for bad (slower) conditions
     * 
     * The traffic factor is generated with a Gaussian distribution centered at 1, with a standard deviation of 0.2.
     * 
     * Constraints:
     * - The traffic factor is capped between a minimum of 0.5 and a maximum of 1.5 to avoid extreme values.
     * 
     * @param block The block for which the traffic factor is calculated
     * @return A randomized traffic factor for the block
     */
    public double blockTrafficFactor(Block block) {
        double rand = StdRandom.gaussian(1, 0.2);
        rand = Math.max(rand, 0.5);
        rand = Math.min(rand, 1.5);
        return rand;
    }

    /**
     * Calculates the traffic on a block by the product of its length and its traffic factor.
     * 
     * @param block The block for which traffic is being calculated
     * @return The calculated traffic value on the block
     */
    public double blockTraffic(Block block) {
        // PROVIDED METHOD
        
        return block.getTrafficFactor() * block.getLength();
    }

    public Network getRutgers() {
        return rutgers;
    }




    
    








}
