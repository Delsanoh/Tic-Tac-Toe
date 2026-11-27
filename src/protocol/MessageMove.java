package protocol;

public class MessageMove extends Message {
    private static final long serialVersionUID = 1L;
    private final int row;
    private final int col;

    public MessageMove(int row, int col) {
        super(Protocol.MOVE);
        this.row = row;
        this.col = col;
    }

    public int getRow() { return row; }
    public int getCol() { return col; }
}