package View.TUI;

import java.io.PrintStream;

class GalaxyTruckersPrintStream extends PrintStream {
    GalaxyTruckersPrintStream() {
        super(System.out, true);
    }
}
