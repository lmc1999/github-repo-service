package com.github.repo;

import com.github.repo.dto.RepositoryResponseDTO;
import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class RepositoryControllerE2ETest {

    @LocalServerPort
    private int port;

    @BeforeEach
    public void setup() {
        RestAssured.baseURI = "http://localhost:" + port;
    }

    @Test
    public void testGetRepository_Success() {
        // TODO: Replace with your GitHub username and repository name
        String yourGithubUsername = "lmc1999";  //  GitHub username
        String yourRepoName = "github-repo-service";       // repository name
        
        given()
                .pathParam("owner", yourGithubUsername)
                .pathParam("repository-name", yourRepoName)
        .when()
                .get("/repositories/{owner}/{repository-name}")
        .then()
                .statusCode(200)
                .body("fullName", equalTo(yourGithubUsername + "/" + yourRepoName))
                .body("cloneUrl", containsString("https://github.com/" + yourGithubUsername + "/" + yourRepoName + ".git"))
                .body("stars", greaterThanOrEqualTo(0))
                .body("createdAt", notNullValue());
    }

    @Test
    public void testGetRepository_NotFound() {
        given()
                .pathParam("owner", "invalid-owner-12345")
                .pathParam("repository-name", "invalid-repo-67890")
        .when()
                .get("/repositories/{owner}/{repository-name}")
        .then()
                .statusCode(404);
    }
}