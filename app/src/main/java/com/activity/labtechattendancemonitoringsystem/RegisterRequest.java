package com.activity.labtechattendancemonitoringsystem;

public class RegisterRequest {
    private String full_name;
    private String student_number;
    private String campus;
    private String program;
    private String email;

    public RegisterRequest(String fullName, String studentNumber, String campus, String program, String email) {
        this.full_name = fullName;
        this.student_number = studentNumber;
        this.campus = campus;
        this.program = program;
        this.email = email;
    }
}