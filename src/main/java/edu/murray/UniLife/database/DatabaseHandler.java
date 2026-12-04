package edu.murray.UniLife.database;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import edu.murray.UniLife.MainFunctions.Admin;
import edu.murray.UniLife.MainFunctions.PreferenceProfile;
import edu.murray.UniLife.MainFunctions.Student;
import edu.murray.UniLife.MainFunctions.User;

public class DatabaseHandler {
    //declares the file path to the json for storing data
    private static final String FILE_PATH = "unilife_users.jsonl";

    public static void saveUser(User user) {
        List<User> users = loadAllUsers();
        boolean updated = false;

        //increments through the user list and if the email already exists, it updates the record
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getEmail().equalsIgnoreCase(user.getEmail())) {
                users.set(i, user);
                updated = true;
                break;
            }
        }
        //if not found, adds new user i to the list
        if (!updated) {
            users.add(user);
        }

        //logic for adding user to JSON file by incrementing a new line
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(FILE_PATH))) {
            for (User u : users) {
                writer.write(toJsonLine(u));
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    //loads all the records from the JSON into memory
    public static List<User> loadAllUsers() {
        List<User> list = new ArrayList<>();
        Path path = Paths.get(FILE_PATH);
       //if json is empty, returns an empty list instead of an error
        if (!Files.exists(path)) return list;

        //opens a buffered reader to read the file line by line
        //buffered reader is for line by line instead of char by char
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line;
            while ((line = reader.readLine()) != null) {
               //if line is blank, ignores it and still lets it pass as a valid JSON
                if (!line.trim().isEmpty()) {
                    User u = fromJsonLine(line);
                    if (u != null) list.add(u);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return list;
    }

    //returns only student users from the JSON
    //this was more important back when admin was in the picture
    public static List<Student> loadAllStudents() {
        List<Student> students = new ArrayList<>();
        for (User u : loadAllUsers()) {
            if (u instanceof Student) {
                students.add((Student) u);
            }
        }
        return students;
    }

    //authentication system for users signing in with a password and email
 public static User authenticate(String email, String password) {
    for (User u : loadAllUsers()) {
        if (u.getEmail().equalsIgnoreCase(email) && u.getPassword().equals(password)) {
            return u;
        }
    }
    
   //this was for admins originally but we already know that it dont matter
    if (email.equalsIgnoreCase("admin@murray.edu") && password.equals("admin123")) {
        Admin admin = new Admin("Faculty Admin", "01/01/1980", "Prefer not to say", "555-0199", email, password, "F999", "Director");
        saveUser(admin);
        return admin;
    }
    //if auth fails, returns null
    return null;
}

    //if you put a "" or \\ the JSON would freak out so this bans it
    private static String escape(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    //puts ALL the user data into one string so the JSON can be read line by line
    private static String toJsonLine(User u) {
        StringBuilder sb = new StringBuilder("{");
        sb.append("\"isAdmin\":").append(u.isAdmin()).append(",");
        sb.append("\"name\":\"").append(escape(u.getName())).append("\",");
        sb.append("\"birthdate\":\"").append(escape(u.getBirthdate())).append("\",");
        sb.append("\"gender\":\"").append(escape(u.getGender())).append("\",");
        sb.append("\"phone\":\"").append(escape(u.getPhoneNumber())).append("\",");
        sb.append("\"email\":\"").append(escape(u.getEmail())).append("\",");
        sb.append("\"password\":\"").append(escape(u.getPassword())).append("\",");

        //more stuff for admin. if this was an actual app it would be better thought out i swear
        if (u instanceof Admin) {
            Admin a = (Admin) u;
            sb.append("\"facultyId\":\"").append(escape(a.getFacultyId())).append("\",");
            sb.append("\"role\":\"").append(escape(a.getRole())).append("\"");
        } else if (u instanceof Student) {
            Student s = (Student) u;
            sb.append("\"studentId\":\"").append(escape(s.getStudentId())).append("\",");
            sb.append("\"preferredName\":\"").append(escape(s.getPreferredName())).append("\",");
            sb.append("\"bio\":\"").append(escape(s.getBio())).append("\",");
            sb.append("\"dorms\":\"").append(escape(String.join("|", s.getRankedDorms()))).append("\",");
            sb.append("\"linkedId\":\"").append(escape(s.getLinkedRoommateId())).append("\",");
            sb.append("\"looking\":").append(s.isLookingForRoommate()).append(",");

            //formats the 9 point preference profile into a comma seperated string for JSON readability
            PreferenceProfile p = s.getPreferences();
            if (p != null) {
                String prefs = String.format("%d,%d,%d,%d,%d,%d,%d,%d,%d",
                        p.getBedTime(), p.getWakeTime(), p.getStudyEnv(), p.getCleanliness(),
                        p.getQuietLiving(), p.getSnoring(), p.getVisitors(), p.getSleepHabits(), p.getMusicPref());
                sb.append("\"prefs\":\"").append(prefs).append("\"");
            } else {
                sb.append("\"prefs\":\"\"");
            }
        }
        sb.append("}");
        return sb.toString();
    }

    //uses regex to get the specific needed strings out of the JSON
    private static String extract(String json, String key) {
        Matcher m = Pattern.compile("\"" + key + "\":\"(.*?)\"").matcher(json);
        return m.find() ? m.group(1).replace("\\\"", "\"").replace("\\\\", "\\") : "";
    }

    //takes the info from the json and puts it into the program variables
    private static User fromJsonLine(String json) {
        boolean isAdmin = json.contains("\"isAdmin\":true");
        String name = extract(json, "name");
        String birthdate = extract(json, "birthdate");
        String gender = extract(json, "gender");
        String phone = extract(json, "phone");
        String email = extract(json, "email");
        String password = extract(json, "password");

        //useless
        if (isAdmin) {
            return new Admin(name, birthdate, gender, phone, email, password,
                    extract(json, "facultyId"), extract(json, "role"));
        } else {
            
         //useful: returns the student info to make a student object
            Student s = new Student(name, birthdate, gender, phone, email, password, extract(json, "studentId"));
            s.setPreferredName(extract(json, "preferredName"));
            s.setBio(extract(json, "bio"));
            
            //makes the json dorms list into an arraylist
            String dormStr = extract(json, "dorms");
            if (!dormStr.isEmpty()) {
                s.setRankedDorms(new ArrayList<>(Arrays.asList(dormStr.split("\\|"))));
            }
            //also didn't use RIP
            s.setLinkedRoommateId(extract(json, "linkedId"));
            s.setLookingForRoommate(json.contains("\"looking\":true"));

            //makes the preference profile from the JSON
            String prefStr = extract(json, "prefs");
            if (!prefStr.isEmpty()) {
                String[] parts = prefStr.split(",");
                if (parts.length == 9) {
                    s.setPreferences(new PreferenceProfile(
                            Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2]),
                            Integer.parseInt(parts[3]), Integer.parseInt(parts[4]), Integer.parseInt(parts[5]),
                            Integer.parseInt(parts[6]), Integer.parseInt(parts[7]), Integer.parseInt(parts[8])
                    ));
                }
            }
            //finally returns the student s from all the JSON data
            return s;
        }
    }
}