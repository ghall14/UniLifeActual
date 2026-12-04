package edu.murray.UniLife.MainFunctions;

public class Dormitory {
    //variables specific to dormitory (half of these did not get used im ngl)
    private String name;
    private String styleDescription;
    private int perRoomCapacity;
    private int perSuiteCapacity;
    private int totalCapacity;
    private int currentOccupancy;
    private double costPerSemester;

    //constructor that initializes a dorm instance with each of the specifications for the building
    public Dormitory(String name, String styleDescription, int perRoomCapacity,
                     int perSuiteCapacity, int totalCapacity, double costPerSemester) {
        this.name = name;
        this.styleDescription = styleDescription;
        this.perRoomCapacity = perRoomCapacity;
        this.perSuiteCapacity = perSuiteCapacity;
        this.totalCapacity = totalCapacity;
        this.currentOccupancy = 0;
        this.costPerSemester = costPerSemester;
    }

    //didn't get used but checks if there is capacity
    public boolean hasSpace(int count) {
        return (currentOccupancy + count) <= totalCapacity;
    }

    //adds occupants to a space if there is enough space
    public void addOccupants(int count) {
        if (hasSpace(count)) {
            currentOccupancy += count;
        }
    }

    //getters for variables
    public String getName() { 
        return name; }
    public String getStyleDescription() { 
        return styleDescription; }
    public int getTotalCapacity() { 
        return totalCapacity; }
    public int getAvailableSpots() { 
        return totalCapacity - currentOccupancy; }
    public double getCostPerSemester() {
         return costPerSemester; }

    @Override
    //gives a summary string giving the dorm's details, cost, and avaliability 
    public String toString(){   
         return String.format("%s ($%.0f/sem) - %s | Available: %d/%d",
                name, costPerSemester, styleDescription, getAvailableSpots(), totalCapacity);
    }
}