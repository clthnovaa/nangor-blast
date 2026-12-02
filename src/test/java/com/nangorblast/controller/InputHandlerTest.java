package com.nangorblast.controller;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import org.junit.jupiter.api.Test;

class InputHandlerTest {
    
    @Test 
    void tombolDiubahJadiCommandYangBenar() {
        InputHandler input = new InputHandler(null);
        assertInstanceOf(MoveCommand.class, input.commandFor('w'));
        assertInstanceOf(MoveCommand.class, input.commandFor('D'));
        assertInstanceOf(PauseCommand.class, input.commandFor('p')); 
        assertNull(input.commandFor('x'));
    }

    @Test 
    void commandMasukAntrianLaluDiambil() {
        InputHandler input = new InputHandler(null);
        Command c = input.commandFor('a');
        input.submit(c);
        assertSame(c, input.poll());
        assertNull(input.poll());
    }

    @Test
    void bindMenambahTombolBaru() {
        InputHandler input = new InputHandler(null);
        Command c = new PauseCommand();
        input.bind('1', c);
        assertSame(c, input.commandFor('1'));
    }
}