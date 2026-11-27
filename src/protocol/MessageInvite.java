package protocol;

public class MessageInvite extends Message {
    private static final long serialVersionUID = 1L;
    private final String toName;

    public MessageInvite(String toName) {
        super(Protocol.INVITE);
        this.toName = toName;
    }

    public String getToName() { return toName; }
}