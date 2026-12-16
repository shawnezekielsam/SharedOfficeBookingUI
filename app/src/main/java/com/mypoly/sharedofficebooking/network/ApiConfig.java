package com.mypoly.sharedofficebooking.network;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public final class ApiConfig {
    public static final String BASE_URL = "http://10.240.72.28/comp2000/coursework";
    public static final String STUDENT_ID = "BSCS2609166";
    public static final int CONNECT_TIMEOUT_MS = 10000;
    public static final int READ_TIMEOUT_MS = 10000;

    private ApiConfig() {
    }

    public static String createStudentUrl() {
        return BASE_URL + "/create_student/" + encode(STUDENT_ID);
    }

    public static String createUserUrl() {
        return BASE_URL + "/create_user/" + encode(STUDENT_ID);
    }

    public static String readAllUsersUrl() {
        return BASE_URL + "/read_all_users/" + encode(STUDENT_ID);
    }

    public static String readUserUrl(String userId) {
        return BASE_URL + "/read_user/" + encode(STUDENT_ID) + "/" + encode(userId);
    }

    public static String updateUserUrl(String userId) {
        return BASE_URL + "/update_user/" + encode(STUDENT_ID) + "/" + encode(userId);
    }

    public static String deleteUserUrl(String userId) {
        return BASE_URL + "/delete_user/" + encode(STUDENT_ID) + "/" + encode(userId);
    }

    private static String encode(String value) {
        try {
            return URLEncoder.encode(value == null ? "" : value.trim(), StandardCharsets.UTF_8.name())
                    .replace("+", "%20");
        } catch (UnsupportedEncodingException e) {
            return value == null ? "" : value.trim();
        }
    }
}