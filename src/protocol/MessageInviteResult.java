package protocol;

public class MessageInviteResult extends Message {
    private static final long serialVersionUID = 1L;
    private final boolean accept;
    private final String partnerName;
    private final String info;

    public MessageInviteResult(boolean accept, String partnerName, String info) {
        super(Protocol.INVITE_RESULT);
        this.accept = accept;
        this.partnerName = partnerName;
        this.info = info;
    }

    public boolean isAccept() { return accept; }
    public String getPartnerName() { return partnerName; }
    public String getInfo() { return info; }
}