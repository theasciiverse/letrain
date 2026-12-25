package letrain.mvp.impl.terminal;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.input.KeyType;
import java.io.ByteArrayOutputStream;
import java.io.PipedInputStream;
import java.io.PipedOutputStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

class LauncherTerminalTest {
    @Test
    @Timeout(10)
    void keysAndSizesComeThroughOneStream() throws Exception {
        PipedOutputStream launcher = new PipedOutputStream();
        LauncherTerminal terminal = new LauncherTerminal(new LauncherTerminal.Keys(),
                new PipedInputStream(launcher), new ByteArrayOutputStream(), "100x30");
        assertEquals(new TerminalSize(100, 30), terminal.getTerminalSize());

        launcher.write("a\u00f1".getBytes(StandardCharsets.UTF_8));
        launcher.write(0xFF);
        launcher.write("120;".getBytes(StandardCharsets.US_ASCII));
        launcher.flush();
        launcher.write("40\n\033[A\r".getBytes(StandardCharsets.US_ASCII));
        launcher.flush();

        assertEquals('a', terminal.readInput().getCharacter());
        assertEquals('\u00f1', terminal.readInput().getCharacter());
        assertEquals(KeyType.ArrowUp, terminal.readInput().getKeyType());
        assertEquals(KeyType.Enter, terminal.readInput().getKeyType());
        assertEquals(new TerminalSize(120, 40), terminal.getTerminalSize());
    }
}
