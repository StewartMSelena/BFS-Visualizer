import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JButton;
import javax.swing.JTextPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.ArrayDeque;
import java.util.Queue;
import javax.swing.Timer;


public class Visualizer {
    
    // creates the main window frame
    JFrame welcomeWindow;
    
    //creates the button panel and two buttons 
    JPanel welcomeWindowButtonPanel;
    JButton beginButton;
    JButton resetButton;
    JButton exitButton;
    
    //creates the information panel and a text field
    JPanel infoDisplay;
    JTextPane infoTextPane;

    //creates the grid panel in the center and buttons
    JPanel gridPanel;
    JButton[][] gridButtons;
    Cell[][] cells; // stores cell information
    Cell startCell;
    Cell goalCell;

    // for stepping
    private Queue<Cell> bfsQueue;
    private Timer bfsTimer;


    //for tracking button location information
    private static class Cell {
        final int row;
        final int col;
        boolean visited;

        Cell(int row, int col){
            this.row = row;
            this.col = col;
        }
    }

    //search iterations
    private void runBFS(){

        if (bfsTimer != null && bfsTimer.isRunning()) {
            return;
        }
        bfsQueue = new ArrayDeque<>();
        startCell.visited = true;
        bfsQueue.add(startCell);

        int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}}; // UDLR

        bfsTimer = new Timer(25, e -> {
            if (bfsQueue.isEmpty()) {
                bfsTimer.stop();
                return;
            }
    
            Cell currentCell = bfsQueue.remove();
            
            if (currentCell == goalCell) {
                bfsTimer.stop();
                infoTextPane.setText("Goal Found!");
                return;
            }

            if (currentCell != startCell) {
                gridButtons[currentCell.row][currentCell.col].setBackground(Color.CYAN);
            }

            for (int[] direction: directions) {
                int nextRow = currentCell.row + direction[0];
                int nextCol = currentCell.col + direction[1];

                if (nextRow >= 0 && nextRow < cells.length && nextCol >= 0 && nextCol < cells[nextRow].length) {
                    Cell nextCell = cells[nextRow][nextCol];

                    if (!nextCell.visited) {
                        nextCell.visited = true;
                        bfsQueue.add(nextCell);
                    }
                }
            }
        });
        bfsTimer.start();
    }


    public Visualizer(){
        //the main frame
        welcomeWindow = new JFrame("BFS Visualizer");
        welcomeWindow.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        welcomeWindow.setSize(600, 600);

        //the button panel on bottom
        beginButton = new JButton("Begin");
        beginButton.addActionListener(e -> {
            if (startCell == null || goalCell == null) {
                JOptionPane.showMessageDialog(welcomeWindow, 
                    "Please select a start and goal cell first.",
                    "Error",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            beginButton.setEnabled(false);
            infoTextPane.setText("Running BFS search.");
            runBFS();
        });

        resetButton = new JButton("Reset");
        resetButton. addActionListener(e -> {
            beginButton.setEnabled(true);
            infoTextPane.setText("To see how the BFS algorithm searches, click a start location.");
            startCell = null;
            goalCell = null;

            for (int row = 0; row < gridButtons.length; row ++) {
                for (int col = 0; col < gridButtons[row].length; col++){
                    cells[row][col].visited = false;
                    gridButtons[row][col].setBackground(Color.WHITE);
                    gridButtons[row][col].setEnabled(true);
                }
            }

        });

        exitButton = new JButton("Exit");
        exitButton.addActionListener(e -> System.exit(0));

        welcomeWindowButtonPanel = new JPanel();
        welcomeWindowButtonPanel.setBackground(Color.DARK_GRAY);
        welcomeWindowButtonPanel.add(beginButton);
        welcomeWindowButtonPanel.add(resetButton);
        welcomeWindowButtonPanel.add(exitButton);

        welcomeWindow.add(welcomeWindowButtonPanel, BorderLayout.SOUTH);

        //the info panel text at the top.
        infoDisplay = new JPanel();
        infoDisplay.setBackground(Color.DARK_GRAY);
        infoTextPane = new JTextPane();
        infoTextPane.setFont(infoTextPane.getFont().deriveFont(18f));
        infoTextPane.setText("To see how the BFS algorithm searches, click a start location.");
        infoTextPane.setEditable(false);
        infoTextPane.setPreferredSize(new Dimension(400, 50));

        infoDisplay.add(infoTextPane);

        welcomeWindow.add(infoDisplay, BorderLayout.NORTH);

        //create the gridpanel for the center
        int ROWS = 25;
        int COLS = 25;
        gridPanel = new JPanel(new GridLayout(ROWS, COLS));
        gridButtons = new JButton[ROWS][COLS]; // grid of buttons
        cells = new Cell[ROWS][COLS]; // grid of cells to hold info at the corresponding button location

        //create the grid of buttons for the center
        for (int row = 0; row < ROWS; row++){
            for (int col = 0; col < COLS; col++){
                JButton gridButton = new JButton();
                gridButton.setBackground(Color.WHITE);
                gridButtons[row][col] = gridButton;
                Cell cell = new Cell(row, col);
                cells[row][col] = cell;
                //add action listeners to buttons
                gridButton.addActionListener(e -> {
                    if (startCell == null) {
                        startCell = cell;
                        gridButton.setBackground(Color.GREEN);
                        infoTextPane.setText("Now select a goal.");
                    } else {
                        goalCell = cell;
                        gridButton.setBackground(Color.RED);
                        infoTextPane.setText("Now select Begin to start or Reset to start over.");

                        for(int r = 0; r < gridButtons.length; r++) {
                            for (int c = 0; c < gridButtons.length; c ++){
                                gridButtons[r][c].setEnabled(false);
                            }
                        }
                    }

                    
                });
                gridPanel.add(gridButton);      
            }
        }

        welcomeWindow.add(gridPanel, BorderLayout.CENTER);
    
        
        welcomeWindow.setVisible(true);
    }
}
