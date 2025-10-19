package org.example;

import org.json.JSONArray;
import java.io.IOException;
import java.net.URI;
import java.net.http.*;

public class GitHubClient {
    private final String baseUrl = "https://api.github.com";
    private final String token;

    public GitHubClient(String token) {
        this.token = token;
    }

    public JSONArray fetchIssues(String owner, String repo) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/repos/" + owner + "/" + repo + "/issues"))
                .header("Authorization", "token " + token)
                .header("Accept", "application/vnd.github+json")
                .build();

        HttpResponse<String> response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("Failed to fetch issues from GitHub: " + response.statusCode());
        }

        return new JSONArray(response.body());
    }

    public JSONArray fetchIssuesUpdatedSince(String owner, String repo, String sinceIsoTime)
            throws IOException, InterruptedException {
        String url = baseUrl + "/repos/" + owner + "/" + repo + "/issues?since=" + sinceIsoTime;
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Authorization", "token " + token)
                .header("Accept", "application/vnd.github+json")
                .build();

        HttpResponse<String> response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("Failed to fetch issues: " + response.body());
        }
        return new JSONArray(response.body());
    }
}
