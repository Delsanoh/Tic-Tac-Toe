package protocol;

import java.util.ArrayList;
import java.util.List;

public class MessagePlayersListResult extends Message {
    private static final long serialVersionUID = 1L;
    private final List<String> players;

    public MessagePlayersListResult(List<String> players) {
        super(Protocol.PLAYERS_LIST_RESULT);
        this.players = new ArrayList<>(players);
    }

    public List<String> getPlayers() { return players; }
}