package protocol;

public class MessageGameOver extends Message {
    private static final long serialVersionUID = 1L;
    private final char winnerMark;
    private final String text;

    public MessageGameOver(char winnerMark, String text) {
        super(Protocol.GAME_OVER);
        this.winnerMark = winnerMark;
        this.text = text;
    }

    public char getWinnerMark() { return winnerMark; }
    public String getText() { return text; }
}