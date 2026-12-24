package letrain.settings;

import java.io.File;

/**
 * Where the player's own files go: {@code $XDG_STATE_HOME/letrain}, by default
 * {@code ~/.local/state/letrain}, and {@code %LOCALAPPDATA%\letrain} on Windows.
 */
public final class StateFolder {
    private StateFolder() {}

    /** The folder, created when missing. */
    public static File get() {
        File folder = new File(base(), "letrain");
        folder.mkdirs();
        return folder;
    }

    /** The folder the save and scenario dialogs open in, created when missing. */
    public static File saves() {
        File folder = new File(get(), "saves");
        folder.mkdirs();
        return folder;
    }

    /** A bare name typed in the console means a file in {@link #saves()}; a path stays a path. */
    public static File inSaves(String name) {
        File file = new File(name);
        return file.getParent() == null && !file.isAbsolute() ? new File(saves(), name) : file;
    }

    private static File base() {
        String state = System.getenv("XDG_STATE_HOME");
        if (state != null && !state.isBlank()) {
            return new File(state);
        }
        String local = System.getenv("LOCALAPPDATA");
        if (local != null && !local.isBlank() && File.separatorChar == '\\') {
            return new File(local);
        }
        return new File(System.getProperty("user.home"), ".local/state");
    }
}
