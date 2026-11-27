package protocol;

public class MessageError extends Message {
    private static final long serialVersionUID = 1L;
    private final String text;

    public MessageError(String text) {
        super(Protocol.ERROR);
        this.text = text;
    }

    public String getText() { return text; }
}