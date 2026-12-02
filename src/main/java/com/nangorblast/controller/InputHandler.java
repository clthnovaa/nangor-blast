package com.nangorblast.controller;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.Screen;
import com.nangorblast.util.Direction;

public class InputHandler implements Runnable {
    private static final Logger log = Logger.getLogger(InputHandler.class.getName());
    private static final long JEDA_CEK_MS = 10;
    private final Screen screen;
    private final BlockingQueue<Command> queue = new LinkedBlockingQueue<>();
    private final Map<Character, Command> keyBindings = new ConcurrentHashMap<>();
    private volatile boolean running = true;

    public InputHandler(Screen screen) {
        this.screen = screen;
        keyBindings.put('w', new MoveCommand(Direction.UP));
        keyBindings.put('a', new MoveCommand(Direction.LEFT));
        keyBindings.put('s', new MoveCommand(Direction.DOWN));
        keyBindings.put('d', new MoveCommand(Direction.RIGHT));  
        keyBindings.put('p', new PauseCommand());    
        keyBindings.put('b', new PlaceBombCommand());
        keyBindings.put('e', new SelectBombTypeCommand());
        keyBindings.put('q', new DetonateCommand());  
    }

    @Override 
    public void run() {
        while (running && !Thread.currentThread().isInterrupted()) {
            try {
                KeyStroke key = screen.pollInput();
                if (key == null) {
                    Thread.sleep(JEDA_CEK_MS);
                } else if (key.getKeyType() == KeyType.EOF) {
                    running = false;
                } else if (key.getKeyType() == KeyType.Character) {
                    submit(commandFor(key.getCharacter()));
                }
            } catch (IOException e) {
                log.warning("Gagal membaca keyboard: " + e.getMessage());
                running = false;
            } catch (InterruptedException e) {
                return;
            }
        }
    }

    public void bind(char key, Command command) {
        keyBindings.put(Character.toLowerCase(key), command);
    }

    public Command commandFor(char key) {
        return keyBindings.get(Character.toLowerCase(key));
    }

    public void submit(Command command) {
        if (command != null) {
            queue.offer(command);
        }
    }

    public Command poll() {
        return queue.poll();
    }

    public void stop() {
        running = false;
    }
}
