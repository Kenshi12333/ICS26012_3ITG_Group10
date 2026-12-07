package ics26012.group10.data;


 
public class GroupInfo {

    public static final String APP_TITLE = "CPU & Disk Scheduling Simulator";
    public static final String COURSE = "ICS26012 - Operating Systems";
    public static final String TERM = "1st Semester, AY 2026-2027";
    public static final String SECTION = "3ITG";
    public static final int GROUP_NUMBER = 10;
    public static final String VERSION = "1.0";

    /** Each row: member name, coordination role, assigned algorithm. */
    public static final String[][] MEMBERS = {
        {"Juan Arden Gonzales", "Leader", "Priority (Non-preemptive)"},
        {"Gerome Dominic Gloria", "Documentation Lead", "Shortest Remaining Time First (SRTF)"},
        {"Luis Inigo Ramirez", "Video Lead", "SCAN"},
        {"Christine Faith Tabungar", "Testing Lead", "C-SCAN"},
    };
}
