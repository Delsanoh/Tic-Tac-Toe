package server;

import protocol.MessageError;
import protocol.MessageGameStart;
import protocol.MessageGameOver;
import protocol.MessageInviteIncoming;
import protocol.MessageInviteResult;
import protocol.MessageMoveIncoming;
import protocol.MessageMoveResult;
import protocol.MessageOpponentLeft;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class GameServer {

    public static final int DEFAULT_PORT = 8080;

    private final Map<String, CommandThread> clients = new ConcurrentHashMap<>();
    private final int port;

    public GameServer(int port) {
        this.port = port;
    }

    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : DEFAULT_PORT;
        new GameServer(port).start();
    }

    public void start() throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Сервер 'Крестики-нолики' запущен на порту " + port + ". Ожидание клиентов...");
            while (true) {
                Socket socket = serverSocket.accept();
                new CommandThread(this, socket).start();
            }
        }
    }

    public synchronized String register(String name, CommandThread thread) {
        if (thread.getPlayerName() != null) {
            return "Вы уже зарегистрированы на сервере";
        }
        if (name == null || name.trim().isEmpty()) {
            return "Пустое имя";
        }
        name = name.trim();
        if (clients.containsKey(name)) {
            return "Имя '" + name + "' уже занято";
        }
        clients.put(name, thread);
        thread.setPlayerName(name);
        System.out.println("Подключился клиент: " + name);
        return null;
    }

    public synchronized void unregister(CommandThread thread) {
        String name = thread.getPlayerName();
        if (name == null) {
            return;
        }
        clients.remove(name, thread);
        thread.setPlayerName(null);
        System.out.println("Отключился клиент: " + name);

        GameSession game = thread.getGame();
        thread.setGame(null);
        if (game != null && !game.isFinished()) {
            game.finish();
            CommandThread opponent = game.opponentOf(thread);
            if (opponent != null) {
                opponent.setGame(null);
                opponent.send(new MessageOpponentLeft("Соперник '" + name + "' покинул игру."));
            }
        }

        for (CommandThread other : clients.values()) {
            if (name.equals(other.getInvitedBy())) {
                other.setInvitedBy(null);
                other.send(new MessageError("Игрок '" + name + "' отключился: входящее приглашение отменено."));
            }
            if (name.equals(other.getInvitedTo())) {
                other.setInvitedTo(null);
                other.send(new MessageInviteResult(false, name,
                        "Игрок '" + name + "' отключился: приглашение отменено."));
            }
        }
    }

    public synchronized List<String> players() {
        List<String> list = new ArrayList<>(clients.keySet());
        Collections.sort(list);
        return list;
    }

    public synchronized void invite(CommandThread from, String toName) {
        String fromName = from.getPlayerName();
        if (fromName == null) { from.send(new MessageError("Вы не зарегистрированы на сервере")); return; }
        if (from.getGame() != null) { from.send(new MessageError("Вы уже играете")); return; }
        if (from.getInvitedTo() != null) {
            from.send(new MessageError("У вас уже есть приглашение игроку "
                    + from.getInvitedTo() + ", дождитесь ответа."));
            return;
        }
        CommandThread target = clients.get(toName);
        if (target == null || target == from) {
            from.send(new MessageError("Игрок '" + toName + "' не найден среди подключённых"));
            return;
        }
        if (target.getGame() != null) {
            from.send(new MessageError("Игрок '" + toName + "' уже играет"));
            return;
        }
        if (target.getInvitedBy() != null) {
            from.send(new MessageError("У игрока '" + toName + "' уже есть входящее приглашение"));
            return;
        }
        from.setInvitedTo(toName);
        target.setInvitedBy(fromName);
        target.send(new MessageInviteIncoming(fromName));
        System.out.println(fromName + " пригласил " + toName + " на игру");
    }

    public synchronized void inviteAnswer(CommandThread from, String toName, boolean accept) {
        String fromName = from.getPlayerName();
        if (fromName == null) { from.send(new MessageError("Вы не зарегистрированы на сервере")); return; }
        if (!toName.equals(from.getInvitedBy())) {
            from.send(new MessageError("У вас нет входящего приглашения от '" + toName + "'"));
            return;
        }
        from.setInvitedBy(null);
        CommandThread author = clients.get(toName);
        if (author == null) {
            from.send(new MessageError("Автор приглашения уже отключился"));
            return;
        }
        author.setInvitedTo(null);

        if (!accept) {
            author.send(new MessageInviteResult(false, fromName,
                    "Игрок '" + fromName + "' отклонил ваше приглашение."));
            return;
        }
        if (author.getGame() != null || from.getGame() != null) {
            String err = "Игра невозможна: один из игроков уже участвует в партии";
            author.send(new MessageInviteResult(false, fromName, err));
            from.send(new MessageError(err));
            return;
        }

        GameSession game = new GameSession(author, from);
        author.setGame(game);
        from.setGame(game);
        author.send(new MessageInviteResult(true, fromName,
                "Игрок '" + fromName + "' принял ваше приглашение."));
        author.send(new MessageGameStart(fromName, 'X', true));
        from.send(new MessageGameStart(toName, 'O', false));
        System.out.println("Началась игра: " + toName + " (X) против " + fromName + " (O)");
    }

    public synchronized void move(CommandThread from, int row, int col) {
        GameSession game = from.getGame();
        if (game == null)           { from.send(new MessageError("Вы не играете")); return; }
        if (game.isFinished())      { from.send(new MessageError("Партия уже завершена")); return; }
        if (!game.isTurnOf(from))   { from.send(new MessageError("Сейчас не ваш ход")); return; }
        if (!game.canPut(row, col)) {
            from.send(new MessageError("Клетка (" + (row + 1) + "," + (col + 1) + ") занята или вне поля"));
            return;
        }

        char mark = game.markOf(from);
        game.put(row, col, mark);
        CommandThread opponent = game.opponentOf(from);

        from.send(new MessageMoveResult(true, "Ход принят", row, col, mark, false));
        opponent.send(new MessageMoveIncoming(row, col, mark, true));

        char winner = game.winner();
        if (winner != 0 || game.isFull()) {
            game.finish();
            from.setGame(null);
            opponent.setGame(null);
            char w = (winner == 0) ? ' ' : winner;
            String text = (winner == 0) ? "Ничья!" : ("Победил " + game.nameOf(winner) + " (" + winner + ")");
            from.send(new MessageGameOver(w, text));
            opponent.send(new MessageGameOver(w, text));
            System.out.println("Партия завершена: " + text);
        }
    }
}