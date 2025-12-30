package Main.constants;

public enum SessionMenuConstants {
    EXIT(0), PRINT_SESSION(1), ADD_SESSION(2), UPDATE_SESSION(3),
    DELETE_SESSION(4), FIND_SESSION(5), FILTER_BY_CLIENT_ID(6), FILTER_BY_DATE_RANGE(7);

    private final int value;

    SessionMenuConstants(int value) {
        this.value = value;
    }

    public static SessionMenuConstants getConstant(int value) {
        for (SessionMenuConstants constant : SessionMenuConstants.values()) {
            if (constant.value == value) {
                return constant;
            }
        }
        return null;
    }

    public int value() {
        return value;
    }
}
