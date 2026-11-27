package protocol;

public final class Protocol {
    public static final int CONNECT             = 1;
    public static final int CONNECT_RESULT      = 2;
    public static final int DISCONNECT          = 3;
    public static final int PLAYERS_LIST        = 4;
    public static final int PLAYERS_LIST_RESULT = 5;
    public static final int INVITE              = 6;
    public static final int INVITE_INCOMING     = 7;
    public static final int INVITE_ANSWER       = 8;
    public static final int INVITE_RESULT       = 9;
    public static final int GAME_START          = 10;
    public static final int MOVE                = 11;
    public static final int MOVE_RESULT         = 12;
    public static final int MOVE_INCOMING       = 13;
    public static final int GAME_OVER           = 14;
    public static final int OPPONENT_LEFT       = 15;
    public static final int ERROR               = 16;

    private Protocol() {}
}