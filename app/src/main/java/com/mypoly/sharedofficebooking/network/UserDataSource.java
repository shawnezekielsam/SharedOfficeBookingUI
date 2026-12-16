package com.mypoly.sharedofficebooking.network;

import com.mypoly.sharedofficebooking.model.User;

import java.util.List;

public interface UserDataSource {
    void createStudentDatabase(DataCallback<String> callback);

    void authenticate(String emailOrUsername, String password, DataCallback<User> callback);

    void createUser(User user, DataCallback<String> callback);

    void readAllUsers(DataCallback<List<User>> callback);

    void readUser(String userId, DataCallback<User> callback);

    void updateUser(String userId, User updatedUser, DataCallback<String> callback);

    void deleteUser(String userId, DataCallback<String> callback);
}