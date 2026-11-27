package server;

import java.util.Arrays;

public class GameSession {

    private final char[][] board = new char[3][3];
    private final CommandThread playerX;
    private final CommandThread playerO;
    private char turn = 'X';
    private boolean finished = false;

    public GameSession(CommandThread playerX, CommandThread playerO) {
        this.playerX = playerX;
        this.playerO = playerO;
        for (char[] row : board) {
            Arrays.fill(row, ' ');
        }
    }

    public char markOf(CommandThread t)              { return t == playerX ? 'X' : 'O'; }
    public CommandThread opponentOf(CommandThread t) { return t == playerX ? playerO : playerX; }
    public String nameOf(char mark)                  { return mark == 'X' ? playerX.getPlayerName() : playerO.getPlayerName(); }

    public boolean isTurnOf(CommandThread t) { return !finished && markOf(t) == turn; }
    public boolean isFinished()              { return finished; }
    public void finish()                     { finished = true; }

    public boolean canPut(int r, int c) {
        return r >= 0 && r < 3 && c >= 0 && c < 3 && board[r][c] == ' ';
    }

    public void put(int r, int c, char mark) {
        board[r][c] = mark;
        turn = (mark == 'X') ? 'O' : 'X';
    }

    public char winner() {
        for (int i = 0; i < 3; i++) {
            if (board[i][0] != ' ' && board[i][0] == board[i][1] && board[i][1] == board[i][2]) return board[i][0];
            if (board[0][i] != ' ' && board[0][i] == board[1][i] && board[1][i] == board[2][i]) return board[0][i];
        }
        if (board[1][1] != ' ') {
            if (board[0][0] == board[1][1] && board[1][1] == board[2][2]) return board[1][1];
            if (board[0][2] == board[1][1] && board[1][1] == board[2][0]) return board[1][1];
        }
        return 0;
    }

    public boolean isFull() {
        for (char[] row : board) {
            for (char c : row) {
                if (c == ' ') return false;
            }
        }
        return true;
    }
}