package protocol;

public class MessageConnectResult extends Message {
    private static final long serialVersionUID = 1L;
    private final boolean ok;
    private final String info;

    public MessageConnectResult(boolean ok, String info) {
        super(Protocol.CONNECT_RESULT);
        this.ok = ok;
        this.info = info;
    }

    public boolean isOk() { return ok; }
    public String getInfo() { return info; }
}