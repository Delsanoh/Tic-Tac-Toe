package protocol;

public class MessageGameStart extends Message {
    private static final long serialVersionUID = 1L;
    private final String opponentName;
    private final char myMark;
    private final boolean myTurn;

    public MessageGameStart(String opponentName, char myMark, boolean myTurn) {
        super(Protocol.GAME_START);
        this.opponentName = opponentName;
        this.myMark = myMark;
        this.myTurn = myTurn;
    }

    public String getOpponentName() { return opponentName; }
    public char getMyMark() { return myMark; }
    public boolean isMyTurn() { return myTurn; }
}