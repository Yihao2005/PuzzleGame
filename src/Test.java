import dao.UserDao;
import domain.User;

import java.io.IOException;

public class Test {
    public static void main(String[] args) throws IOException {
        UserDao userDao = new UserDao();
        userDao.saveUser(new User("A", "1"));
        userDao.saveUser(new User("B", "2"));
        userDao.saveUser(new User("C", "3"));
    }
}
