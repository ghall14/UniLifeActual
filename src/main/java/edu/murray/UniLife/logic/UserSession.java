package edu.murray.UniLife.logic;

import edu.murray.UniLife.MainFunctions.User;

//tracks the currently logged in user accross different windows
public class UserSession {
    private static UserSession instance;
    private User currentUser;

    //private constructor
    private UserSession() {}

    //returns the shared insteance of the UserSession, creating it if does not exist yet
    public static UserSession getInstance() {
        if (instance == null) {
            instance = new UserSession();
        }
        return instance;
    }

    //returns the currently logged in user object
    public User getCurrentUser() {
         return currentUser; }
         //sets the currently active user object for the session
    public void setCurrentUser(User user) { 
        this.currentUser = user; }
        //clears the current user session when signing out
    public void clearSession() {
         this.currentUser = null; }
}