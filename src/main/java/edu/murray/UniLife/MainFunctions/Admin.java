package edu.murray.UniLife.MainFunctions;

//I didn't really end up implementing this, I was mostly focused on the core student logic.
//The admin would be great if this was an actual applicaiton, but it doesn't really have much
//use running on a local machiene. 

public class Admin extends User {
    private String facultyId;
    private String role; 

    public Admin(String name, String birthdate, String gender, String phoneNumber,
                 String email, String password, String facultyId, String role) {
        super(name, birthdate, gender, phoneNumber, email, password);
        this.facultyId = facultyId;
        this.role = role;
    }

    @Override
    public boolean isAdmin() {
         return true; }

    public String getFacultyId() {
         return facultyId; }
    public String getRole() {
         return role; }
    public void setRole(String role) {
         this.role = role; }
}