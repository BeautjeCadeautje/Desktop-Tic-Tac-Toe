package tictactoe;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.MessageFormat;

public class TicTacToe extends JFrame {

    private JLabel labelStatus;
    private JButton[] cells = new JButton[9];
    private String currentPlayer = "X";
    private boolean gameOver = false;

    private boolean player1IsComputer = false;
    private boolean player2IsComputer = false;

    private JButton buttonPlayer1;
    private JButton buttonPlayer2;
    private JButton buttonStartReset;

    public TicTacToe() {
        setTitle("Tic Tac Toe");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(450, 500);
        setResizable(false);
        setLayout(new BorderLayout());

        // Menu
        JMenuBar menuBar = new JMenuBar();
        JMenu menuGame = new JMenu("Game");
        menuGame.setName("MenuGame");

        JMenuItem menuHumanHuman = new JMenuItem("Human vs Human");
        menuHumanHuman.setName("MenuHumanHuman");
        menuHumanHuman.addActionListener(e -> startMenuGame(false, false));

        JMenuItem menuHumanRobot = new JMenuItem("Human vs Robot");
        menuHumanRobot.setName("MenuHumanRobot");
        menuHumanRobot.addActionListener(e -> startMenuGame(false, true));

        JMenuItem menuRobotHuman = new JMenuItem("Robot vs Human");
        menuRobotHuman.setName("MenuRobotHuman");
        menuRobotHuman.addActionListener(e -> startMenuGame(true, false));

        JMenuItem menuRobotRobot = new JMenuItem("Robot vs Robot");
        menuRobotRobot.setName("MenuRobotRobot");
        menuRobotRobot.addActionListener(e -> startMenuGame(true, true));

        JMenuItem menuExit = new JMenuItem("Exit");
        menuExit.setName("MenuExit");
        menuExit.addActionListener(e -> System.exit(0));

        menuGame.add(menuHumanHuman);
        menuGame.add(menuHumanRobot);
        menuGame.add(menuRobotHuman);
        menuGame.add(menuRobotRobot);
        menuGame.addSeparator();
        menuGame.add(menuExit);

        menuBar.add(menuGame);
        setJMenuBar(menuBar);

        // Control panel
        JPanel controlPanel = new JPanel();
        controlPanel.setLayout(new FlowLayout());

        buttonPlayer1 = new JButton("Human");
        buttonPlayer1.setName("ButtonPlayer1");
        buttonPlayer1.addActionListener(e ->
                buttonPlayer1.setText(buttonPlayer1.getText().equals("Human") ? "Robot" : "Human")
        );

        buttonPlayer2 = new JButton("Human");
        buttonPlayer2.setName("ButtonPlayer2");
        buttonPlayer2.addActionListener(e ->
                buttonPlayer2.setText(buttonPlayer2.getText().equals("Human") ? "Robot" : "Human")
        );

        buttonStartReset = new JButton("Start");
        buttonStartReset.setName("ButtonStartReset");
        buttonStartReset.addActionListener(e -> {
            if (buttonStartReset.getText().equals("Start")) {
                startGame();
                buttonStartReset.setText("Reset");
            } else {
                resetGame();
                buttonStartReset.setText("Start");
            }
        });

        controlPanel.add(buttonPlayer1);
        controlPanel.add(buttonPlayer2);
        controlPanel.add(buttonStartReset);

        add(controlPanel, BorderLayout.NORTH);

        // Status label
        labelStatus = new JLabel("Game is not started", JLabel.CENTER);
        labelStatus.setName("LabelStatus");
        add(labelStatus, BorderLayout.CENTER);

        // Game board
        Board board = new Board();
        add(board, BorderLayout.SOUTH);

        setVisible(true);
    }

    // Menu game starter
    private void startMenuGame(boolean player1Robot, boolean player2Robot) {
        buttonPlayer1.setText(player1Robot ? "Robot" : "Human");
        buttonPlayer2.setText(player2Robot ? "Robot" : "Human");
        startGame();
        buttonStartReset.setText("Reset");
    }

