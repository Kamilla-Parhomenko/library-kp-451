package com.example.demo.library.controller;

import com.example.demo.library.model.dto.author.AuthorResponse;
import com.example.demo.library.model.entity.Author;
import com.example.demo.library.service.AuthorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/authors")
@SecurityRequirement(name = "bearerauth")
@Tag(name = "AuthorAPI Controller", description = "endpoints for authors")
public class AuthorController {

    private final AuthorService auservice;

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @Operation(summary = "get all authors", description = "returns all authors from db")
    @GetMapping("/")
    public List<Author> getAllAuthors(){
        return auservice.getAll();
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @Operation(summary = "get all authors paginated", description = "returns all authors in paginated format")
    @GetMapping("/paginated")
    public Page<AuthorResponse> getAllPaginated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size
    ) {
        return auservice.getAllPaginated(page, size);
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @Operation(summary = "get author by id", description = "returns author by id")
    @GetMapping("/{id}")
    @Parameter(description = "unique author id")
    public Author getAuthorById(@PathVariable Long id){return auservice.getAuthorById(id);}

    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "author created!"),
            @ApiResponse(responseCode = "400", description = "invalid request data."),
            @ApiResponse(responseCode = "401", description = "authentification required"),
            @ApiResponse(responseCode = "403", description = "admin accsess required")
    })
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "create an author", description = "creates authors")
    @PostMapping("/")
    public Author createAuthor(@RequestBody Author author){
        return auservice.create(author);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "update author", description = "updates authors by id")
    @PutMapping("/update/{id}")
    public Author updateAuthor(@RequestBody Author author, @PathVariable Long id){
        return auservice.update(author, id);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "delete author", description = "deletes author by id")
    @DeleteMapping("/delete/{id}")
    public void deleteAuthor(Long id){
        auservice.delete(id);
    }
}
