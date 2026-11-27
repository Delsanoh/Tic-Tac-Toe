package protocol;

public class MessagePlayersList extends Message {
    private static final long serialVersionUID = 1L;

    public MessagePlayersList() {
        super(Protocol.PLAYERS_LIST);
    }
}