package com.nangorblast.view;

public interface Renderer {
    void render(GameSnapshot snapshot);

    void showMessage(String msg);
}
