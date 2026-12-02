package com.nangorblast.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

import com.nangorblast.exception.InvalidMenuInputException;

class MenuViewTest {
    @Test 
    void angkaValidMemilihMenuYangBenar() throws InvalidMenuInputException {
        assertEquals(MenuOption.START_GAME, MenuView.pilih('1'));
        assertEquals(MenuOption.HOW_TO_PLAY, MenuView.pilih('2'));
        assertEquals(MenuOption.EXIT, MenuView.pilih('5'));
    }    

    @Test 
    void inputTidakValidMelemparException() {
        assertThrows(InvalidMenuInputException.class, () -> MenuView.pilih('0'));
        assertThrows(InvalidMenuInputException.class, () -> MenuView.pilih('6'));
        assertThrows(InvalidMenuInputException.class, () -> MenuView.pilih('x'));
    }
}