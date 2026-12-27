/*
Fast Fourier Transform

Copyright 2025 Ahmet Inan <xdsopl@gmail.com>
*/

package xdsopl.robot36;

public class FastFourierTransform {
	private static final float COS_1_3 = cos(1, 3);
	private static final float SIN_1_3 = sin(1, 3);

	private final Complex[] tf;
	private final Complex tmpA, tmpB, tmpC, tmpD;
	private final Complex tin0, tin1, tin2, tin3;
	private final Complex[] tinP;

	FastFourierTransform(int length) {
		if (length < 1)
			throw new IllegalArgumentException("Transform length must be positive, but was: " + length);
		int rest = length;
		for (int prime : new int[]{2, 3})
			while (rest % prime == 0)
				rest /= prime;
		int largest = 1;
		while (rest > 1) {
			largest = primeFactor(rest);
			while (rest % largest == 0)
				rest /= largest;
		}
		tinP = new Complex[largest];
		for (int i = 0; i < largest; ++i)
			tinP[i] = new Complex();
		tf = new Complex[length];
		for (int i = 0; i < length; ++i) {
			double x = -(2.0 * Math.PI * i) / length;
			float a = (float) Math.cos(x);
			float b = (float) Math.sin(x);
			tf[i] = new Complex(a, b);
		}
		tmpA = new Complex();
		tmpB = new Complex();
		tmpC = new Complex();
		tmpD = new Complex();
		tin0 = new Complex();
		tin1 = new Complex();
		tin2 = new Complex();
		tin3 = new Complex();
	}

	private static int primeFactor(int n) {
		for (int p = 5; p <= n / p; p += 2)
			if (n % p == 0)
				return p;
		return n;
	}

	private boolean isPowerOfTwo(int n) {
		return n > 0 && (n & (n - 1)) == 0;
	}

	private boolean isPowerOfFour(int n) {
		return isPowerOfTwo(n) && (n & 0x55555555) != 0;
	}

	private static float cos(int n, int N) {
		return (float) Math.cos(n * 2.0 * Math.PI / N);
	}

	private static float sin(int n, int N) {
		return (float) Math.sin(n * 2.0 * Math.PI / N);
	}

	private void dft2(Complex out0, Complex out1, Complex in0, Complex in1) {
		out0.set(in0).add(in1);
		out1.set(in0).sub(in1);
	}

	private void radix2(Complex[] out, Complex[] in, int O, int I, int N, int S, boolean F) {
		if (N == 2) {
			dft2(out[O], out[O + 1], in[I], in[I + S]);
		} else {
			int Q = N / 2;
			dit(out, in, O, I, Q, 2 * S, F);
			dit(out, in, O + Q, I + S, Q, 2 * S, F);
			for (int k0 = O, k1 = O + Q, l1 = 0; k0 < O + Q; ++k0, ++k1, l1 += S) {
				tin1.set(tf[l1]);
				if (!F)
					tin1.conj();
				tin0.set(out[k0]);
				tin1.mul(out[k1]);
				dft2(out[k0], out[k1], tin0, tin1);
			}
		}
	}

	private void fwd3(Complex out0, Complex out1, Complex out2, Complex in0, Complex in1, Complex in2) {
		tmpA.set(in1).add(in2);
		tmpB.set(in1.imag - in2.imag, in2.real - in1.real);
		tmpC.set(tmpA).mul(COS_1_3);
		tmpD.set(tmpB).mul(SIN_1_3);
		out0.set(in0).add(tmpA);
		out1.set(in0).add(tmpC).add(tmpD);
		out2.set(in0).add(tmpC).sub(tmpD);
	}

	private void radix3(Complex[] out, Complex[] in, int O, int I, int N, int S, boolean F) {
		if (N == 3) {
			if (F)
				fwd3(out[O], out[O + 1], out[O + 2],
					in[I], in[I + S], in[I + 2 * S]);
			else
				fwd3(out[O], out[O + 2], out[O + 1],
					in[I], in[I + S], in[I + 2 * S]);
		} else {
			int Q = N / 3;
			dit(out, in, O, I, Q, 3 * S, F);
			dit(out, in, O + Q, I + S, Q, 3 * S, F);
			dit(out, in, O + 2 * Q, I + 2 * S, Q, 3 * S, F);
			for (int k0 = O, k1 = O + Q, k2 = O + 2 * Q, l1 = 0, l2 = 0;
					k0 < O + Q; ++k0, ++k1, ++k2, l1 += S, l2 += 2 * S) {
				tin1.set(tf[l1]);
				tin2.set(tf[l2]);
				if (!F) {
					tin1.conj();
					tin2.conj();
				}
				tin0.set(out[k0]);
				tin1.mul(out[k1]);
				tin2.mul(out[k2]);
				if (F)
					fwd3(out[k0], out[k1], out[k2], tin0, tin1, tin2);
				else
					fwd3(out[k0], out[k2], out[k1], tin0, tin1, tin2);
			}
		}
	}

	private void fwd4(Complex out0, Complex out1, Complex out2, Complex out3,
			Complex in0, Complex in1, Complex in2, Complex in3) {
		tmpA.set(in0).add(in2);
		tmpB.set(in0).sub(in2);
		tmpC.set(in1).add(in3);
		tmpD.set(in1.imag - in3.imag, in3.real - in1.real);
		out0.set(tmpA).add(tmpC);
		out1.set(tmpB).add(tmpD);
		out2.set(tmpA).sub(tmpC);
		out3.set(tmpB).sub(tmpD);
	}

