package protocol;

public class MessageMoveResult extends Message {
    private static final long serialVersionUID = 1L;
    private final boolean ok;
    private final String info;
    private final int row;
    private final int col;
    private final char myMark;
    private final boolean myTurnNext;

    public MessageMoveResult(boolean ok, String info, int row, int col, char myMark, boolean myTurnNext) {
        super(Protocol.MOVE_RESULT);
        this.ok = ok;
        this.info = info;
        this.row = row;
        this.col = col;
        this.myMark = myMark;
        this.myTurnNext = myTurnNext;
    }

    public boolean isOk() { return ok; }
    public String getInfo() { return info; }
    public int getRow() { return row; }
    public int getCol() { return col; }
    public char getMyMark() { return myMark; }
    public boolean isMyTurnNext() { return myTurnNext; }
}