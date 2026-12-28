package service;

import dao.UserDao;
import domain.User;

import java.io.IOException;
import java.util.List;

public class UserService {
    private final UserDao userDao;
    private final List<User> users;

    public UserService(UserDao userDao) throws IOException {
        this.userDao = userDao;
        users = userDao.loadUsers();
    }

    private User findUserByUsername(String username){
        for (User user : users){
            if (user.getUsername().equals(username)){
                return user;
            }
        }
        return null;
    }

    public boolean usernameExists(String username){
        return findUserByUsername(username) != null;
    }

    public boolean isValidUsername(String username){
        if (username == null || username.isBlank()){
            return false;
        }

        if (username.contains("|") || username.contains("\n") || username.contains("\r")){
            return false;
        }

        return true;

    }
}
