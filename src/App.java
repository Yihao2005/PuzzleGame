import domain.User;
import ui.GameJFrame;
import ui.LoginJFrame;
import ui.RegisterJFrame;

import java.util.ArrayList;

public class App {
    public static void main(String[] args) {
        ArrayList<User> users = new ArrayList<User>();
        users.add(new User("Yihao","123456")); //Test User
        new LoginJFrame(users);

    }
}
