package client;

import protocol.MessageInvite;
import protocol.MessageInviteAnswer;
import protocol.MessageMove;
import protocol.MessagePlayersList;

import java.io.IOException;

public class CmdHandler {

    private final GameClient client;

    public CmdHandler(GameClient client) {
        this.client = client;
    }

    public void printHelp() {
        client.say(" Команды:\n"
                + "   players         список игроков онлайн\n"
                + "   invite <имя>    пригласить игрока на игру\n"
                + "   accept          принять приглашение\n"
                + "   decline         отклонить приглашение\n"
                + "   move <1-9>      ход в клетку (можно просто ввести цифру)\n"
                + "   board           показать поле\n"
                + "   help            эта справка\n"
                + "   exit            выход");
    }

    public boolean handle(String line) throws IOException {
        String[] parts = line.split("\\s+");
        String cmd = parts[0].toLowerCase();

        if (cmd.matches("[1-9]")) {          // быстрый ход: просто цифра
            move(cmd);
            return true;
        }

        switch (cmd) {
            case "help":
                printHelp();
                return true;

            case "players":
                client.send(new MessagePlayersList());
                return true;

            case "invite": {
                if (parts.length < 2) { client.say("[!] Формат: invite <имя>"); return true; }
                if (client.isInGame()) { client.say("[!] Вы уже играете."); return true; }
                if (parts[1].equals(client.getName())) { client.say("[!] Нельзя пригласить самого себя."); return true; }
                client.send(new MessageInvite(parts[1]));
                client.say(" Приглашение отправлено игроку '" + parts[1] + "'. Ждём ответа...");
                return true;
            }
            case "accept":
            case "decline": {
                String from = client.getIncomingInviteFrom();
                if (from == null) { client.say("[!] У вас нет входящих приглашений."); return true; }
                client.setIncomingInviteFrom(null);
                if (client.isInGame()) { client.say("[!] Вы уже играете, приглашение проигнорировано."); return true; }
                boolean accept = cmd.equals("accept");
                client.send(new MessageInviteAnswer(from, accept));
                if (!accept) client.say(" Приглашение отклонено.");
                return true;
            }
            case "move": {
                if (parts.length < 2) { client.say("[!] Формат: move <1-9>"); return true; }
                move(parts[1]);
                return true;
            }
            case "board":
                client.say(client.isInGame() ? client.boardToString() : "[!] Вы сейчас не играете.");
                return true;

            case "exit":
                return false;

            default:
                client.say("[!] Неизвестная команда. Введите help.");
                return true;
        }
    }

    private void move(String arg) throws IOException {
        if (!client.isInGame()) { client.say("[!] Вы не играете."); return; }
        if (!client.isMyTurn()) { client.say("[!] Сейчас не ваш ход."); return; }
        int n;
        try {
            n = Integer.parseInt(arg);
        } catch (NumberFormatException e) {
            client.say("[!] Формат: move <1-9>");
            return;
        }
        if (n < 1 || n > 9) { client.say("[!] Номер клетки должен быть от 1 до 9."); return; }
        client.send(new MessageMove((n - 1) / 3, (n - 1) % 3));
    }
}
