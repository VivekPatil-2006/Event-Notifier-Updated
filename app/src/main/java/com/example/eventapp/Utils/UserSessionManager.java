package com.example.eventapp.Utils;

import android.content.Context;
import android.content.SharedPreferences;

public class UserSessionManager {
    private static final String PREF_NAME = "user_session";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_PHONE_NUMBER = "phone_number";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_PROFILE_IMAGE = "profile_image";

    private SharedPreferences sharedPreferences;
    private SharedPreferences.Editor editor;

    public UserSessionManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
    }

    public void createUserSession(String userId, String phoneNumber, String userName, String profileImage) {
        editor.putString(KEY_USER_ID, userId);
        editor.putString(KEY_PHONE_NUMBER, phoneNumber);
        editor.putString(KEY_USER_NAME, userName);
        editor.putString(KEY_PROFILE_IMAGE, profileImage);
        editor.apply();
    }

    public String getUserId() {
        return sharedPreferences.getString(KEY_USER_ID, null);
    }

    public String getPhoneNumber() {
        return sharedPreferences.getString(KEY_PHONE_NUMBER, null);
    }

    public String getUserName() {
        return sharedPreferences.getString(KEY_USER_NAME, null);
    }

    public String getProfileImage() {
        return sharedPreferences.getString(KEY_PROFILE_IMAGE, null);
    }

    public boolean isUserLoggedIn() {
        return getUserId() != null;
    }

    public void updateUserName(String userName) {
        editor.putString(KEY_USER_NAME, userName);
        editor.apply();
    }

    public void updateProfileImage(String profileImage) {
        editor.putString(KEY_PROFILE_IMAGE, profileImage);
        editor.apply();
    }

    public void clearSession() {
        editor.clear();
        editor.apply();
    }

    // Method to store only phone number (for verification process)
    public void storePhoneNumber(String phoneNumber) {
        editor.putString(KEY_PHONE_NUMBER, phoneNumber);
        editor.apply();
    }

    // Check if phone number exists in session
    public boolean hasPhoneNumber() {
        return getPhoneNumber() != null;
    }

    // Clear only phone number (keep other session data)
    public void clearPhoneNumber() {
        editor.remove(KEY_PHONE_NUMBER);
        editor.apply();
    }
}