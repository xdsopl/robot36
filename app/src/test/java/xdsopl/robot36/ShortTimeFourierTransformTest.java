/*
Short Time Fourier Transform tests

Copyright 2026 Ahmet Inan <xdsopl@gmail.com>
*/

package xdsopl.robot36;

import org.junit.Test;

import static org.junit.Assert.*;

public class ShortTimeFourierTransformTest {
	private static double clickPower(int length, int hop, int position) {
		ShortTimeFourierTransform stft = new ShortTimeFourierTransform(length, 3, hop);
		Complex input = new Complex();
		double sum = 0;
		for (int i = 0; i < 7 * length; ++i)
			if (stft.push(input.set(i == 2 * length + position ? 1 : 0)))
				for (float power : stft.power)
					sum += power;
		return sum;
	}

	@Test
	public void halfLengthHopKeepsClicks() {
		int length = 420;
		double min = Double.MAX_VALUE, max = 0;
		for (int i = 0; i < length; ++i) {
			double power = clickPower(length, length / 2, i);
			min = Math.min(min, power);
			max = Math.max(max, power);
		}
		assertTrue(min > max / 2);
	}

	@Test
	public void toneAppearsInItsBin() {
		int length = 420, bin = 19;
		for (int hop : new int[]{length, length / 2}) {
			ShortTimeFourierTransform stft = new ShortTimeFourierTransform(length, 3, hop);
			Complex input = new Complex();
			for (int i = 0; i < 5 * length; ++i)
				assertEquals((i + 1) % hop == 0, stft.push(input.polar(1, (float) (2 * Math.PI * ((i * bin) % length) / length))));
			assertEquals(1, stft.power[bin], 0.02);
			assertEquals(0, stft.power[bin + 2], 1e-4);
			assertEquals(0, stft.power[bin - 2], 1e-4);
		}
	}

	@Test
	public void rejectsBadArguments() {
		for (int[] args : new int[][]{{11, 3, 11}, {420, 0, 420}, {1, 1, 1}, {420, 3, 0}, {420, 3, 211}}) {
			try {
				new ShortTimeFourierTransform(args[0], args[1], args[2]);
			} catch (IllegalArgumentException ignored) {
				continue;
			}
			fail("Accepted " + args[0] + ", " + args[1] + ", " + args[2]);
		}
	}
}
