/*
Short Time Fourier Transform

Copyright 2025 Ahmet Inan <xdsopl@gmail.com>
*/

package xdsopl.robot36;

public class ShortTimeFourierTransform {
	private final FastFourierTransform fft;
	private final Complex[] prev, fold, freq;
	private final float[] weight;
	private final Complex temp;
	private final int hop;
	private int index;

	public final float[] power;

	ShortTimeFourierTransform(int length, int overlap, int hop) {
		fft = new FastFourierTransform(length);
		if (overlap < 1)
			throw new IllegalArgumentException("Overlap must be positive, but was: " + overlap);
		if (length * overlap < 3)
			throw new IllegalArgumentException("Window length must be at least 3, but was: " + length * overlap);
		if (hop < 1 || length % hop != 0)
			throw new IllegalArgumentException("Hop must be a positive divisor of " + length + ", but was: " + hop);
		this.hop = hop;
		prev = new Complex[length * overlap];
		for (int i = 0; i < length * overlap; ++i)
			prev[i] = new Complex();
		fold = new Complex[length];
		for (int i = 0; i < length; ++i)
			fold[i] = new Complex();
		freq = new Complex[length];
		for (int i = 0; i < length; ++i)
			freq[i] = new Complex();
		temp = new Complex();
		power = new float[length];
		weight = new float[length * overlap];
		for (int i = 0; i < length * overlap; ++i)
			weight[i] = (float)(Filter.lowPass(1, length, i, length * overlap) * Hann.window(i, length * overlap));
	}

	boolean push(Complex input) {
		prev[index].set(input);
		index = (index + 1) % prev.length;
		if (index % hop != 0)
			return false;
		for (int i = 0; i < fold.length; ++i, index = (index + 1) % prev.length)
			fold[index % fold.length].set(prev[index]).mul(weight[i]);
		for (int i = fold.length; i < prev.length; ++i, index = (index + 1) % prev.length)
			fold[index % fold.length].add(temp.set(prev[index]).mul(weight[i]));
		fft.forward(freq, fold);
		for (int i = 0; i < power.length; ++i)
			power[i] = freq[i].norm();
		return true;
	}
}