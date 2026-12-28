package domain;

public final class User {
    private final String username;
    private final String passwordHash;

    public User(String username, String password) {
        this.username = username;
        this.passwordHash = password;
    }

    public User(String line){
        int breakLineIndex = line.indexOf('|');
        this.username = line.substring(0, breakLineIndex);
        this.passwordHash = line.substring(breakLineIndex + 1);
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String toFileString() {
        return username + "|"  + passwordHash;
    }

    @Override
    public String toString() {
        return "User{username='"  + username + "'}";
    }
}
