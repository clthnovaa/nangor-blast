package com.nangorblast.view;

public enum MenuOption {
    START_GAME("Start Game"), HOW_TO_PLAY("How to Play"), MAP_MAKER("Map Maker"), PLAY_CUSTOM_MAP("Play Custom Map"), EXIT("Exit");

    private final String label;

    private MenuOption(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}