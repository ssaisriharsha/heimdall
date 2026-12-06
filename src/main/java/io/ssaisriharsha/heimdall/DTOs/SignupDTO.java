package io.ssaisriharsha.heimdall.DTOs;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SignupDTO {
    @NotBlank
    private String name;
    @NotBlank
    @Size(min = 3, max = 15)
    private String username;
    @NotBlank
    @Email
    private String email;
    @NotBlank
    private String password;
}
