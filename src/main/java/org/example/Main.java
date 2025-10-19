package org.example;

import org.json.JSONArray;
import org.json.JSONObject;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

public class Main {

    public static void main(String[] args) throws Exception {
        Config cfg = Config.load();
        GitHubClient github = new GitHubClient(cfg.githubToken);
        YouTrackClient youtrack = new YouTrackClient(cfg.ytBaseUrl, cfg.ytToken);
        IssueMappingStore store = new IssueMappingStore();

        System.out.println("Synchronization started");

        System.out.println("Import initial issues");
        JSONArray allIssues = github.fetchIssues(cfg.githubOwner, cfg.githubRepo);
        for (int i = 0; i < allIssues.length(); i++) {
            JSONObject ghIssue = allIssues.getJSONObject(i);

            int ghNumber = ghIssue.getInt("number");
            if (!store.contains(ghNumber)) {
                JSONObject ytIssue = IssueMapper.toYouTrackFormat(ghIssue, cfg.ytProjectId);
                String ytId = youtrack.createIssue(cfg.ytProjectId, ytIssue);
                store.put(ghNumber, ytId);
                System.out.println("Imported existing GitHub issue #" + ghNumber + " -> " + ytId);
            }
        }

        Instant lastChecked = Instant.now().minus(5, ChronoUnit.MINUTES);

        while (true) {
            try {
                Instant since = lastChecked.minus(20, ChronoUnit.SECONDS);
                String sinceIso = since.truncatedTo(ChronoUnit.SECONDS).toString();
                System.out.println("Checking GitHub for updates since " + sinceIso);

                JSONArray updates = github.fetchIssuesUpdatedSince(cfg.githubOwner, cfg.githubRepo, sinceIso);
                int updatedCount = 0;

                for (int i = 0; i < updates.length(); i++) {
                    JSONObject ghIssue = updates.getJSONObject(i);

                    int ghNumber = ghIssue.getInt("number");

                    if (!store.contains(ghNumber)) {
                        JSONObject ytIssue = IssueMapper.toYouTrackFormat(ghIssue, cfg.ytProjectId);
                        String ytId = youtrack.createIssue(cfg.ytProjectId, ytIssue);
                        store.put(ghNumber, ytId);
                        System.out.println("New GitHub issue #" + ghNumber + " imported as " + ytId);
                        continue;
                    }

                    String ytId = store.get(ghNumber);
                    JSONObject payload = new JSONObject();
                    payload.put("summary", ghIssue.optString("title", "Untitled issue"));
                    payload.put("description", ghIssue.optString("body", ""));

                    String ghState = ghIssue.optString("state", "open");
                    String ytState = ghState.equalsIgnoreCase("open") ? "Open" : "Done";
                    JSONObject stateField = new JSONObject()
                            .put("name", "State")
                            .put("$type", "SingleEnumIssueCustomField")
                            .put("value", new JSONObject()
                                    .put("name", ytState)
                                    .put("$type", "StateBundleElement"));

                    JSONObject assigneeField = new JSONObject()
                            .put("name", "Assignee")
                            .put("$type", "SingleUserIssueCustomField");
                    if (ghIssue.has("assignee") && !ghIssue.isNull("assignee")) {
                        String login = ghIssue.getJSONObject("assignee").optString("login", null);
                        if (login != null && !login.isEmpty()) {
                            assigneeField.put("value", new JSONObject()
                                    .put("login", login)
                                    .put("$type", "User"));
                        } else {
                            assigneeField.put("value", JSONObject.NULL);
                        }
                    } else {
                        assigneeField.put("value", JSONObject.NULL);
                    }

                    payload.put("customFields", new org.json.JSONArray()
                            .put(stateField)
                            .put(assigneeField));

                    try {
                        youtrack.updateIssue(ytId, payload);
                        updatedCount++;
                        System.out.println("Synchronized GH " + ghNumber + " -> YT " + ytId);
                    } catch (Exception e) {
                        System.err.println("Failed to update YT issue");
                    }
                }

                System.out.println("Updated " + updatedCount + " issue(s).");
            } catch (Exception e) {
                System.err.println("Error: " + e.getMessage());
            }

            lastChecked = Instant.now();

            try {
                Thread.sleep(10_000);
            } catch (InterruptedException ie) {
                System.out.println("Shutting down.");
                return;
            }
        }
    }
}
