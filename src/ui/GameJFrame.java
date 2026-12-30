package ui;

import domain.User;
import service.UserService;

import javax.swing.*;
import javax.swing.border.BevelBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;

public class GameJFrame extends JFrame implements KeyListener, ActionListener {
    int[] data = new int[16];
    int[] win = new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15};
    int x = 0;
    int y = 0;
    String path = "image/puzzle1/";
    int step = 0;

    private final UserService userService;

    JMenuItem[] changeTo = new JMenuItem[2];

    JMenuItem replayItem = new JMenuItem("Replay");
    JMenuItem logOutItem = new JMenuItem("Log Out");
    JMenuItem exitItem = new JMenuItem("Exit");

    JMenuItem accountItem = new JMenuItem("account");

    public GameJFrame(UserService userService) {
        this.userService = userService;

        initJFrame();

        initJMenuBar();

        initData();

        initImage();

        this.setVisible(true);
    }

    private void initJMenuBar() {
        JMenuBar jMenuBar = new JMenuBar();

        JMenu gameJMenu = new JMenu("Game");
        JMenu aboutJMenu = new JMenu("About us");

        JMenu changePuzzle = new JMenu("Change Puzzle");

        for (int i = 0; i < changeTo.length; i++) {
            changeTo[i] = new JMenuItem(Integer.toString(i + 1));
            changeTo[i].addActionListener(this);
            changePuzzle.add(changeTo[i]);
        }

        replayItem.addActionListener(this);
        logOutItem.addActionListener(this);
        exitItem.addActionListener(this);
        accountItem.addActionListener(this);

        gameJMenu.add(changePuzzle);
        gameJMenu.add(replayItem);
        gameJMenu.add(logOutItem);
        gameJMenu.add(exitItem);

        aboutJMenu.add(accountItem);

        jMenuBar.add(gameJMenu);
        jMenuBar.add(aboutJMenu);

        this.setJMenuBar(jMenuBar);
    }

    private void initJFrame() {
        this.setSize(603,680);
        this.setTitle("PuzzleGame v1.0");
        this.setAlwaysOnTop(true);
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(EXIT_ON_CLOSE);
        this.setLayout(null);

        this.addKeyListener(this);
    }

    private void initImage() {
        this.getContentPane().removeAll();
        if (victory()){
            JLabel winJLabel = new JLabel(new ImageIcon("image/win.png"));
            winJLabel.setBounds(203,283,197,73);
            this.getContentPane().add(winJLabel);
        }

        JLabel stepCount = new JLabel("Steps: " + step);
        stepCount.setBounds(50,15,100,20);
        this.getContentPane().add(stepCount);

        for (int i = 0; i < 4; i++){
            for (int j = 0; j < 4; j++){
                int num = data[j + 4 * i];
                if (num == 0){
                    x = i;
                    y = j;
                    continue;
                }
                ImageIcon icon = new ImageIcon(path + (num + 1) + ".jpg");
                JLabel jLabel = new JLabel(icon);
                jLabel.setBounds(105 * j + 83, 105 * i + 134, 105, 105);
                jLabel.setBorder(new BevelBorder(BevelBorder.LOWERED));
                this.getContentPane().add(jLabel);
            }
        }

        ImageIcon bg = new ImageIcon("image/background.png");
        JLabel bgLabel = new JLabel(bg);
        bgLabel.setBounds(39, 38, 508, 560);
        this.getContentPane().add(bgLabel);

        this.repaint();
    }

    private void initData() {
        Random r = new Random();
        int[] tempArr = new int[16];
        for (int i = 0; i < tempArr.length; i++){
            tempArr[i] = i;
        }

        for (int i = 0; i < tempArr.length; i++){
            int index = r.nextInt(tempArr.length);
            int temp = tempArr[i];
            tempArr[i] = tempArr[index];
            tempArr[index] = temp;
        }

        data = tempArr;
    }


    @Override
    public void keyTyped(KeyEvent e) {

    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (victory()) {
            return;
        }
        int code = e.getKeyCode();
        if (code == KeyEvent.VK_A){
            this.getContentPane().removeAll();
            JLabel all = new JLabel(new ImageIcon(path + "all.png"));
            all.setBounds(83, 134, 420, 420);
            this.getContentPane().add(all);
            ImageIcon bg = new ImageIcon("image/background.png");
            JLabel bgLabel = new JLabel(bg);
            bgLabel.setBounds(39, 38, 508, 560);
            this.getContentPane().add(bgLabel);
            this.repaint();

        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int code = e.getKeyCode();
        if (code == KeyEvent.VK_R){
            step = 0;
            initData();
            initImage();
            return;
        }

        if (victory()){
            return;
        }

        if (code == KeyEvent.VK_LEFT){
            if (y == 0){
                return;
            }
            data[index(x, y)] = data[index(x, y - 1)];
            data[index(x, y - 1)] = 0;
            y--;
            step++;

        }
        else if (code == KeyEvent.VK_RIGHT){
            if (y == 3){
                return;
            }
            data[index(x, y)] = data[index(x, y + 1)];
            data[index(x, y + 1)] = 0;
            y++;
            step++;
        }
        else if (code == KeyEvent.VK_DOWN){
            if (x == 3){
                return;
            }
            data[index(x, y)] = data[index(x + 1, y)];
            data[index(x + 1, y)] = 0;
            x++;
            step++;
        }
        else if (code == KeyEvent.VK_UP){
            if (x == 0){
                return;
            }
            data[index(x, y)] = data[index(x - 1, y)];
            data[index(x - 1, y)] = 0;
            x--;
            step++;
        }
        else if (code == KeyEvent.VK_W){
            data = new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15};
        }

        initImage();
    }

    private int index(int x, int y){
        return y + 4 * x;
    }

    public boolean victory(){
        return Arrays.equals(data, win);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        if (source == replayItem) {
            step = 0;
            initData();
            initImage();
        }
        else if (source == logOutItem) {
            handleLogOut();
        }
        else if (source == exitItem) {
            System.exit(0);
        }
        else if (source == accountItem) {
            JDialog accountDialog = new JDialog();

            accountDialog.setTitle("About us");
            accountDialog.setSize(344,258);
            accountDialog.setLayout(null);
            accountDialog.setAlwaysOnTop(true);
            accountDialog.setLocationRelativeTo(null);
            accountDialog.setModal(true);

            JLabel titleLabel = new JLabel("Puzzle Game", JLabel.CENTER);
            titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
            titleLabel.setBounds(0, 25, 344, 35);

            // Version
            JLabel versionLabel = new JLabel("Version 1.0", JLabel.CENTER);
            versionLabel.setBounds(0, 60, 344, 25);

            // Email
            JLabel emailLabel = new JLabel("Email:    yuyihao1645@gmail.com");
            emailLabel.setBounds(45, 110, 280, 30);

            // GitHub
            JLabel githubLabel = new JLabel("GitHub:  Yihao2005");
            githubLabel.setBounds(45, 145, 280, 30);

            accountDialog.add(titleLabel);
            accountDialog.add(versionLabel);
            accountDialog.add(emailLabel);
            accountDialog.add(githubLabel);


            accountDialog.setVisible(true);
        }
        else if (source == changeTo[0]){
            path = "image/puzzle1/";
            step = 0;
            initData();
            initImage();
        }
        else if (source == changeTo[1]){
            path =  "image/puzzle2/";
            step = 0;
            initData();
            initImage();
        }
    }

    private void handleLogOut(){
        new LoginJFrame(userService);
        this.dispose();
    }
}
