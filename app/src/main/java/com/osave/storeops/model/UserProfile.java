package com.osave.storeops.model;

import com.google.gson.annotations.SerializedName;

public class UserProfile {
    public String uid;
    public String name;
    public String email;
    public String password;
    public String role;
    public String branch;
    @SerializedName("member_type")
    public String memberType;

    public UserProfile() {}

    public UserProfile(String uid, String name, String email, String role, String branch, String memberType) {
        this.uid = uid;
        this.name = name;
        this.email = email;
        this.role = role;
        this.branch = branch;
        this.memberType = memberType;
    }
}