    private void startGame() {
        resetGame();
        player1IsComputer = buttonPlayer1.getText().equals("Robot");
        player2IsComputer = buttonPlayer2.getText().equals("Robot");
        currentPlayer = "X";
        updateStatusTurn();

        // Disable player buttons after start
        buttonPlayer1.setEnabled(false);
        buttonPlayer2.setEnabled(false);

        for (JButton cell : cells) {
            cell.setEnabled(true);
        }

        if (currentPlayerIsComputer()) {
            makeComputerMove();
        }
    }

    private void updateStatusTurn() {
        String playerType = currentPlayer.equals("X") ?
                buttonPlayer1.getText() : buttonPlayer2.getText();
        labelStatus.setText(MessageFormat.format(
                "The turn of {0} Player ({1})", playerType, currentPlayer
        ));
    }

    private boolean currentPlayerIsComputer() {
        return (currentPlayer.equals("X") && player1IsComputer) ||
                (currentPlayer.equals("O") && player2IsComputer);
    }

    class Board extends JPanel {
        public Board() {
            setLayout(new GridLayout(3, 3));
            String[] labels = {"A3", "B3", "C3", "A2", "B2", "C2", "A1", "B1", "C1"};
            for (int i = 0; i < labels.length; i++) {
                JButton cell = new JButton(" ");
                cell.setName("Button" + labels[i]);
                cell.setFocusPainted(false);
                cell.setEnabled(false);
                cell.addActionListener(e -> handleCellClick((JButton) e.getSource()));
                cells[i] = cell;
                add(cell);
            }
        }
    }

    private void handleCellClick(JButton cell) {
        if (gameOver || !cell.getText().equals(" ") || currentPlayerIsComputer()) return;
        cell.setText(currentPlayer);
        handlePostMove();
    }

    private void handlePostMove() {
        if (checkWin()) {
            String playerType = currentPlayer.equals("X") ? buttonPlayer1.getText() : buttonPlayer2.getText();
            labelStatus.setText(MessageFormat.format("The {0} Player ({1}) wins", playerType, currentPlayer));
            gameOver = true;
            disableAllCells();
        } else if (checkDraw()) {
            labelStatus.setText("Draw");
            gameOver = true;
            disableAllCells();
        } else {
            currentPlayer = currentPlayer.equals("X") ? "O" : "X";
            updateStatusTurn();

            if (currentPlayerIsComputer()) {
                new Timer(500, new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        ((Timer) e.getSource()).stop();
                        makeComputerMove();
                    }
                }).start();
            }
        }
    }

    private void makeComputerMove() {
        for (JButton cell : cells) {
            if (cell.getText().equals(" ")) {
                cell.setText(currentPlayer);
                handlePostMove();
                break;
            }
        }
    }

    private boolean checkWin() {
        String[][] winPatterns = {
                {"A3", "B3", "C3"}, {"A2", "B2", "C2"}, {"A1", "B1", "C1"},
                {"A3", "A2", "A1"}, {"B3", "B2", "B1"}, {"C3", "C2", "C1"},
                {"A3", "B2", "C1"}, {"C3", "B2", "A1"}
        };
        for (String[] pattern : winPatterns) {
            String first = cells[getCellIndex(pattern[0])].getText();
            String second = cells[getCellIndex(pattern[1])].getText();
            String third = cells[getCellIndex(pattern[2])].getText();
            if (!first.equals(" ") && first.equals(second) && second.equals(third)) return true;
        }
        return false;
    }

    private boolean checkDraw() {
        for (JButton cell : cells) if (cell.getText().equals(" ")) return false;
        return true;
    }

    private void resetGame() {
        for (JButton cell : cells) {
            cell.setText(" ");
            cell.setEnabled(false);
        }
        gameOver = false;
        currentPlayer = "X";
        labelStatus.setText("Game is not started");
        buttonPlayer1.setEnabled(true);
        buttonPlayer2.setEnabled(true);
    }

    private void disableAllCells() {
        for (JButton cell : cells) cell.setEnabled(false);
    }

    private int getCellIndex(String label) {
        switch (label) {
            case "A3": return 0; case "B3": return 1; case "C3": return 2;
            case "A2": return 3; case "B2": return 4; case "C2": return 5;
            case "A1": return 6; case "B1": return 7; case "C1": return 8;
            default: return -1;
        }
    }

    public static void main(String[] args) {
        new TicTacToe();
    }
}
