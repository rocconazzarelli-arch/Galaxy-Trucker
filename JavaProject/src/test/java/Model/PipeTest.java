package Model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PipeTest {

    @Test
    void getSymbol() {
        Pipe pipe = new Pipe(new int[]{0, 1, 0, 1}, 0, 0, null, "pipeSymbol");
        assertEquals("I", pipe.getSymbol(), "Pipe symbol should be 'I'");
    }
}