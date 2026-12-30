package service;

import dao.UserDao;
import domain.User;
import util.PasswordUtil;

import java.io.IOException;
import java.security.GeneralSecurityException;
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

    public RegistrationResult registerUser(String username, char[] password) throws GeneralSecurityException, IOException{
        if (!isValidUsername(username)){
            return RegistrationResult.INVALID_USERNAME;
        }

        if (password == null || password.length == 0){
            return RegistrationResult.INVALID_PASSWORD;
        }

        if (usernameExists(username)){
            return RegistrationResult.USERNAME_ALREADY_EXISTS;
        }

        String passwordHash = PasswordUtil.hashPassword(password);
        User user = new User(username, passwordHash);
        userDao.saveUser(user);
        users.add(user);
        return RegistrationResult.SUCCESS;
    }

    public boolean loginUser(String username, char[] password) throws GeneralSecurityException{
        if (!isValidUsername(username)){
            return false;
        }

        if (password == null || password.length == 0){
            return false;
        }

        User user = findUserByUsername(username);

        if (user == null){
            return false;
        }

        return PasswordUtil.verifyPassword(password, user.getPasswordHash());

    }
}
