package edu.murray.UniLife.MainFunctions;

public class PreferenceProfile {
    // weights: higher values carry more "importance" for thr matching algorithim
    public static final int W_BED_TIME = 3;
    public static final int W_WAKE_TIME = 3;
    public static final int W_STUDY_ENV = 2;
    public static final int W_CLEANLINESS = 3;
    public static final int W_QUIET_LIVING = 5;
    public static final int W_SNORING = 1;
    public static final int W_VISITORS = 2;
    public static final int W_SLEEP_HABITS = 2;
    public static final int W_MUSIC = 2;

    // scales: stores the int indexes corresponding to each selection
    private int bedTime;        // 0: 8PM, 1: 9PM, 2: 10PM, 3: 11PM, 4: 12AM, 5: 1AM 
    private int wakeTime;       // 0: 5AM, 1: 6AM, 2: 7AM, 3: 8AM, 4: 9AM, 5: 10AM 
    private int studyEnv;       // 0: Silence, 1: Mostly quiet, 2: Light noise, 3: Music ok, 4: Much noise okay
    private int cleanliness;    // 0: Very clean, 1: Somewhat clean, 2: Average, 3: Messy 
    private int quietLiving;    // 0: No, 1: Yes 
    private int snoring;        // 0: No, 1: Yes 
    private int visitors;       // 0: Never, 1: On occasion, 2: Frequently, 3: Overnight 
    private int sleepHabits;    // 0: Heavy sleeper, 1: Medium, 2: Light sleeper 
    private int musicPref;      // 0: Headphones ok, 1: Out loud quietly, 2: Out loud loudly

    //constructor for initializing a student's preference profile with all the 9 question values
    public PreferenceProfile(int bedTime, int wakeTime, int studyEnv, int cleanliness,
                             int quietLiving, int snoring, int visitors, int sleepHabits, int musicPref) {
        this.bedTime = bedTime;
        this.wakeTime = wakeTime;
        this.studyEnv = studyEnv;
        this.cleanliness = cleanliness;
        this.quietLiving = quietLiving;
        this.snoring = snoring;
        this.visitors = visitors;
        this.sleepHabits = sleepHabits;
        this.musicPref = musicPref;
    }

    // getters
    public int getBedTime() {
         return bedTime; }
    public int getWakeTime() {
         return wakeTime; }
    public int getStudyEnv() {
         return studyEnv; }
    public int getCleanliness() {
         return cleanliness; }
    public int getQuietLiving() {
         return quietLiving; }
    public int getSnoring() {
         return snoring; }
    public int getVisitors() { 
        return visitors; }
    public int getSleepHabits() {
         return sleepHabits; }
    public int getMusicPref() {
         return musicPref; }
}