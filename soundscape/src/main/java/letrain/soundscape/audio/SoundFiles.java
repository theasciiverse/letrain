package letrain.soundscape.audio;

import com.jcraft.jogg.Packet;
import com.jcraft.jogg.Page;
import com.jcraft.jogg.StreamState;
import com.jcraft.jogg.SyncState;
import com.jcraft.jorbis.Block;
import com.jcraft.jorbis.Comment;
import com.jcraft.jorbis.DspState;
import com.jcraft.jorbis.Info;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.UnsupportedAudioFileException;

/**
 * Opens the game's sounds. A packaged build holds them as Ogg Vorbis under their old {@code .wav}
 * names (a tenth of the size), so the content decides, not the name. Vorbis comes out as 16-bit
 * little-endian PCM with the sample rate, channels and length it was made from.
 */
public final class SoundFiles {
    private static final int CHUNK = 8192;

    private SoundFiles() {}

    public static AudioInputStream open(URL url) throws IOException, UnsupportedAudioFileException {
        InputStream in = new BufferedInputStream(url.openStream());
        in.mark(4);
        byte[] magic = in.readNBytes(4);
        in.reset();
        if (magic.length == 4 && magic[0] == 'O' && magic[1] == 'g' && magic[2] == 'g'
                && magic[3] == 'S') {
            try (in) {
                return decode(in);
            }
        }
        in.close();
        return AudioSystem.getAudioInputStream(url);
    }

    static AudioInputStream decode(InputStream in) throws IOException {
        SyncState sync = new SyncState();
        StreamState stream = new StreamState();
        Info info = new Info();
        Comment comment = new Comment();
        Page page = new Page();
        Packet packet = new Packet();
        DspState dsp = new DspState();
        Block block = new Block(dsp);
        ByteArrayOutputStream pcm = new ByteArrayOutputStream(1 << 20);
        sync.init();
        info.init();
        comment.init();

        int headers = 0;
        long length = -1;
        boolean started = false;
        while (true) {
            int got = sync.pageout(page);
            if (got == 0) {
                int at = sync.buffer(CHUNK);
                int read = in.read(sync.data, at, CHUNK);
                if (read <= 0) {
                    break;
                }
                sync.wrote(read);
                continue;
            }
            if (got < 0) {
                throw new IOException("damaged Ogg data");
            }
            if (!started) {
                stream.init(page.serialno());
                started = true;
            }
            stream.pagein(page);
            if (page.eos() != 0) {
                length = page.granulepos();
            }
            while (stream.packetout(packet) == 1) {
                if (headers < 3) {
                    if (info.synthesis_headerin(comment, packet) < 0) {
                        throw new IOException("not a Vorbis stream");
                    }
                    if (++headers == 3) {
                        dsp.synthesis_init(info);
                        block.init(dsp);
                    }
                    continue;
                }
                if (block.synthesis(packet) == 0) {
                    dsp.synthesis_blockin(block);
                }
                drain(dsp, info, pcm);
            }
        }
        if (headers < 3) {
            throw new IOException("no Vorbis stream");
        }
        byte[] bytes = pcm.toByteArray();
        int frame = 2 * info.channels;
        long frames = bytes.length / frame;
        if (length >= 0) {
            frames = Math.min(frames, length); // the last block is longer than the sound
        }
        AudioFormat format = new AudioFormat(info.rate, 16, info.channels, true, false);
        return new AudioInputStream(new ByteArrayInputStream(bytes, 0, (int) (frames * frame)),
                format, frames);
    }

    private static void drain(DspState dsp, Info info, ByteArrayOutputStream pcm) {
        float[][][] samples = new float[1][][];
        int[] offset = new int[info.channels];
        int count;
        while ((count = dsp.synthesis_pcmout(samples, offset)) > 0) {
            byte[] out = new byte[count * 2 * info.channels];
            int at = 0;
            for (int i = 0; i < count; i++) {
                for (int channel = 0; channel < info.channels; channel++) {
                    int value = Math.round(samples[0][channel][offset[channel] + i] * 32767f);
                    value = Math.max(-32768, Math.min(32767, value));
                    out[at++] = (byte) value;
                    out[at++] = (byte) (value >> 8);
                }
            }
            pcm.write(out, 0, out.length);
            dsp.synthesis_read(count);
        }
    }
}
