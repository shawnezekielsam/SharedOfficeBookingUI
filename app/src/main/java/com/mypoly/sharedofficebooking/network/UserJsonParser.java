package com.mypoly.sharedofficebooking.network;

import com.mypoly.sharedofficebooking.model.User;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public final class UserJsonParser {
    private UserJsonParser() {
    }

    public static String toJson(User user) throws JSONException {
        JSONObject obj = new JSONObject();
        obj.put("username", user.getUsername());
        obj.put("password", user.getPassword());
        obj.put("firstname", user.getFirstname());
        obj.put("lastname", user.getLastname());
        obj.put("email", user.getEmail());
        obj.put("contact", user.getContact());
        obj.put("usertype", user.getUsertype());
        return obj.toString();
    }

    public static List<User> parseUserList(String responseBody) throws JSONException {
        List<User> users = new ArrayList<>();
        if (responseBody == null || responseBody.trim().isEmpty()) {
            return users;
        }
        JSONObject root = new JSONObject(responseBody);
        JSONArray array = root.optJSONArray("users");
        if (array == null) {
            return users;
        }
        for (int i = 0; i < array.length(); i++) {
            JSONObject item = array.optJSONObject(i);
            if (item != null) {
                users.add(parseUserObject(item));
            }
        }
        return users;
    }

    public static User parseSingleUser(String responseBody) throws JSONException {
        JSONObject root = new JSONObject(responseBody);
        JSONObject userObj = root.optJSONObject("user");
        if (userObj == null) {
            userObj = root;
        }
        return parseUserObject(userObj);
    }

    public static String parseMessage(String responseBody, String fallback) {
        if (responseBody == null || responseBody.trim().isEmpty()) {
            return fallback;
        }
        try {
            JSONObject root = new JSONObject(responseBody);
            if (root.has("message")) {
                return root.optString("message", fallback);
            }
            if (root.has("detail")) {
                return root.optString("detail", fallback);
            }
        } catch (JSONException ignored) {
        }
        return fallback;
    }

    private static User parseUserObject(JSONObject obj) {
        String id = obj.optString("_id", obj.optString("id", ""));
        return new User(
                id,
                obj.optString("username", ""),
                obj.optString("password", ""),
                obj.optString("firstname", ""),
                obj.optString("lastname", ""),
                obj.optString("email", ""),
                obj.optString("contact", ""),
                obj.optString("usertype", "employee")
        );
    }
}