
# Robot36 - SSTV Image Decoder

## Audio File

Choose **Audio File** under Audio Source to decode a recording. WAV (8/16/24/32-bit integer or 32/64-bit float), FLAC and MP3 files are supported, mono or stereo at 8–192 kHz. The file plays at normal speed so you can hear it, and decoding uses the file's own sample rate. Stereo files are mixed down unless another channel is selected. When the file ends, the decoder completes the last image and listening resumes with the selected microphone source.

**Audio File (Turbo)** decodes the file as fast as the device allows, without playing it.

Prefer WAV or FLAC: MP3 is lossy and can cause noise, color errors or failed decoding.

## Playback Capture

On Android 10 or later, choose **Playback Capture** under Audio Source to decode audio played by other apps, for example a web SDR in a browser. Android asks for permission each time, and some apps do not allow their audio to be captured. Decoding continues in the background until another audio source is chosen or capture is stopped from its notification.

## Audio Line-Level to Microphone-Level Converter
Decoding SSTV signals is more reliable with a clean input. Using a direct cable connection instead of acoustic coupling avoids echo, distortion, and environmental noise.

Most smartphones use TRRS connectors for headsets. In these connectors, the sleeve and the second ring (next to the sleeve) serve dual roles: depending on the standard, one is the microphone input and the other is ground. The tip and first ring carry the left and right audio channels.

When a TRS plug is inserted into a TRRS jack, the sleeve and second ring are shorted together. This allows regular stereo headphones (without a microphone) to work correctly.

Instead of determining which pin is MIC or GND for each device, galvanic isolation can be used. This avoids compatibility issues, eliminates ground loops, protects against damage, and improves robustness.

Using a line-level output (e.g., from a radio or sound card) as a microphone input introduces several challenges:

* Line-level signals swing around 1 V, while electret microphones produce signals in the millivolt range, so attenuation is needed.
* Electret microphones are biased via the TRRS connector, allowing their internal amplifiers to function. This bias must be blocked to avoid distortion.
* To make the smartphone recognize the input as a microphone, a resistor must be placed between the second ring and sleeve.

To reduce power consumption on the line-out device, a higher impedance can be achieved by inserting a resistor in series with the primary winding of a 1:1 audio transformer. If the source cannot drive high impedance, the primary can be connected directly, and attenuation applied on the secondary side. This increases power consumption and may heat the transformer.

Because the electret mic input is high-impedance and AC-coupled, the transformer’s secondary can resonate if left unterminated. Adding a resistor across the secondary dampens this resonance and flattens the frequency response. A value equal to the transformer’s impedance is typical, but a lower value can be used to both improve damping and provide additional attenuation. The ratio of the series resistor on the primary to the parallel resistor on the secondary determines the overall attenuation.

### Example Values
* Transformer: 1:1 audio transformer, 600 Ω impedance, 140 Ω DC resistance
* Primary side: 2.2 kΩ resistor in series (any value between 1 kΩ and 10 kΩ is fine; a 10 kΩ potentiometer allows adjustment)
* Secondary side: 100 Ω resistor across the winding for damping and attenuation
* DC blocking capacitor: 2.2 µF film capacitor (anything between 1 µF and 100 µF works; avoid values below 1 µF to keep low-frequency SSTV content intact)
* Microphone sensing resistor: 2.2 kΩ between the second ring and sleeve (values near 2 kΩ are fine)

### Schematic
```
 [Line IN] O---[R1]---+||+---+---|C1|---+---O [Ring 2]
                      S||S   |          |
                  T1: S||S  [R2]       [R3]
                      S||S   |          |
[Line GND] O----------+||+---+----------+---O [Sleeve]
```
Explanation of Symbols:

* [R1]: 2.2 kΩ series resistor (primary side attenuation)
* T1: 1:1 audio transformer
* [C1]: 2.2 µF capacitor (DC blocking)
* [R2]: 100 Ω damping resistor (across secondary)
* [R3]: 2.2 kΩ MIC detect resistor (between MIC and GND)
* [Line IN], [Line GND]: input from radio/sound card
* [Ring 2], [Sleeve]: TRRS plug connections to smartphone
