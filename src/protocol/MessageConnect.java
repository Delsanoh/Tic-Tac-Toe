package protocol;

public class MessageConnect extends Message {
    private static final long serialVersionUID = 1L;
    private final String name;

    public MessageConnect(String name) {
        super(Protocol.CONNECT);
        this.name = name;
    }

    public String getName() { return name; }
}