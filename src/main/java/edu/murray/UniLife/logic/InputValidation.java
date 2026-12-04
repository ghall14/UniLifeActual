package edu.murray.UniLife.logic;

import java.util.regex.Pattern;

//provides validaiton methods to make sure that user inputs fit the requirements
public class InputValidation {

    // makes sure a user has no numbers or a name longer than 30 chars
    public static boolean isValidName(String name) {
        if (name == null || name.trim().isEmpty() || name.length() > 30) return false;
        return !Pattern.compile(".*\\d.*").matcher(name).find();
    }

    // makes sure a phone number is 10 digits and only contains numbers
    public static boolean isValidPhoneNumber(String phone) {
        if (phone == null || phone.trim().isEmpty()) return false;
        String digitsOnly = phone.replaceAll("[^0-9]", "");
        return digitsOnly.length() <= 10 && digitsOnly.length() > 0 && phone.matches("[0-9\\-]+");
    }

    // makes sure the birthdate follows the MM/DD/YYYY format
    public static boolean isValidBirthdate(String dob) {
        if (dob == null) return false;
        return dob.matches("^(0[1-9]|1[0-2])/([0-2][0-9]|3[0-1])/\\d{4}$");
    }

    // must start with an M and be followed by 6 numbers
    public static boolean isValidStudentId(String studentId) {
        if (studentId == null) return false;
        return studentId.matches("^M\\d{6}$");
    }

    // Email: must have the @ symbol
    public static boolean isValidEmail(String email) {
        if (email == null) return false;
        return email.contains("@") && email.indexOf('@') > 0 && email.indexOf('@') < email.length() - 1;
    }

    // Password: is unable to be longer than 25 characters
    public static boolean isValidPassword(String password) {
        if (password == null) return false;
        return !password.isEmpty() && password.length() <= 25;
    }
}