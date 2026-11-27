package protocol;

public class MessageOpponentLeft extends Message {
    private static final long serialVersionUID = 1L;
    private final String text;

    public MessageOpponentLeft(String text) {
        super(Protocol.OPPONENT_LEFT);
        this.text = text;
    }

    public String getText() { return text; }
}