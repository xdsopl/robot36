/*
FLAC file reader tests

Copyright 2026 Exley Rowan <Exera1103@163.com>
*/

package xdsopl.robot36;

import android.content.Context;
import android.net.Uri;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.IOException;
import java.util.Arrays;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class FlacFileReaderTest {
	static Context context() { return InstrumentationRegistry.getInstrumentation().getTargetContext(); }
	static File fixture(String asset) throws IOException {
		// The suffix must not make a lossless file show the MP3 warning.
		File file = File.createTempFile("flac-reader-", ".mp3", context().getCacheDir());
		try (InputStream in = InstrumentationRegistry.getInstrumentation().getContext().getAssets().open("flac/" + asset);
				FileOutputStream out = new FileOutputStream(file)) {
			byte[] buffer = new byte[4096];
			int count;
			while ((count = in.read(buffer)) != -1) out.write(buffer, 0, count);
		}
		return file;
	}

	private static int sample(int frame, int channel, int bits) {
		if (frame == 0) return -(1 << (bits - 1));
		if (frame == 1) return (1 << (bits - 1)) - 1;
		int phase = frame * (channel == 0 ? 31 : 47) % 2048 - 1024;
		return (phase << (bits - 12)) + (bits == 24 ? frame % 251 - 125 : 0);
	}

	private void checkAudio(String asset, int rate, int channels, int bits, int expectedFrames) throws Exception {
		File file = fixture(asset);
		try {
			Uri uri = Uri.fromFile(file);
			assertEquals(AudioFileReaders.Type.FLAC, AudioFileReaders.detect(context(), uri));
			try (PcmFileReader reader = AudioFileReaders.open(context(), uri, AudioFileReaders.Type.FLAC)) {
				assertEquals(rate, reader.getSampleRate());
				assertEquals(channels, reader.getChannels());
				float[] block = new float[173 * channels + channels - 1];
				int total = 0;
				while (true) {
					Arrays.fill(block, Float.NaN);
					int frames = reader.read(block);
					assertTrue(frames >= 0 && frames <= 173);
					for (int i = frames * channels; i < block.length; ++i) assertTrue(Float.isNaN(block[i]));
					if (frames == 0) break;
					assertTrue("Extra decoded frames", total + frames <= expectedFrames);
					for (int frame = 0; frame < frames; ++frame) {
						for (int channel = 0; channel < channels; ++channel) {
							float expected = sample(total + frame, channel, bits) / (float) (1 << (bits - 1));
							// System extractors can quantize 24-bit FLAC to PCM16. Allow at
							// most one PCM16 step, while 16-bit input must remain exact.
							assertEquals("PCM frame " + (total + frame) + ", channel " + channel,
									expected, block[frame * channels + channel], bits > 16 ? 1f / 32768 : 0f);
						}
					}
					total += frames;
				}
				assertEquals("Missing final PCM frames", expectedFrames, total);
				assertEquals(0, reader.read(block));
			}
		} finally { file.delete(); }
	}

	@Test public void mono16BitMatchesOriginalPcmThroughEof() throws Exception {
		checkAudio("mono-16.flac", 32000, 1, 16, 10037);
	}

	@Test public void stereo24BitMatchesPcmWithinPlatformPrecision() throws Exception {
		checkAudio("stereo-24.flac", 48000, 2, 24, 15013);
	}
}
