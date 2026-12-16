package com.mypoly.sharedofficebooking.network;

import com.mypoly.sharedofficebooking.data.BookingValidator;
import com.mypoly.sharedofficebooking.data.OperationResult;
import com.mypoly.sharedofficebooking.model.User;

import java.util.List;

public class UserRepository implements UserDataSource {
    private final ApiClient apiClient;
    private final AppExecutors executors;

    public UserRepository(ApiClient apiClient, AppExecutors executors) {
        this.apiClient = apiClient;
        this.executors = executors;
    }

    public UserRepository() {
        this(new ApiClient(), AppExecutors.getInstance());
    }

    @Override
    public void createStudentDatabase(DataCallback<String> callback) {
        executors.networkIO().execute(() -> {
            try {
                ApiResponse response = apiClient.execute(ApiConfig.createStudentUrl(), "POST", null);
                if (response.isSuccessful()) {
                    String msg = UserJsonParser.parseMessage(response.getBody(), "Student database ready.");
                    postResult(callback, OperationResult.success(msg, msg));
                } else {
                    String err = UserJsonParser.parseMessage(response.getBody(), "Could not create student database.");
                    postResult(callback, OperationResult.failure(err));
                }
            } catch (Exception e) {
                postResult(callback, OperationResult.failure("Unable to reach the server. Check network/VPN connection."));
            }
        });
    }

    @Override
    public void authenticate(String emailOrUsername, String password, DataCallback<User> callback) {
        if (emailOrUsername == null || emailOrUsername.trim().isEmpty()
                || password == null || password.isEmpty()) {
            postResult(callback, OperationResult.failure("Please enter both staff email/username and password."));
            return;
        }

        String identifier = emailOrUsername.trim();
        executors.networkIO().execute(() -> {
            try {
                ApiResponse response = apiClient.execute(ApiConfig.readAllUsersUrl(), "GET", null);
                if (!response.isSuccessful()) {
                    String err = mapErrorMessage(response, "Authentication failed.");
                    postResult(callback, OperationResult.failure(err));
                    return;
                }

                List<User> users = UserJsonParser.parseUserList(response.getBody());
                for (User user : users) {
                    boolean idMatches = user.getEmail().equalsIgnoreCase(identifier)
                            || user.getUsername().equalsIgnoreCase(identifier);
                    if (idMatches && user.getPassword().equals(password)) {
                        postResult(callback, OperationResult.success(user, "Login successful."));
                        return;
                    }
                }
                postResult(callback, OperationResult.failure("Invalid staff email or password."));
            } catch (Exception e) {
                postResult(callback, OperationResult.failure("Unable to connect to authentication server. Ensure you are on the campus network/VPN."));
            }
        });
    }

    @Override
    public void createUser(User user, DataCallback<String> callback) {
        String validationError = validateUser(user);
        if (validationError != null) {
            postResult(callback, OperationResult.failure(validationError));
            return;
        }

        executors.networkIO().execute(() -> {
            try {
                String json = UserJsonParser.toJson(user);
                ApiResponse response = apiClient.execute(ApiConfig.createUserUrl(), "POST", json);
                if (response.isSuccessful()) {
                    String msg = UserJsonParser.parseMessage(response.getBody(), "User created successfully.");
                    postResult(callback, OperationResult.success(msg, msg));
                } else {
                    postResult(callback, OperationResult.failure(mapErrorMessage(response, "Failed to create user.")));
                }
            } catch (Exception e) {
                postResult(callback, OperationResult.failure("Network error while creating user."));
            }
        });
    }

    @Override
    public void readAllUsers(DataCallback<List<User>> callback) {
        executors.networkIO().execute(() -> {
            try {
                ApiResponse response = apiClient.execute(ApiConfig.readAllUsersUrl(), "GET", null);
                if (response.isSuccessful()) {
                    List<User> users = UserJsonParser.parseUserList(response.getBody());
                    postResult(callback, OperationResult.success(users, "Users loaded."));
                } else {
                    postResult(callback, OperationResult.failure(mapErrorMessage(response, "Failed to load users.")));
                }
            } catch (Exception e) {
                postResult(callback, OperationResult.failure("Network error while loading users."));
            }
        });
    }

