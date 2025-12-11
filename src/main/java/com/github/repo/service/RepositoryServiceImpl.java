package com.github.repo.service;

import com.github.repo.dto.GitHubApiResponseDTO;
import com.github.repo.dto.RepositoryResponseDTO;
import com.github.repo.exception.ResourceNotFoundException;
import com.github.repo.model.RepositoryEntity;
import com.github.repo.repository.RepositoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RepositoryServiceImpl implements RepositoryService {

    private final RestTemplate restTemplate;
    private final RepositoryRepository repositoryRepository;

    @Value("${github.api.url}")
    private String githubApiUrl;

    @Override
    public RepositoryResponseDTO getRepositoryDetails(String owner, String repoName) {
        // 1. First check database cache
        Optional<RepositoryEntity> cachedRepo = repositoryRepository.findByOwnerAndRepoName(owner, repoName);
        if (cachedRepo.isPresent()) {
            return mapEntityToResponseDTO(cachedRepo.get());
        }

        // 2. Cache miss, call GitHub API
        String githubApiUrl = String.format("%s/%s/%s", this.githubApiUrl, owner, repoName);
        GitHubApiResponseDTO githubResponse;
        try {
            githubResponse = restTemplate.getForObject(githubApiUrl, GitHubApiResponseDTO.class);
        } catch (Exception e) {
            throw new ResourceNotFoundException("Repository not found: " + owner + "/" + repoName);
        }

        if (githubResponse == null) {
            throw new ResourceNotFoundException("Repository not found: " + owner + "/" + repoName);
        }

        // 3. Save to database cache
        RepositoryEntity repoEntity = RepositoryEntity.builder()
                .owner(owner)
                .repoName(repoName)
                .fullName(githubResponse.getFullName())
                .description(githubResponse.getDescription())
                .cloneUrl(githubResponse.getCloneUrl())
                .stars(githubResponse.getStars())
                .createdAt(githubResponse.getCreatedAt().withZoneSameInstant(ZoneOffset.UTC).toLocalDateTime())
                .cachedAt(LocalDateTime.now())
                .build();
        repositoryRepository.save(repoEntity);

        // 4. Convert to response DTO
        return mapGitHubResponseToDTO(githubResponse);
    }

    // Convert entity to response DTO
    private RepositoryResponseDTO mapEntityToResponseDTO(RepositoryEntity entity) {
        return RepositoryResponseDTO.builder()
                .fullName(entity.getFullName())
                .description(entity.getDescription())
                .cloneUrl(entity.getCloneUrl())
                .stars(entity.getStars())
                .createdAt(entity.getCreatedAt())
                .build();
    }

    // Convert GitHub API response to DTO
    private RepositoryResponseDTO mapGitHubResponseToDTO(GitHubApiResponseDTO githubResponse) {
        return RepositoryResponseDTO.builder()
                .fullName(githubResponse.getFullName())
                .description(githubResponse.getDescription())
                .cloneUrl(githubResponse.getCloneUrl())
                .stars(githubResponse.getStars())
                .createdAt(githubResponse.getCreatedAt().withZoneSameInstant(ZoneOffset.UTC).toLocalDateTime())
                .build();
    }
}