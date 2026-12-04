package com.example.demo.library.controller;

import com.example.demo.library.model.dto.author.AuthorResponse;
import com.example.demo.library.model.entity.Author;
import com.example.demo.library.service.AuthorService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/authors")
@SecurityRequirement(name = "bearerauth")
@Tag(name = "AuthorAPI Controller", description = "endpoints for authors")
public class AuthorController {

    private final AuthorService auservice;

    @GetMapping("/")
    public List<Author> getAllAuthors(){
        return auservice.getAll();
    }

    @GetMapping("/paginated")
    public Page<AuthorResponse> getAllPaginated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size
    ) {
        return auservice.getAllPaginated(page, size);
    }

    @GetMapping("/{id}")
    public Author getAuthorById(@PathVariable Long id){return auservice.getAuthorById(id);}

    @PostMapping("/")
    public Author createAuthor(@RequestBody Author author){
        return auservice.create(author);
    }

    @PutMapping("/update/{id}")
    public Author updateAuthor(@RequestBody Author author, @PathVariable Long id){
        return auservice.update(author, id);
    }

    @DeleteMapping("/delete/{id}")
    public void deleteAuthor(Long id){
        auservice.delete(id);
    }
}
