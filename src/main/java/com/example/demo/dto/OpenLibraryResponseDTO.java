package com.example.demo.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

// Desenho simples do JSON devolvido pelo /search.json do Open Library.
@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class OpenLibraryResponseDTO {

    private List<Doc> docs;

    @Getter
    @Setter
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Doc {

        private String key;
        private String title;

        @JsonProperty("author_name")
        private List<String> authorName;

        @JsonProperty("cover_i")
        private Integer coverI;

        private List<String> isbn;

        @JsonProperty("first_publish_year")
        private Integer firstPublishYear;
    }
}
