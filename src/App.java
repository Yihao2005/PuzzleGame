import dao.UserDao;
import domain.User;
import service.UserService;
import ui.GameJFrame;
import ui.LoginJFrame;
import ui.RegisterJFrame;

import javax.swing.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class App {
    public static void main(String[] args) throws IOException {
        UserDao userDao = new UserDao();
        UserService userService = new UserService(userDao);
        SwingUtilities.invokeLater(() -> new LoginJFrame(userService));
    }
}
