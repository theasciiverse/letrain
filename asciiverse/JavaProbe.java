import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Mixer;

/** Says whether a Java can make sound: its library, and the devices it finds. */
public class JavaProbe {
    public static void main(String[] args) {
        String home = System.getProperty("java.home");
        String library = System.mapLibraryName("jsound");
        System.out.println("java.home " + home + ", version " + System.getProperty("java.version"));
        System.out.println(library + ": "
                + (new java.io.File(home + "/lib/" + library).isFile() ? "there" : "MISSING"));
        try {
            Mixer.Info[] mixers = AudioSystem.getMixerInfo();
            System.out.println("sound devices: " + mixers.length + " "
                    + java.util.Arrays.toString(mixers));
        } catch (Throwable e) {
            System.out.println("sound devices: " + e);
        }
        try {
            System.out.println("color: " + new java.awt.Color(1, 2, 3));
        } catch (Throwable e) {
            System.out.println("color: " + e);
        }
    }
}
