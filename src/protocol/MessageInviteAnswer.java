package protocol;

public class MessageInviteAnswer extends Message {
    private static final long serialVersionUID = 1L;
    private final String toName;
    private final boolean accept;

    public MessageInviteAnswer(String toName, boolean accept) {
        super(Protocol.INVITE_ANSWER);
        this.toName = toName;
        this.accept = accept;
    }

    public String getToName() { return toName; }
    public boolean isAccept() { return accept; }
}