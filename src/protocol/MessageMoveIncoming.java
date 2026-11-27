package protocol;

public class MessageMoveIncoming extends Message {
    private static final long serialVersionUID = 1L;
    private final int row;
    private final int col;
    private final char mark;
    private final boolean myTurnNext;

    public MessageMoveIncoming(int row, int col, char mark, boolean myTurnNext) {
        super(Protocol.MOVE_INCOMING);
        this.row = row;
        this.col = col;
        this.mark = mark;
        this.myTurnNext = myTurnNext;
    }

    public int getRow() { return row; }
    public int getCol() { return col; }
    public char getMark() { return mark; }
    public boolean isMyTurnNext() { return myTurnNext; }
}