package protocol;

import java.io.Serializable;

public abstract class Message implements Serializable {
    private static final long serialVersionUID = 1L;
    private final int type;

    protected Message(int type) {
        this.type = type;
    }

    public int getType() {
        return type;
    }
}