package protocol;

public class MessageInviteIncoming extends Message {
    private static final long serialVersionUID = 1L;
    private final String fromName;

    public MessageInviteIncoming(String fromName) {
        super(Protocol.INVITE_INCOMING);
        this.fromName = fromName;
    }

    public String getFromName() { return fromName; }
}