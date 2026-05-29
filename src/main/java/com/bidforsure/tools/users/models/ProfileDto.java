package com.bidforsure.tools.users.models;


import jakarta.validation.constraints.Pattern;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class ProfileDto {
    private String email;
    private String fullName;
    private String phoneNumber;
    private String gst;
    private String city;
    private String state;
    private String address;
}
