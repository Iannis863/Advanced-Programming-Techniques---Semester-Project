package Main.constants;

public enum MainMenuConstants {
    CLIENT(1), SESSION(2), REPORTS(3), UNDO(4), REDO(5), EXIT(0);

    public final int value;

    MainMenuConstants(int value) {
        this.value = value;
    }

    public static MainMenuConstants getConstant(int value) {
        for (MainMenuConstants constant : MainMenuConstants.values()) {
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
