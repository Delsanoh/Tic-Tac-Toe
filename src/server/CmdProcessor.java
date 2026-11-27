package server;

import protocol.Message;
import protocol.MessageConnect;
import protocol.MessageConnectResult;
import protocol.MessageError;
import protocol.MessageInvite;
import protocol.MessageInviteAnswer;
import protocol.MessageMove;
import protocol.MessagePlayersListResult;
import protocol.Protocol;

public class CmdProcessor {

    private final GameServer server;
    private final CommandThread client;

    public CmdProcessor(GameServer server, CommandThread client) {
        this.server = server;
        this.client = client;
    }

    public void process(Message msg) {
        switch (msg.getType()) {
            case Protocol.CONNECT: {
                MessageConnect m = (MessageConnect) msg;
                String error = server.register(m.getName(), client);
                client.send(error == null
                        ? new MessageConnectResult(true, "Регистрация успешна, имя: " + m.getName())
                        : new MessageConnectResult(false, error));
                break;
            }
            case Protocol.DISCONNECT:
                server.unregister(client);
                break;

            case Protocol.PLAYERS_LIST:
                client.send(new MessagePlayersListResult(server.players()));
                break;

            case Protocol.INVITE:
                server.invite(client, ((MessageInvite) msg).getToName());
                break;

            case Protocol.INVITE_ANSWER: {
                MessageInviteAnswer m = (MessageInviteAnswer) msg;
                server.inviteAnswer(client, m.getToName(), m.isAccept());
                break;
            }
            case Protocol.MOVE: {
                MessageMove m = (MessageMove) msg;
                server.move(client, m.getRow(), m.getCol());
                break;
            }
            default:
                client.send(new MessageError("Неизвестный тип сообщения: " + msg.getType()));
        }
    }
}