	private void radix4(Complex[] out, Complex[] in, int O, int I, int N, int S, boolean F) {
		if (N == 4) {
			if (F)
				fwd4(out[O], out[O + 1], out[O + 2], out[O + 3],
					in[I], in[I + S], in[I + 2 * S], in[I + 3 * S]);
			else
				fwd4(out[O], out[O + 3], out[O + 2], out[O + 1],
					in[I], in[I + S], in[I + 2 * S], in[I + 3 * S]);
		} else {
			int Q = N / 4;
			radix4(out, in, O, I, Q, 4 * S, F);
			radix4(out, in, O + Q, I + S, Q, 4 * S, F);
			radix4(out, in, O + 2 * Q, I + 2 * S, Q, 4 * S, F);
			radix4(out, in, O + 3 * Q, I + 3 * S, Q, 4 * S, F);
			for (int k0 = O, k1 = O + Q, k2 = O + 2 * Q, k3 = O + 3 * Q, l1 = 0, l2 = 0, l3 = 0;
					k0 < O + Q; ++k0, ++k1, ++k2, ++k3, l1 += S, l2 += 2 * S, l3 += 3 * S) {
				tin1.set(tf[l1]);
				tin2.set(tf[l2]);
				tin3.set(tf[l3]);
				if (!F) {
					tin1.conj();
					tin2.conj();
					tin3.conj();
				}
				tin0.set(out[k0]);
				tin1.mul(out[k1]);
				tin2.mul(out[k2]);
				tin3.mul(out[k3]);
				if (F)
					fwd4(out[k0], out[k1], out[k2], out[k3], tin0, tin1, tin2, tin3);
				else
					fwd4(out[k0], out[k3], out[k2], out[k1], tin0, tin1, tin2, tin3);
			}
		}
	}

	private void dftP(Complex[] out, int O, int Q, int P, boolean F) {
		int L = tf.length;
		float real = tinP[0].real, imag = tinP[0].imag;
		for (int i = 1, j = P - 1; i < j; ++i, --j) {
			tmpA.set(tinP[i]).add(tinP[j]);
			tmpB.set(tinP[i].imag - tinP[j].imag, tinP[j].real - tinP[i].real);
			tinP[i].set(tmpA);
			tinP[j].set(tmpB);
			real += tmpA.real;
			imag += tmpA.imag;
		}
		out[O].set(real, imag);
		for (int k = 1; k <= P / 2; ++k) {
			float evenReal = tinP[0].real, evenImag = tinP[0].imag;
			float oddReal = 0, oddImag = 0;
			int step = L / P * k;
			for (int i = 1, j = P - 1, l = step; i < j; ++i, --j) {
				float cos = tf[l].real, sin = -tf[l].imag;
				evenReal += cos * tinP[i].real;
				evenImag += cos * tinP[i].imag;
				oddReal += sin * tinP[j].real;
				oddImag += sin * tinP[j].imag;
				l += step;
				if (l >= L)
					l -= L;
			}
			out[O + (F ? k : P - k) * Q].set(evenReal + oddReal, evenImag + oddImag);
			out[O + (F ? P - k : k) * Q].set(evenReal - oddReal, evenImag - oddImag);
		}
	}

	private void radixP(Complex[] out, Complex[] in, int O, int I, int N, int S, int P, boolean F) {
		if (N == P) {
			for (int i = 0; i < P; ++i)
				tinP[i].set(in[I + i * S]);
			dftP(out, O, 1, P, F);
		} else {
			int Q = N / P;
			for (int i = 0; i < P; ++i)
				dit(out, in, O + i * Q, I + i * S, Q, P * S, F);
			for (int k0 = O, l1 = 0; k0 < O + Q; ++k0, l1 += S) {
				tinP[0].set(out[k0]);
				for (int i = 1; i < P; ++i) {
					tinP[i].set(tf[i * l1]);
					if (!F)
						tinP[i].conj();
					tinP[i].mul(out[k0 + i * Q]);
				}
				dftP(out, k0, Q, P, F);
			}
		}
	}

	private void dit(Complex[] out, Complex[] in, int O, int I, int N, int S, boolean F) {
		if (N == 1)
			out[O].set(in[I]);
		else if (isPowerOfFour(N))
			radix4(out, in, O, I, N, S, F);
		else if (N % 3 == 0)
			radix3(out, in, O, I, N, S, F);
		else if (N % 2 == 0)
			radix2(out, in, O, I, N, S, F);
		else
			radixP(out, in, O, I, N, S, primeFactor(N), F);
	}

	void forward(Complex[] out, Complex[] in) {
		if (out == in)
			throw new IllegalArgumentException("Input and output must be different arrays");
		if (in.length != tf.length)
			throw new IllegalArgumentException("Input array length (" + in.length
				+ ") must be equal to Transform length (" + tf.length + ")");
		if (out.length != tf.length)
			throw new IllegalArgumentException("Output array length (" + out.length
				+ ") must be equal to Transform length (" + tf.length + ")");
		dit(out, in, 0, 0, tf.length, 1, true);
	}

	@SuppressWarnings("unused")
	void backward(Complex[] out, Complex[] in) {
		if (out == in)
			throw new IllegalArgumentException("Input and output must be different arrays");
		if (in.length != tf.length)
			throw new IllegalArgumentException("Input array length (" + in.length
				+ ") must be equal to Transform length (" + tf.length + ")");
		if (out.length != tf.length)
			throw new IllegalArgumentException("Output array length (" + out.length
				+ ") must be equal to Transform length (" + tf.length + ")");
		dit(out, in, 0, 0, tf.length, 1, false);
	}
}
