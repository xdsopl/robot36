
# Robot36 - SSTV Image Decoder

## Audio Sources

Choose where the audio comes from under Audio Settings → Audio Source:

* **Default, Microphone, Camcorder, Voice Recognition, Unprocessed:** live audio from the device's microphone input, for example from a radio through the converter described below.
* **Playback Capture:** audio played by other apps.
* **Audio File** and **Audio File (Turbo):** a recording.

### Playback Capture

On Android 10 or later, Playback Capture decodes audio played by other apps, for example a web SDR in a browser. Android asks for permission every time, and some apps do not allow their audio to be captured. The sample rate, channel and format settings apply as for the microphone.

Decoding continues while other apps are in the foreground. A notification shows that capture is running, as long as notifications are allowed for Robot36. Capture ends when another audio source is chosen, when **Stop audio capture** is tapped in the notification, or when sharing is stopped from Android's controls. Robot36 then returns to the selected microphone source.

### Audio File

Audio File decodes a recording. WAV (8/16/24/32-bit integer or 32/64-bit float), FLAC and MP3 files are supported, mono or stereo at 8–192 kHz. Decoding uses the file's own sample rate. Stereo files are mixed down unless another channel is selected.

The file plays at normal speed so you can hear it, and playback pauses while Robot36 is in the background. **Audio File (Turbo)** decodes as fast as the device allows, without playing the file.

When the file ends, the decoder completes the last image, which is saved if automatic saving is enabled. Robot36 then returns to the selected microphone source. Choosing another audio source stops the file early. Sample rate, channel and format changes made while a file plays take effect once it has ended.

Prefer WAV or FLAC: MP3 is lossy and can cause noise, color errors or failed decoding.

## Lock Mode

Locking a mode keeps the decoder on it and ignores all others. The lock is not saved on purpose: Robot36 always starts in Auto Mode, as a forgotten lock would look like a broken decoder.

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

## Privacy Policy

See the [privacy policy](https://xdsopl.github.io/robot36/privacy.html).
