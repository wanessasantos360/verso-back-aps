package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class LivroRequestDTO {

    @NotBlank
    @Size(max = 160)
    private String title;

    @NotBlank
    @Size(max = 120)
    private String author;

    @NotBlank
    private String cover;

    @Size(max = 1000)
    private String description;
}
