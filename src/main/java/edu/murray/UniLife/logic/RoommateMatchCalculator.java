package edu.murray.UniLife.logic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import edu.murray.UniLife.MainFunctions.PreferenceProfile;
import edu.murray.UniLife.MainFunctions.Student;

//calculates the compatibility score between all roommate matches
public class RoommateMatchCalculator {

    //inner class representing a pairing result for the user with a % score
    public static class MatchResult implements Comparable<MatchResult> {
        public final Student student;
        public final double compatibilityPercentage;

        //constructor to make the match results
        public MatchResult(Student student, double compatibilityPercentage) {
            this.student = student;
            this.compatibilityPercentage = compatibilityPercentage;
        }

        @Override
        //compares the match results in descending order of compatibility
        public int compareTo(MatchResult other) {
            return Double.compare(other.compatibilityPercentage, this.compatibilityPercentage);
        }
    }

    //calculates the compatibility score using the weighted preference profile
    public static double calculateMatch(PreferenceProfile p1, PreferenceProfile p2) {
        if (p1 == null || p2 == null) return 0.0;

        double penalty = 0;
        //get the weighted difference between the 2 users accross all 9 lifestyle choices
        penalty += PreferenceProfile.W_BED_TIME * Math.abs(p1.getBedTime() - p2.getBedTime());
        penalty += PreferenceProfile.W_WAKE_TIME * Math.abs(p1.getWakeTime() - p2.getWakeTime());
        penalty += PreferenceProfile.W_STUDY_ENV * Math.abs(p1.getStudyEnv() - p2.getStudyEnv());
        penalty += PreferenceProfile.W_CLEANLINESS * Math.abs(p1.getCleanliness() - p2.getCleanliness());
        penalty += PreferenceProfile.W_QUIET_LIVING * Math.abs(p1.getQuietLiving() - p2.getQuietLiving());
        penalty += PreferenceProfile.W_SNORING * Math.abs(p1.getSnoring() - p2.getSnoring());
        penalty += PreferenceProfile.W_VISITORS * Math.abs(p1.getVisitors() - p2.getVisitors());
        penalty += PreferenceProfile.W_SLEEP_HABITS * Math.abs(p1.getSleepHabits() - p2.getSleepHabits());
        penalty += PreferenceProfile.W_MUSIC * Math.abs(p1.getMusicPref() - p2.getMusicPref());

        // Max possible penalty = (3*5) + (3*5) + (2*4) + (3*3) + (5*1) + (1*1) + (2*3) + (2*2) + (2*2) = 67
        double maxPenalty = (PreferenceProfile.W_BED_TIME * 5) +
                            (PreferenceProfile.W_WAKE_TIME * 5) +
                            (PreferenceProfile.W_STUDY_ENV * 4) +
                            (PreferenceProfile.W_CLEANLINESS * 3) +
                            (PreferenceProfile.W_QUIET_LIVING * 1) +
                            (PreferenceProfile.W_SNORING * 1) +
                            (PreferenceProfile.W_VISITORS * 3) +
                            (PreferenceProfile.W_SLEEP_HABITS * 2) +
                            (PreferenceProfile.W_MUSIC * 2);

        //converts the penalty score to a 100% scale score
        double score = 100.0 * (1.0 - (penalty / maxPenalty));
        return Math.round(score * 10.0) / 10.0; // round to 1 decimal place
    }

    //filters through all students and calculates the compatibility against the current user
    //and returns the top sorted matches
    public static List<MatchResult> getTopMatches(Student current, List<Student> allStudents) {
        List<MatchResult> results = new ArrayList<>();
        for (Student candidate : allStudents) {
            //excludes the user themselves as well as anyone not looking for a roommate (unused)
            if (!candidate.getStudentId().equals(current.getStudentId()) && candidate.isLookingForRoommate()) {
                double score = calculateMatch(current.getPreferences(), candidate.getPreferences());
                results.add(new MatchResult(candidate, score));
            }
        }
        //sorts the results using MatchResult's compareTo method
        //so it puts the highest compatibility first
        Collections.sort(results);
        return results;
    }
}