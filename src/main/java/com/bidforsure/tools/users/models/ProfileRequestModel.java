package com.bidforsure.tools.users.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor

@ToString
public class ProfileRequestModel {
    private String email;
    private String fullName;
    private String phoneNumber;
    private String gst;
    private String city;
    private String state;
    private String address;
}
