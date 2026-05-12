package org.neonark.cli.model;

public class Warden {
    private final long id;
    private final String firstName;
    private final String lastName;        // optional — may be empty string
    private final String email;
    private final String identifierType;
    private final String identifierValue;
    private final String role;
    private final String employmentStatus;
    private final String clearanceLevel;
    private final String startDate;
    private final String endDate;         // optional — may be empty string
    private final String createdAt;

    public Warden(long id, String firstName, String lastName, String email,
                  String identifierType, String identifierValue, String role,
                  String employmentStatus, String clearanceLevel, String startDate,
                  String endDate, String createdAt) {
        this.id              = id;
        this.firstName       = firstName;
        this.lastName        = (lastName  == null || lastName.isBlank())  ? "" : lastName;
        this.email           = email;
        this.identifierType  = identifierType;
        this.identifierValue = identifierValue;
        this.role            = role;
        this.employmentStatus = employmentStatus;
        this.clearanceLevel  = clearanceLevel;
        this.startDate       = startDate;
        this.endDate         = (endDate == null || endDate.isBlank()) ? "" : endDate;
        this.createdAt       = createdAt;
    }

    public long   getId()              { return id; }
    public String getFirstName()       { return firstName; }
    public String getLastName()        { return lastName; }
    public String getEmail()           { return email; }
    public String getIdentifierType()  { return identifierType; }
    public String getIdentifierValue() { return identifierValue; }
    public String getRole()            { return role; }
    public String getEmploymentStatus(){ return employmentStatus; }
    public String getClearanceLevel()  { return clearanceLevel; }
    public String getStartDate()       { return startDate; }
    public String getEndDate()         { return endDate; }
    public String getCreatedAt()       { return createdAt; }
}
