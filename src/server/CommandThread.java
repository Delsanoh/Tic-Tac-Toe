package server;

import protocol.Message;

import java.io.BufferedOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.net.SocketException;

public class CommandThread extends Thread {

    private final GameServer server;
    private final Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;

    private volatile String playerName;
    private volatile GameSession game;
    private volatile String invitedTo;
    private volatile String invitedBy;

    public CommandThread(GameServer server, Socket socket) {
        this.server = server;
        this.socket = socket;
    }

    @Override
    public void run() {
        try {
            out = new ObjectOutputStream(new BufferedOutputStream(socket.getOutputStream()));
            out.flush();
            in = new ObjectInputStream(socket.getInputStream());

            CmdProcessor processor = new CmdProcessor(server, this);
            while (true) {
                Object obj = in.readObject();
                if (obj instanceof Message) {
                    processor.process((Message) obj);
                }
            }
        } catch (EOFException | SocketException e) {
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Ошибка обслуживания клиента: " + e);
        } finally {
            server.unregister(this);
            try { socket.close(); } catch (IOException ignored) {}
        }
    }

    public synchronized void send(Message msg) {
        try {
            out.writeObject(msg);
            out.flush();
        } catch (IOException e) {
        }
    }

    public String getPlayerName()          { return playerName; }
    public void setPlayerName(String n)    { this.playerName = n; }
    public GameSession getGame()           { return game; }
    public void setGame(GameSession g)     { this.game = g; }
    public String getInvitedTo()           { return invitedTo; }
    public void setInvitedTo(String s)     { this.invitedTo = s; }
    public String getInvitedBy()           { return invitedBy; }
    public void setInvitedBy(String s)     { this.invitedBy = s; }
}