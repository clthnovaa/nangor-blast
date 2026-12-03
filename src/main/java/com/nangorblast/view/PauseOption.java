package com.nangorblast.view;

public enum PauseOption {
    RESUME("Resume"),
    RESTART("Restart"),
    MAIN_MENU("Main Menu");

    private final String label;

    private PauseOption(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
