package dao;

import domain.User;
import util.PasswordUtil;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.ArrayList;

public class UserDao {
    private final File file;
    private static final String DEFAULT_FILE_PATH = "data/users.txt";

    public UserDao() throws IOException {
        this(new File(DEFAULT_FILE_PATH));
    }

    public UserDao(File file) throws IOException {
        this.file = file;
        initFile();
    }

    private void initFile() throws IOException {

        File parent = file.getParentFile();

        if (parent != null) {
            if (!parent.exists()) {
                if (!parent.mkdirs()) throw new IOException("Failed to create directories: " + parent.getAbsolutePath());
            }
           if (!parent.isDirectory()) throw new IOException("Path is not a directory");
        }

        if (!file.exists()){
            if (!file.createNewFile()) throw new IOException("Failed to create file");
        }

        if (!file.isFile()){
            throw new IOException("File is not a regular file: " + file.getAbsolutePath());
        }
    }

    public void saveUser(User user) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file, StandardCharsets.UTF_8, true))) {
            bw.write(user.toFileString());
            bw.newLine();
        }
    }

    public ArrayList<User> loadUsers() throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(file, StandardCharsets.UTF_8))) {
            ArrayList<User> users = new ArrayList<>();
            String line;
            while((line = br.readLine()) != null){

                if (!isValidLine(line)){
                    continue;
                }

                User u = new User(line);
                users.add(u);
            }
            return users;
        }
    }

    private boolean isValidLine(String line) {
        if (line == null || line.isBlank()) {
            return false;
        }

        int separatorIndex = line.indexOf('|');

        if (separatorIndex <= 0 ||
                separatorIndex != line.lastIndexOf('|')) {
            return false;
        }

        String username = line.substring(0, separatorIndex);
        String passwordHash = line.substring(separatorIndex + 1);

        return !username.isBlank() && PasswordUtil.isValidHashFormat(passwordHash);
    }
}
