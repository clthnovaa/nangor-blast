package com.nangorblast.view;

public enum PauseOption {
    RESUME("Lanjutkan"),
    RESTART("Ulangi dari awal"),
    MAIN_MENU("Kembali ke menu utama");

    private final String label;

    private PauseOption(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
