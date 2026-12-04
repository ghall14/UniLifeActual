package edu.murray.UniLife.MainFunctions;

//declares the general variables that will be used for both student and admin
public abstract class User {
     //protected classes so that student and admin can access them directly
    protected String name;
    protected String birthdate;
    protected String gender;
    protected String phoneNumber;
    protected String email;
    protected String password;

    //constructor that initializes common user credentials shared between admin and student
    public User(String name, String birthdate, String gender, String phoneNumber, String email, String password) {
        this.name = name;
        this.birthdate = birthdate;
        this.gender = gender;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.password = password;
    }

    //true or false for if they are an admin
    public abstract boolean isAdmin();

    // getters and setters
    public String getName() {
         return name; }
    public void setName(String name) {
         this.name = name; }

    public String getBirthdate() {
         return birthdate; }
    public void setBirthdate(String birthdate) {
         this.birthdate = birthdate; }

    public String getGender() {
         return gender; }
    public void setGender(String gender) {
         this.gender = gender; }

    public String getPhoneNumber() {
         return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) {
         this.phoneNumber = phoneNumber; }

    public String getEmail() {
         return email; }
    public void setEmail(String email) {
         this.email = email; }

    public String getPassword() {
         return password; }
    public void setPassword(String password) {
         this.password = password; }
}