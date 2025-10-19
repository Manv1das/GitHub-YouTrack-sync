package org.example;

import org.json.JSONObject;
import java.io.IOException;
import java.net.URI;
import java.net.http.*;

public class YouTrackClient {
    private final String baseUrl;
    private final String token;

    public YouTrackClient(String baseUrl, String token) {
        this.baseUrl = baseUrl;
        this.token = token;
    }

    public String createIssue(String projectId, JSONObject issueData) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/issues?fields=id,idReadable"))
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(issueData.toString()))
                .build();

        System.out.println("Sending to YouTrack:");
        System.out.println(issueData.toString(2));

        HttpResponse<String> response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200 && response.statusCode() != 201) {
            throw new IOException("Failed to add YouTrack issue: " + response.body());
        }

        JSONObject resp = new JSONObject(response.body());
        // YouTrack returns both "id" (UUID) and "idReadable" (like TP-23)
        String issueId = resp.has("idReadable") ? resp.getString("idReadable") : resp.getString("id");
        System.out.println("Created YouTrack issue: " + issueId);
        return issueId;
    }

    public void updateIssue(String issueId, JSONObject body) throws IOException, InterruptedException {
        String fields = "customFields(id,name,value(avatarUrl,buildLink,color(id),fullName,id,isResolved,localizedName,login,minutes,name,presentation,text))," +
                "summary";
        String url = baseUrl + "/api/issues/" + issueId + "?fields=" + fields;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Authorization", "Bearer " + token)
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();

        System.out.println("PATCH YouTrack " + issueId + " with:");
        System.out.println(body.toString(2));

        HttpResponse<String> response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("Failed to update YouTrack issue " + issueId + ": " + response.statusCode() + " " + response.body());
        }

        System.out.println("Updated " + issueId + " -> response:");
        System.out.println(new JSONObject(response.body()).toString(2));
    }

}
