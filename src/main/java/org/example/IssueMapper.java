package org.example;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Maps a GitHub issue object to a YouTrack issue JSON structure.
 * Compatible with YouTrack Cloud REST API (/api/issues).
 */
public class IssueMapper {

    public static JSONObject toYouTrackFormat(JSONObject ghIssue, String projectId) {
        JSONObject ytIssue = new JSONObject();

        ytIssue.put("project", new JSONObject()
                .put("id", projectId)
                .put("$type", "Project"));

        ytIssue.put("summary", ghIssue.optString("title", "Untitled issue"));
        ytIssue.put("description", ghIssue.optString("body", ""));

        String ghState = ghIssue.optString("state", "open");
        String ytState = ghState.equalsIgnoreCase("open") ? "Open" : "Done";

        JSONObject stateField = new JSONObject()
                .put("$type", "SingleEnumIssueCustomField")
                .put("name", "State")
                .put("value", new JSONObject()
                        .put("name", ytState)
                        .put("$type", "StateBundleElement"));

        JSONArray customFields = new JSONArray().put(stateField);

        if (ghIssue.has("assignee") && !ghIssue.isNull("assignee")) {
            JSONObject assignee = ghIssue.getJSONObject("assignee");
            String login = assignee.optString("login", "");
            if (!login.isEmpty()) {
                JSONObject assigneeField = new JSONObject()
                        .put("$type", "SingleUserIssueCustomField")
                        .put("name", "Assignee")
                        .put("value", new JSONObject()
                                .put("login", login)
                                .put("$type", "User"));
                customFields.put(assigneeField);
            }
        }

        ytIssue.put("customFields", customFields);

        return ytIssue;
    }
}

