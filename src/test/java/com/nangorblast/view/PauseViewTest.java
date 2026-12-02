package com.nangorblast.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

import com.nangorblast.exception.InvalidMenuInputException;

class PauseViewTest {
    @Test 
    void angkaValidMemilihPilihanPause() throws InvalidMenuInputException {
        assertEquals(PauseOption.RESUME, PauseView.pilih('1'));
        assertEquals(PauseOption.RESTART, PauseView.pilih('2'));
        assertEquals(PauseOption.MAIN_MENU, PauseView.pilih('3'));
    }   
    
    @Test 
    void inputTidakValidMelemparException() {
        assertThrows(InvalidMenuInputException.class, () -> PauseView.pilih('4'));
        assertThrows(InvalidMenuInputException.class, () -> PauseView.pilih('p'));
    }
}