/*
Fast Fourier Transform tests

Copyright 2026 Ahmet Inan <xdsopl@gmail.com>
*/

package xdsopl.robot36;

import org.junit.Test;

import static org.junit.Assert.*;

public class FastFourierTransformTest {
	private static Complex[] zeros(int length) {
		Complex[] array = new Complex[length];
		for (int i = 0; i < length; ++i)
			array[i] = new Complex();
		return array;
	}

	@Test
	public void matchesDirectTransform() {
		for (int length : new int[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 21, 25, 27, 29, 32, 35, 49, 64, 121, 143, 420, 800, 1102}) {
			Complex[] input = zeros(length), forward = zeros(length), backward = zeros(length);
			for (int i = 0; i < length; ++i)
				input[i].set((float) Math.sin(i * i + 1), (float) Math.cos(3 * i * i));
			FastFourierTransform fft = new FastFourierTransform(length);
			fft.forward(forward, input);
			fft.backward(backward, forward);
			for (int k = 0; k < length; ++k) {
				double real = 0, imag = 0;
				for (int n = 0; n < length; ++n) {
					double x = -(2.0 * Math.PI * ((n * k) % length)) / length;
					real += input[n].real * Math.cos(x) - input[n].imag * Math.sin(x);
					imag += input[n].real * Math.sin(x) + input[n].imag * Math.cos(x);
				}
				assertEquals(real / length, forward[k].real / length, 1e-6);
				assertEquals(imag / length, forward[k].imag / length, 1e-6);
				assertEquals(input[k].real, backward[k].real / length, 1e-5);
				assertEquals(input[k].imag, backward[k].imag / length, 1e-5);
			}
		}
	}
}