    @Override
    public void readUser(String userId, DataCallback<User> callback) {
        if (userId == null || userId.trim().isEmpty()) {
            postResult(callback, OperationResult.failure("User identifier is required."));
            return;
        }

        executors.networkIO().execute(() -> {
            try {
                ApiResponse response = apiClient.execute(ApiConfig.readUserUrl(userId), "GET", null);
                if (response.isSuccessful()) {
                    User user = UserJsonParser.parseSingleUser(response.getBody());
                    postResult(callback, OperationResult.success(user, "User loaded."));
                } else {
                    postResult(callback, OperationResult.failure(mapErrorMessage(response, "User not found.")));
                }
            } catch (Exception e) {
                postResult(callback, OperationResult.failure("Network error while reading user."));
            }
        });
    }

    @Override
    public void updateUser(String userId, User updatedUser, DataCallback<String> callback) {
        if (userId == null || userId.trim().isEmpty()) {
            postResult(callback, OperationResult.failure("User identifier is required."));
            return;
        }
        String validationError = validateUser(updatedUser);
        if (validationError != null) {
            postResult(callback, OperationResult.failure(validationError));
            return;
        }

        executors.networkIO().execute(() -> {
            try {
                String json = UserJsonParser.toJson(updatedUser);
                ApiResponse response = apiClient.execute(ApiConfig.updateUserUrl(userId), "PUT", json);
                if (response.isSuccessful()) {
                    String msg = UserJsonParser.parseMessage(response.getBody(), "User updated successfully.");
                    postResult(callback, OperationResult.success(msg, msg));
                } else {
                    postResult(callback, OperationResult.failure(mapErrorMessage(response, "Failed to update user.")));
                }
            } catch (Exception e) {
                postResult(callback, OperationResult.failure("Network error while updating user."));
            }
        });
    }

    @Override
    public void deleteUser(String userId, DataCallback<String> callback) {
        if (userId == null || userId.trim().isEmpty()) {
            postResult(callback, OperationResult.failure("User identifier is required."));
            return;
        }

        executors.networkIO().execute(() -> {
            try {
                ApiResponse response = apiClient.execute(ApiConfig.deleteUserUrl(userId), "DELETE", null);
                if (response.isSuccessful()) {
                    String msg = UserJsonParser.parseMessage(response.getBody(), "User deleted successfully.");
                    postResult(callback, OperationResult.success(msg, msg));
                } else {
                    postResult(callback, OperationResult.failure(mapErrorMessage(response, "Failed to delete user.")));
                }
            } catch (Exception e) {
                postResult(callback, OperationResult.failure("Network error while deleting user."));
            }
        });
    }

    private String validateUser(User user) {
        if (user == null) {
            return "User data is missing.";
        }
        if (user.getUsername().isEmpty() || user.getPassword().isEmpty()
                || user.getFirstname().isEmpty() || user.getLastname().isEmpty()
                || user.getContact().isEmpty() || user.getUsertype().isEmpty()) {
            return "All user fields are required.";
        }
        if (!BookingValidator.isValidEmail(user.getEmail())) {
            return "Please enter a valid email address.";
        }
        return null;
    }

    private String mapErrorMessage(ApiResponse response, String fallback) {
        if (response.getStatusCode() == 404) {
            return UserJsonParser.parseMessage(response.getBody(), "Record not found (404).");
        }
        if (response.getStatusCode() == 400) {
            return UserJsonParser.parseMessage(response.getBody(), "Invalid user data (400).");
        }
        return UserJsonParser.parseMessage(response.getBody(), fallback + " (HTTP " + response.getStatusCode() + ")");
    }

    private <T> void postResult(DataCallback<T> callback, OperationResult<T> result) {
        if (callback != null) {
            executors.mainThread().execute(() -> callback.onComplete(result));
        }
    }
}