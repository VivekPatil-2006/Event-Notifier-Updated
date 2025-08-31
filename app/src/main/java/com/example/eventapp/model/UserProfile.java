package com.example.eventapp.model;

public class UserProfile {
    private String PHONENUMBER;
    private String NAME;
    private String PROFILEIMAGE;
    private long CREATED_AT;

    // Empty constructor (Firestore needs this)
    public UserProfile() {}

    public UserProfile(String PHONENUMBER, String NAME, String PROFILEIMAGE, long CREATED_AT) {
        this.PHONENUMBER = PHONENUMBER;
        this.NAME = NAME;
        this.PROFILEIMAGE = PROFILEIMAGE;
        this.CREATED_AT = CREATED_AT;
    }

    public String getPHONENUMBER() {
        return PHONENUMBER;
    }

    public void setPHONENUMBER(String PHONENUMBER) {
        this.PHONENUMBER = PHONENUMBER;
    }

    public String getNAME() {
        return NAME;
    }

    public void setNAME(String NAME) {
        this.NAME = NAME;
    }

    public String getPROFILEIMAGE() {
        return PROFILEIMAGE;
    }

    public void setPROFILEIMAGE(String PROFILEIMAGE) {
        this.PROFILEIMAGE = PROFILEIMAGE;
    }

    public long getCREATED_AT() {
        return CREATED_AT;
    }

    public void setCREATED_AT(long CREATED_AT) {
        this.CREATED_AT = CREATED_AT;
    }
}
