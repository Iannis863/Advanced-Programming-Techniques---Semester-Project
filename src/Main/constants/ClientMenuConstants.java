package Main.constants;

public enum ClientMenuConstants {
    EXIT(0), PRINT_CLIENT(1), ADD_CLIENT(2), UPDATE_CLIENT(3),
    DELETE_CLIENT(4), FIND_CLIENT(5), FILTER_BY_NAME(6),
    FILTER_BY_DOMAIN(7);

    private final int value;

    ClientMenuConstants(int value) {
        this.value = value;
    }

    public static ClientMenuConstants getConstant(int value) {
        for (ClientMenuConstants constant : ClientMenuConstants.values()) {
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
