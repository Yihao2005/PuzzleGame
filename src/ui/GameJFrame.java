package ui;

import javax.swing.*;
import javax.swing.border.BevelBorder;
import java.util.Random;

public class GameJFrame extends JFrame {
    int[] data = new int[16];

    public GameJFrame() {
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

        JMenuItem replayItem = new JMenuItem("Replay");
        JMenuItem logOutItem = new JMenuItem("Log Out");
        JMenuItem exitItem = new JMenuItem("Exit");

        JMenuItem accountItem = new JMenuItem("account");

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
    }

    private void initImage() {
        for (int i = 0; i < 4; i++){
            for (int j = 0; j < 4; j++){
                int num = data[j + 4 * i];
                ImageIcon icon = new ImageIcon("image/puzzle1/"+ num + ".jpg");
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
    }

    private void initData() {
        Random r = new Random();
        int[] tempArr = new int[16];
        for (int i = 0; i < tempArr.length; i++){
            tempArr[i] = i + 1;
        }

        for (int i = 0; i < tempArr.length; i++){
            int index = r.nextInt(tempArr.length);
            int temp = tempArr[i];
            tempArr[i] = tempArr[index];
            tempArr[index] = temp;
        }

        data = tempArr;
    }



}
