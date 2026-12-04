package edu.murray.UniLife.logic;

import java.util.LinkedHashMap;
import java.util.Map;

import edu.murray.UniLife.MainFunctions.Dormitory;
import edu.murray.UniLife.MainFunctions.Student;

//manages the dorm inventory, room configurations, and room assignments
public class DormAppManager {
    //maps the building names to their respective dorm objects using a hash map
    private Map<String, Dormitory> dorms = new LinkedHashMap<>();

    //constructor to make the default dorms with their details
    public DormAppManager() {
        dorms.put("Blazer Hall", new Dormitory(
                "Blazer Hall", "Double room with shared bathroom (2/room, 4/suite)", 2, 4, 530, 3200.0));
        dorms.put("Holmes Hall", new Dormitory(
                "Holmes Hall", "Single room with shared bathroom (1/room, 2/suite)", 1, 2, 450, 4500.0));
        dorms.put("Lewis Hall", new Dormitory(
                "Lewis Hall", "4 Single bedrooms, 2 baths, living area & kitchenette (4/unit)", 1, 4, 700, 4700.0));
    }

    //returns the map of all the dorms
    public Map<String, Dormitory> getDorms() { 
        return dorms; }

    // assigns students based off of their top suggestion, which i wanted to work into
    //the preference profile but didn't really have time for
    public String assignDorm(Student s1, Student s2) {
       //group size 2 if roommate is linked, 1 if not
        int groupSize = (s2 != null) ? 2 : 1;
       //iterates through the student's ranked preferences in order
        for (String dormName : s1.getRankedDorms()) {
            Dormitory d = dorms.get(dormName);
          //makes sure the dorm actually exists and has capacity
            if (d != null && d.hasSpace(groupSize)) {
                d.addOccupants(groupSize);
                return d.getName();
            }
        }
        //if everything is full, return a waitlisted status (unused)
        return "Waitlisted";
    }
}