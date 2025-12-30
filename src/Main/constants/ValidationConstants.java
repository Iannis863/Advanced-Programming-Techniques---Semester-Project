package Main.constants;

public enum ValidationConstants {
    CLIENT_ID_MIN_VALUE(0), AT_POSITION_MIN_VALUE(0);

    private final int value;

    ValidationConstants(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}
