package com.example.demo.library.model.dto.author;


import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AuthorRequest {
    @NotBlank
    private String fullname;
    @NotBlank
    private String country;
    @NotBlank
    private String birthdate;

}
