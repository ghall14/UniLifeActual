package edu.murray.UniLife.MainFunctions;

import java.util.ArrayList;
import java.util.List;

//inheirts from the base user class so both admin and student can be made on the same framework
public class Student extends User {
    private String studentId;
    private String preferredName;
    private String bio; // max 150 char
    private List<String> rankedDorms; // puts the dorm in a 3 tiered list
    private String linkedRoommateId;  // gives the ability to "group" roommates together (did not get implemented :| )
    private boolean lookingForRoommate;
    private PreferenceProfile preferences;

    //constructor to initialize student info and set defualt values 
    public Student(String name, String birthdate, String gender, String phoneNumber,
                   String email, String password, String studentId) {
        super(name, birthdate, gender, phoneNumber, email, password);
        this.studentId = studentId;
        this.preferredName = name; //sets the preferred name to full name by default
        this.bio = "";
        this.rankedDorms = new ArrayList<>();
        this.linkedRoommateId = "";
        this.lookingForRoommate = true; //also defaults to looking for a roommate (not implemented)
    }

    //overrides the abstract method to show its not an admin
    @Override
    public boolean isAdmin() {
         return false; }

    // getters and setters
    public String getStudentId() { 
        return studentId; }
    public String getPreferredName() { 
        return preferredName; }
    public void setPreferredName(String preferredName) {
         this.preferredName = preferredName; }

         //sets that the bio can be no longer than 150 chars
    public String getBio() {
         return bio; }
    public void setBio(String bio) {
        this.bio = bio.length() > 150 ? bio.substring(0, 150) : bio;
    }

    //getters and setters for ranked dorms
    public List<String> getRankedDorms() { 
        return rankedDorms; }
    public void setRankedDorms(List<String> rankedDorms) {
         this.rankedDorms = rankedDorms; }

    //gives the case for if it's empty
    public String getTopDorm() {
        return rankedDorms.isEmpty() ? "None Selected" : rankedDorms.get(0);
    }

    //did not use any of this I am not gonna lie
    public String getLinkedRoommateId() {
         return linkedRoommateId; }
    public void setLinkedRoommateId(String linkedRoommateId) {
         this.linkedRoommateId = linkedRoommateId; }

    public boolean isLookingForRoommate() {
         return lookingForRoommate; }
    public void setLookingForRoommate(boolean lookingForRoommate) { 
        this.lookingForRoommate = lookingForRoommate; }

    public PreferenceProfile getPreferences() {
         return preferences; }
    public void setPreferences(PreferenceProfile preferences) {
         this.preferences = preferences; }
}