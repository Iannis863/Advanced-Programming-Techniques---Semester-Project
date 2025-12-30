package Main.constants;

public enum ReportsMenuConstants {
    SESSIONS_PER_CLIENT(1), CLIENTS_WITH_MORE_THAN_N_SESSIONS(2), CLIENTS_WITH_NO_SESSIONS(3),
    LATEST_SESSION_PER_CLIENT(4), AVERAGE_SESSIONS_PER_CLIENT(5), EXIT(0);

    private final int value;

    ReportsMenuConstants(int value) {
        this.value = value;
    }

    public static ReportsMenuConstants getConstant(int value) {
        for (ReportsMenuConstants constant : ReportsMenuConstants.values()) {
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
