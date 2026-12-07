package com.example.demo.library.model.dto.book;


import com.example.demo.library.model.entity.Author;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@RequiredArgsConstructor
public class BookRequest {

    @NotBlank(message = "title is required")
    @Size(min = 2, max = 200)
    @Schema(description = "book title", example = "Harry Potter")
    private String title;

    @NotNull(message = "genre is required")
    @Positive(message = "price must be more than zero")
    private Double price;

    @NotBlank(message = "genre is required")
    @Size(min = 2, max = 200)
    private String genre;

    @NotBlank(message = "author is required")
    private Author author;

    public BookRequest(String title, Double price, Author author) {
        this.title = title;
        this.price = price;
        this.author = author;
    }
}
