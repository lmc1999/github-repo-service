package com.github.repo.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "GitHub repository information response DTO")
public class RepositoryResponseDTO {

    @Schema(description = "Repository full name", example = "octocat/hello-world")
    private String fullName;

    @Schema(description = "Repository description", example = "This is a test repository")
    private String description;

    @Schema(description = "Git clone URL", example = "https://github.com/octocat/hello-world.git")
    private String cloneUrl;

    @Schema(description = "Star count", example = "100")
    private Integer stars;

    @Schema(description = "Creation time", example = "2020-01-01T12:00:00")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createdAt;
}