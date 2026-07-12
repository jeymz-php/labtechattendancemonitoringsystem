package com.activity.labtechattendancemonitoringsystem;

public class ScheduleDayItem {
    private int day_of_week;
    private String day_name;
    private boolean is_duty;
    private String start_time;
    private String end_time;

    public int getDayOfWeek() { return day_of_week; }
    public String getDayName() { return day_name; }
    public boolean isDuty() { return is_duty; }
    public String getStartTime() { return start_time; }
    public String getEndTime() { return end_time; }
}