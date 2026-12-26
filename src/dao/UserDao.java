package dao;

import domain.User;

import java.io.*;
import java.util.ArrayList;

public class UserDao {
    private final File file;

    public UserDao() throws IOException {
        file = new File("data/users.txt");
        initFile();
    }

    private void initFile() throws IOException {

        File parent = file.getParentFile();

        if (!parent.exists()){
            if (!parent.mkdir()){
                throw new IOException("Failed to create directory");
            }
        }

        if (!file.exists()){
            if (!file.createNewFile()){
                throw new IOException("Failed to create file");
            }
        }
    }

    public void saveUser(User user) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file, true))) {
            bw.write(user.toString());
            bw.newLine();
        }
    }

    public ArrayList<User> loadUsers() throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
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
        int index = line.indexOf('|');

        return index > 0
                && index < line.length() - 1
                && !line.substring(0, index).isBlank();
    }
}
