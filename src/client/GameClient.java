package client;

import protocol.Message;
import protocol.MessageConnect;
import protocol.MessageConnectResult;
import protocol.MessageDisconnect;
import protocol.MessageGameStart;
import protocol.MessageGameOver;
import protocol.MessageMoveIncoming;
import protocol.MessageMoveResult;
import protocol.MessageOpponentLeft;

import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ConnectException;
import java.net.Socket;
import java.util.Arrays;
import java.util.Scanner;

public class GameClient {

    public static final int DEFAULT_PORT = 8080;

    private static final String PROMPT = "> ";
    private static final String BAR = "════════════════════════════════════";
    private static final int[][] LINES = {
            {0, 1, 2}, {3, 4, 5}, {6, 7, 8},
            {0, 3, 6}, {1, 4, 7}, {2, 5, 8},
            {0, 4, 8}, {2, 4, 6}
    };

    private final String host;
    private final int port;

    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;

    private volatile String name;
    private volatile boolean closing = false;
    private volatile boolean lost = false;
    private boolean promptShown = false;          // защищено монитором this

    private final char[][] board = new char[3][3];
    private char myMark = 0;
    private volatile boolean myTurn = false;
    private volatile boolean inGame = false;
    private volatile String opponentName = null;
    private volatile String incomingInviteFrom = null;

