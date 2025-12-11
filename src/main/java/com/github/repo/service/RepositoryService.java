package com.github.repo.service;

import com.github.repo.dto.RepositoryResponseDTO;

public interface RepositoryService {
    RepositoryResponseDTO getRepositoryDetails(String owner, String repoName);
}