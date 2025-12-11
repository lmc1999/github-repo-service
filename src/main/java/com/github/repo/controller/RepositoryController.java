package com.github.repo.controller;

import com.github.repo.dto.RepositoryResponseDTO;
import com.github.repo.service.RepositoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/repositories")
@RequiredArgsConstructor
@Tag(name = "Repository API", description = "API for fetching GitHub repository details")
public class RepositoryController {

    private final RepositoryService repositoryService;

    @GetMapping("/{owner}/{repository-name}")
    @Operation(summary = "Get repository details", description = "Fetch GitHub repository details (cached in MySQL)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved repository details",
                    content = @Content(schema = @Schema(implementation = RepositoryResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Repository not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<RepositoryResponseDTO> getRepository(
            @Parameter(description = "GitHub repository owner", example = "octocat")
            @PathVariable String owner,

            @Parameter(description = "GitHub repository name", example = "hello-world")
            @PathVariable("repository-name") String repoName) {

        RepositoryResponseDTO response = repositoryService.getRepositoryDetails(owner, repoName);
        return ResponseEntity.ok(response);
    }
}