    public GameClient(String host, int port) {
        this.host = host;
        this.port = port;
        resetBoard();
    }

    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : "localhost";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : DEFAULT_PORT;
        try {
            new GameClient(host, port).work();
        } catch (ConnectException e) {
            System.out.println("Не удалось подключиться к " + host + ":" + port + ". Сервер запущен?");
        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void work() throws IOException, ClassNotFoundException {
        Scanner console = new Scanner(System.in);

        socket = new Socket(host, port);
        socket.setTcpNoDelay(true);
        out = new ObjectOutputStream(new BufferedOutputStream(socket.getOutputStream()));
        out.flush();
        in = new ObjectInputStream(socket.getInputStream());

        String playerName = register(console);
        if (playerName == null) {
            close();
            return;
        }
        name = playerName;

        new ServerReaderThread(this).start();
        CmdHandler handler = new CmdHandler(this);

        say(banner("КРЕСТИКИ-НОЛИКИ  |  " + name + " @ " + host + ":" + port));
        handler.printHelp();

        promptIfNeeded();
        while (console.hasNextLine()) {
            String line = console.nextLine().trim();
            lineEntered();
            if (lost) break;
            if (!line.isEmpty()) {
                try {
                    if (!handler.handle(line)) break;
                } catch (IOException e) {
                    say("[!] Связь с сервером потеряна.");
                    break;
                }
                pause(100);   // даём ответу сервера прийти раньше приглашения ввода
            }
            promptIfNeeded();
        }

        try { send(new MessageDisconnect()); } catch (IOException ignored) {}
        close();
        System.out.println("Соединение закрыто.");
    }

    private String register(Scanner console) throws IOException, ClassNotFoundException {
        while (true) {
            System.out.print("Ваше имя: ");
            if (!console.hasNextLine()) return null;
            String candidate = console.nextLine().trim();
            if (candidate.isEmpty() || candidate.matches(".*\\s.*")) {
                System.out.println("Имя не должно быть пустым или содержать пробелы.");
                continue;
            }
            send(new MessageConnect(candidate));
            Object first = in.readObject();
            if (!(first instanceof MessageConnectResult)) {
                System.out.println("Нарушение протокола сервера.");
                return null;
            }
            MessageConnectResult res = (MessageConnectResult) first;
            if (res.isOk()) return candidate;
            System.out.println("Отказ регистрации: " + res.getInfo());
        }
    }

    private void close() {
        closing = true;
        try { if (socket != null) socket.close(); } catch (IOException ignored) {}
    }

    private static void pause(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public synchronized void send(Message msg) throws IOException {
        out.writeObject(msg);
        out.flush();
    }

    public Object readFromServer() throws IOException, ClassNotFoundException {
        return in.readObject();
    }

    // ---------- вывод в консоль ----------

    /** Печатает текст, не трогая приглашение ввода (его выведет главный цикл). */
    public synchronized void say(String text) {
        if (promptShown) {          // пользователь мог начать печатать: закрываем его строку
            System.out.println();
            promptShown = false;
        }
        System.out.println(text);
    }

    /** Печатает текст и возвращает приглашение ввода. Для сообщений из потока чтения. */
    public synchronized void uiPrint(String text) {
        say(text);
        showPrompt();
    }

    private void showPrompt() {
        System.out.print(PROMPT);
        System.out.flush();
        promptShown = true;
    }

    private synchronized void promptIfNeeded() {
        if (!promptShown) showPrompt();
    }

    private synchronized void lineEntered() {
        promptShown = false;
    }

    private static String banner(String text) {
        return BAR + "\n  " + text + "\n" + BAR;
    }

    // ---------- события игры ----------

    public synchronized void startGame(MessageGameStart m) {
        resetBoard();
        opponentName = m.getOpponentName();
        myMark = m.getMyMark();
        myTurn = m.isMyTurn();
        inGame = true;
        incomingInviteFrom = null;
        char other = (myMark == 'X') ? 'O' : 'X';
        uiPrint(banner(name + " (" + myMark + ")  против  " + opponentName + " (" + other + ")")
                + "\n\n" + boardToString() + statusLine());
    }

    public synchronized void applyMyMove(MessageMoveResult m) {
        if (!m.isOk()) {
            uiPrint("[!] " + m.getInfo());
            return;
        }
        board[m.getRow()][m.getCol()] = m.getMyMark();
        myTurn = m.isMyTurnNext();
        uiPrint(" Вы поставили " + m.getMyMark() + " в клетку " + (m.getRow() * 3 + m.getCol() + 1) + ".\n\n"
                + boardToString() + statusLine());
    }

    public synchronized void applyOpponentMove(MessageMoveIncoming m) {
        board[m.getRow()][m.getCol()] = m.getMark();
        myTurn = m.isMyTurnNext();
        uiPrint(" Соперник поставил " + m.getMark() + " в клетку " + (m.getRow() * 3 + m.getCol() + 1) + ".\n\n"
                + boardToString() + statusLine());
    }

    public synchronized void gameOver(MessageGameOver m) {
        inGame = false;
        myTurn = false;
        char w = m.getWinnerMark();
        String result = (w == ' ') ? "НИЧЬЯ" : (w == myMark) ? "ПОБЕДА!" : "ПОРАЖЕНИЕ";
        uiPrint(banner(result) + "\n Новая игра: invite <имя>");
        resetGame();
    }

    public synchronized void opponentLeft(MessageOpponentLeft m) {
        inGame = false;
        myTurn = false;
        uiPrint(banner("ПАРТИЯ ПРЕРВАНА") + "\n " + m.getText());
        resetGame();
    }

    public void connectionLost(String why) {
        lost = true;
        uiPrint("[!] " + why + " Нажмите Enter для выхода.");
    }

    private String statusLine() {
        if (finished()) return "";      // дальше придёт GAME_OVER
        return "\n\n " + (myTurn ? "Ваш ход. Введите номер клетки (1-9)." : "Ход соперника, ожидайте...");
    }

    /** Только для оформления: чтобы не писать «ожидайте» после последнего хода. */
    private boolean finished() {
        for (int[] l : LINES) {
            char a = board[l[0] / 3][l[0] % 3];
            if (a != 0 && a == board[l[1] / 3][l[1] % 3] && a == board[l[2] / 3][l[2] % 3]) return true;
        }
        for (char[] row : board) {
            for (char c : row) {
                if (c == 0) return false;
            }
        }
        return true;
    }

    private void resetBoard() {
        for (char[] row : board) {
            Arrays.fill(row, '\0');
        }
    }

    private void resetGame() {
        resetBoard();
        myMark = 0;
        opponentName = null;
    }

    public synchronized String boardToString() {
        StringBuilder sb = new StringBuilder();
        sb.append("      ┌───┬───┬───┐\n");
        for (int r = 0; r < 3; r++) {
            sb.append("      │");
            for (int c = 0; c < 3; c++) {
                char v = board[r][c];
                sb.append(' ').append(v == 0 ? (char) ('1' + r * 3 + c) : v).append(" │");
            }
            sb.append('\n');
            if (r < 2) sb.append("      ├───┼───┼───┤\n");
        }
        sb.append("      └───┴───┴───┘");
        return sb.toString();
    }

    public String getName()                     { return name; }
    public boolean isInGame()                   { return inGame; }
    public boolean isMyTurn()                   { return myTurn; }
    public boolean isClosing()                  { return closing; }
    public String getOpponentName()             { return opponentName; }
    public String getIncomingInviteFrom()       { return incomingInviteFrom; }
    public void setIncomingInviteFrom(String s) { this.incomingInviteFrom = s; }
}
