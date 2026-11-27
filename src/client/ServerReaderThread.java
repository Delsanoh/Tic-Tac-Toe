package client;

import protocol.Message;
import protocol.MessageError;
import protocol.MessageGameStart;
import protocol.MessageGameOver;
import protocol.MessageInviteIncoming;
import protocol.MessageInviteResult;
import protocol.MessageMoveIncoming;
import protocol.MessageMoveResult;
import protocol.MessageOpponentLeft;
import protocol.MessagePlayersListResult;
import protocol.Protocol;

import java.io.EOFException;
import java.io.IOException;
import java.net.SocketException;
import java.util.List;
import java.util.stream.Collectors;

public class ServerReaderThread extends Thread {

    private final GameClient client;

    public ServerReaderThread(GameClient client) {
        this.client = client;
        setDaemon(true);
    }

    @Override
    public void run() {
        try {
            while (true) {
                Object obj = client.readFromServer();
                if (obj instanceof Message) {
                    handle((Message) obj);
                }
            }
        } catch (EOFException | SocketException e) {
            if (!client.isClosing()) client.connectionLost("Соединение с сервером потеряно.");
        } catch (IOException | ClassNotFoundException e) {
            if (!client.isClosing()) client.connectionLost("Ошибка чтения от сервера: " + e);
        }
    }

    private void handle(Message msg) {
        switch (msg.getType()) {
            case Protocol.PLAYERS_LIST_RESULT: {
                MessagePlayersListResult m = (MessagePlayersListResult) msg;
                List<String> others = m.getPlayers().stream()
                        .filter(p -> !p.equals(client.getName()))
                        .collect(Collectors.toList());
                client.uiPrint(others.isEmpty()
                        ? " Других игроков пока нет."
                        : " Игроки онлайн: " + String.join(", ", others));
                break;
            }
            case Protocol.INVITE_INCOMING: {
                MessageInviteIncoming m = (MessageInviteIncoming) msg;
                client.setIncomingInviteFrom(m.getFromName());
                client.uiPrint(" Игрок '" + m.getFromName() + "' приглашает вас сыграть. Ответ: accept или decline");
                break;
            }
            case Protocol.INVITE_RESULT: {
                MessageInviteResult m = (MessageInviteResult) msg;
                // при согласии сразу следует GAME_START, он сам вернёт приглашение ввода
                if (m.isAccept()) client.say(" " + m.getInfo());
                else client.uiPrint(" " + m.getInfo());
                break;
            }

            case Protocol.GAME_START:
                client.startGame((MessageGameStart) msg);
                break;

            case Protocol.MOVE_RESULT:
                client.applyMyMove((MessageMoveResult) msg);
                break;

            case Protocol.MOVE_INCOMING:
                client.applyOpponentMove((MessageMoveIncoming) msg);
                break;

            case Protocol.GAME_OVER:
                client.gameOver((MessageGameOver) msg);
                break;

            case Protocol.OPPONENT_LEFT:
                client.opponentLeft((MessageOpponentLeft) msg);
                break;

            case Protocol.ERROR:
                client.uiPrint("[!] " + ((MessageError) msg).getText());
                break;

            default:
                client.uiPrint("[!] Неизвестное сообщение типа " + msg.getType());
        }
    }
}
