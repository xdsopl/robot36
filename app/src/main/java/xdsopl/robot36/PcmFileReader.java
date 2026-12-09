/*
PCM file reader interface

Copyright 2026 Exley Rowan <Exera1103@163.com>
*/

package xdsopl.robot36;

import java.io.Closeable;
import java.io.IOException;

/** File decoding boundary: native file bytes in, interleaved float PCM frames out. */
public interface PcmFileReader extends Closeable {
	/** Actual output format, established when opened and fixed for this reader. */
	int getSampleRate();
	int getChannels();
	/**
	 * Fills complete frames with finite float PCM in the range -1 to 1.
	 * Only the returned frame count times the channel count is valid; never retains the array.
	 * Returns zero only after all decoded PCM has been delivered, never while waiting for output.
	 */
	int read(float[] pcm) throws IOException;
}
