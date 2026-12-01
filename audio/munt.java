package audio;

import javax.sound.midi.*;
import java.io.File;
import java.util.List;
import java.util.Locale;
import java.util.Arrays;
import java.util.concurrent.*;
import java.util.function.IntSupplier;
import javax.sound.sampled.*;

public class munt {
    public static final int NO_AUDIO = 0;
    public static final int MUNT = 1;
    public static final int BUILTIN = 2;
    public static final int SFX_CHANNEL = 7;
    public static final int DEATH_CHANNEL = 6;
    private static final int DEATH_VOLUME = 90;
    private int deathGeneration = 0;

    private static boolean isSFXChannel(int channel) {
        return channel == SFX_CHANNEL || channel == DEATH_CHANNEL;
    }

    private volatile int audioMode = NO_AUDIO;
    private volatile boolean audioEnabled = false;

    private Sequencer sequencer;
    private MidiDevice muntDevice;
    private volatile Receiver muntReceiver;
    private Transmitter transmitter;

    private final List<File> playlist = new CopyOnWriteArrayList<>();
    private int currentIndex = -1;

    private volatile int musicVolume = 25;
    private volatile int sfxVolume = 100;

    private int sfxInstrument = -1;

    private final int[] noteGeneration = new int[128];
    private final int[] channelVolume = new int[16];
	
	public static final int[][] THUNDER_ENVELOPE = {
		// Time (ms), Velocity
		{0,       0},
		{5,     100},
		{40,     85},
		{150,    65},
		{400,    45},
		{700,    25},

		{850,    20},
		{855,    95},
		{900,    80},
		{1100,   55},
		{1400,   35},
		{1800,   20},

		{2100,   15},
		{2110,   55},
		{2300,   35},
		{2600,   20},

		{2900,   15},
		{2905,   75},
		{3000,   60},
		{3400,   35},
		{4000,   15},
		{4500,    5},
		{5000,    0}
	};
	
	public static final byte[] WIND_VELOCITY = {
		0, 5, 10, 15, 20, 30,
		40, 50, 45, 35, 20,
		25, 40, 60, 50, 35,
		20, 15, 10, 5, 0
	};

    private final ScheduledExecutorService audioThread =
        Executors.newSingleThreadScheduledExecutor(r -> {
            Thread thread = new Thread(r, "Audio");
            thread.setDaemon(true);
            return thread;
        });

    private final Receiver musicReceiver = new Receiver() {
        @Override
        public synchronized void send(MidiMessage message, long timestamp) {
            Receiver receiver = muntReceiver;
            if (receiver == null)
                return;

            try {
                if (message instanceof ShortMessage) {
                    ShortMessage msg = (ShortMessage) message;
                    int channel = msg.getChannel();
                    int command = msg.getCommand();
                    if (msg.getStatus() < 0xF0) {
                        // Reserve the melodic SFX channel
                        if (isSFXChannel(channel))
                            return;
						if (musicVolume == 0 && command == ShortMessage.NOTE_ON && msg.getData2() > 0)
							return;
                        // Preserve original instrument volume
                        if (command == ShortMessage.CONTROL_CHANGE &&
                            msg.getData1() == 7) {
                            channelVolume[channel] = msg.getData2();
                            int volume = channelVolume[channel] * musicVolume / 100;
                            receiver.send(new ShortMessage(ShortMessage.CONTROL_CHANGE,channel, 7, volume), timestamp);

                            return;
                        }

                        // Restore scaled volume after controller reset
                        if (command == ShortMessage.CONTROL_CHANGE &&
                            msg.getData1() == 121) {
                            receiver.send(message, timestamp);
                            receiver.send(new ShortMessage(ShortMessage.CONTROL_CHANGE,channel, 7,channelVolume[channel] * musicVolume / 100), timestamp);

                            return;
                        }
                    }
                }

                receiver.send(message, timestamp);

            } catch (Exception e) {
            }
        }

        @Override
        public void close() {
        }
    };

    public munt() {
        Arrays.fill(channelVolume, 100);
        try {
            sequencer = MidiSystem.getSequencer(false);
            sequencer.open();

            transmitter = sequencer.getTransmitter();
            transmitter.setReceiver(musicReceiver);

            setAudioMode(MUNT);

        } catch (Exception e) {
            shutdown();
        }
    }

    private void submitAudio(Runnable task) {
        if (audioThread.isShutdown())
            return;

        try {
            audioThread.execute(task);
        } catch (RejectedExecutionException e) {
        }
    }

    public int getAudioMode() {
        return audioMode;
    }

    public void setAudioMode(int mode) {
        if (audioThread.isShutdown())
            return;

        try {
            audioThread.submit(() -> changeAudioMode(mode)).get();

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (Exception e) {
        }
    }

    private void changeAudioMode(int mode) {
        if (sequencer == null || !sequencer.isOpen())
            return;

        if (mode == audioMode)
            return;

        boolean wasPlaying = sequencer.isRunning();
        long position = sequencer.getTickPosition();

        sequencer.stop();
        disconnectAudio();

        try {
            switch (mode) {
                case MUNT:
                    connectMunt();
                    break;

                case BUILTIN:
                    muntDevice = MidiSystem.getSynthesizer();
                    muntDevice.open();
                    muntReceiver = muntDevice.getReceiver();
                    break;

                case NO_AUDIO:
                    break;
            }

            if (muntReceiver != null) {
                audioMode = mode;
                audioEnabled = true;

                applyMusicVolume();
                applySFXVolume();
                applySFXInstrument();
            }

        } catch (Exception e) {
            disconnectAudio();
        }

        if (sequencer.getSequence() != null) {
            sequencer.setTickPosition(position);

            if (wasPlaying)
                sequencer.start();
        }
    }

    private void connectMunt() {
        for (MidiDevice.Info info : MidiSystem.getMidiDeviceInfo()) {
            String name = (info.getName() + " " + info.getDescription()).toLowerCase(Locale.ROOT);
            if (name.contains("mt-32") || name.contains("mt32") || name.contains("mt 32") || name.contains("munt")) {
                MidiDevice device = null;

                try {
                    device = MidiSystem.getMidiDevice(info);

                    if (device.getMaxReceivers() == 0)
                        continue;

                    device.open();

                    muntReceiver = device.getReceiver();
                    muntDevice = device;

                    return;

                } catch (Exception e) {
                    if (device != null)
                        device.close();
                }
            }
        }
    }

    private void disconnectAudio() {
        lastText = null;
        if (textScroll != null)
            textScroll.cancel(false);
        audioEnabled = false;
        audioMode = NO_AUDIO;

        effectGeneration++;
        deathGeneration++;
        // Invalidate pending sound effects
        for (int i = 0; i < noteGeneration.length; i++)
            noteGeneration[i]++;

        synchronized (musicReceiver) {
            if (muntReceiver != null) {
                for (int ch = 0; ch < 16; ch++) {
                    sendMessage(ShortMessage.CONTROL_CHANGE, ch, 120, 0);
                    sendMessage(ShortMessage.CONTROL_CHANGE, ch, 123, 0);
                }

                muntReceiver.close();
                muntReceiver = null;
            }
        }

        if (muntDevice != null) {
            muntDevice.close();
            muntDevice = null;
        }
    }

    private void sendMessage(int command, int channel, int data1, int data2) {
        if (muntReceiver == null)
            return;

        try {
            muntReceiver.send(new ShortMessage(command, channel, data1, data2), -1);

        } catch (Exception e) {
        }
    }

    public void addFile(File f) {
        playlist.add(f);
    }

    public void playMidi(int index) {
        submitAudio(() -> loadMidi(index));
    }

    private void loadMidi(int index) {
        if (index < 0 || index >= playlist.size())
            return;

        if (sequencer == null)
            return;

        if (!playlist.get(index).exists())
            return;

        try {
            Sequence sequence = MidiSystem.getSequence(playlist.get(index));

            sequencer.stop();

            // Stop previous music without stopping SFX
            for (int ch = 0; ch < 16; ch++) {
                if (isSFXChannel(ch))
                    continue;
                sendMessage(ShortMessage.CONTROL_CHANGE, ch, 120, 0);
                sendMessage(ShortMessage.CONTROL_CHANGE, ch, 123, 0);
            }

            synchronized (musicReceiver) {
                Arrays.fill(channelVolume, 100);
            }
            sequencer.setSequence(sequence);
            sequencer.setTickPosition(0);
            currentIndex = index;
            applyMusicVolume();
            sequencer.start();

        } catch (Exception e) {
        }
    }

    private void applyMusicVolume() {
        synchronized (musicReceiver) {
            for (int ch = 0; ch < 16; ch++) {
                if (isSFXChannel(ch))
                    continue;
                int volume = channelVolume[ch] * musicVolume / 100;

                sendMessage(ShortMessage.CONTROL_CHANGE, ch, 7, volume);
            }
        }
    }

    public void setMusicVolume(int volume) {
		musicVolume = Math.max(0, Math.min(100, volume));

		submitAudio(() -> {
			applyMusicVolume();

			if (musicVolume == 0) {
				for (int ch = 0; ch < 16; ch++) {
                if (isSFXChannel(ch))
                    continue;
					sendMessage(ShortMessage.CONTROL_CHANGE, ch, 120, 0);
					sendMessage(ShortMessage.CONTROL_CHANGE, ch, 123, 0);
				}
			}
		});
	}

    public int getMusicVolume() {
        return musicVolume;
    }

    private void applySFXVolume() {
        int volume = 127 * sfxVolume / 100;

        sendMessage(ShortMessage.CONTROL_CHANGE, SFX_CHANNEL, 7, volume);
        sendMessage(ShortMessage.CONTROL_CHANGE, DEATH_CHANNEL, 7, DEATH_VOLUME * sfxVolume / 100);
    }

    public void setSFXVolume(int volume) {
        sfxVolume = Math.max(0, Math.min(100, volume));

        submitAudio(() -> applySFXVolume());
    }

    public int getSFXVolume() {
        return sfxVolume;
    }

    private final ExecutorService noiseThread = Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(r, "PCM-Audio");
        thread.setDaemon(true);
        return thread;
    });
	
	public void play(byte[] envelope, int duration, int velocity) {
		if (!audioEnabled)
			return;

		if (envelope == null || envelope.length < 2 ||
			duration <= 0 || velocity <= 0)
			return;

		int volume = Math.min(100, velocity);

		noiseThread.execute(() -> {
			playNoise(envelope, duration, volume);
		});
	}

	public void play(int[][] envelope, int duration, int velocity) {
		if (envelope == null || envelope.length < 2 || duration <= 0)
			return;

		byte[] velocities = new byte[duration + 1];
		int index = 0;

		for (int i = 0; i <= duration; i++) {
			while (index < envelope.length - 2 &&
				   i >= envelope[index + 1][0]) {
				index++;
			}

			int start = envelope[index][0];
			int end = envelope[index + 1][0];
			int a = envelope[index][1];
			int b = envelope[index + 1][1];
			int position = Math.max(0, Math.min(end - start, i - start));
			int amplitude = a + (b - a) * position / (end - start);

			velocities[i] = (byte)Math.max(0, Math.min(100, amplitude));
		}
		play(velocities, duration, velocity);
	}

	private void playNoise(byte[] envelope, int duration, int velocity) {
		int totalSamples = (int)((long)SAMPLE_RATE * duration / 1000);

		if (totalSamples < 2)
			return;

		AudioFormat format = new AudioFormat(
			SAMPLE_RATE, 16, 1, true, false
		);

		byte[] buffer = new byte[2048];

		try (SourceDataLine line = AudioSystem.getSourceDataLine(format)) {
			line.open(format, 4096);
			line.start();

			int bufferIndex = 0;

			for (int i = 0; i < totalSamples; i++) {
				if (!audioEnabled || Thread.currentThread().isInterrupted())
					return;

				int position = (int)(
					(long)i * (envelope.length - 1)
					* 256 / (totalSamples - 1)
				);

				int index = position >> 8;
				int fraction = position & 0xFF;

				int a = envelope[index] & 0xFF;

				int b = envelope[
					Math.min(index + 1, envelope.length - 1)
				] & 0xFF;

				int amplitude = (
					a * (256 - fraction) +
					b * fraction
				) >> 8;

				int sample = BROWN_NOISE[i % BROWN_NOISE.length];

				sample = sample * amplitude / 100;
				sample = sample * velocity / 100;
				sample = sample * sfxVolume / 100;

				sample = Math.max(-32768, Math.min(32767, sample));

				buffer[bufferIndex++] = (byte)(sample & 0xFF);
				buffer[bufferIndex++] = (byte)((sample >> 8) & 0xFF);

				if (bufferIndex == buffer.length) {
					line.write(buffer, 0, bufferIndex);
					bufferIndex = 0;
				}
			}

			if (bufferIndex > 0)
				line.write(buffer, 0, bufferIndex);

			line.drain();

		} catch (Exception e) {
		}
	}

    public void play() {
        submitAudio(() -> {
            if (sequencer != null && sequencer.getSequence() != null && !sequencer.isRunning())
                sequencer.start();
        });
    }

    public void pause() {
        submitAudio(() -> {
            if (sequencer != null && sequencer.isRunning())
                sequencer.stop();
        });
    }

    public void next() {
        submitAudio(() -> {
            if (playlist.isEmpty())
                return;

            loadMidi((currentIndex + 1) % playlist.size());
        });
    }

    public void previous() {
        submitAudio(() -> {
            if (playlist.isEmpty())
                return;

            loadMidi(
                currentIndex < 0 ? playlist.size() - 1 :
                (currentIndex - 1 + playlist.size()) % playlist.size()
            );
        });
    }

    public void playSoundEffect(int note, int velocity, int durationMs) {
        if (!audioEnabled)
            return;

        if (note < 0 || note > 127)
            return;

        if (velocity < 0 || velocity > 127 || durationMs < 0)
            return;

        submitAudio(() -> {
            if (!audioEnabled || muntReceiver == null)
                return;

            effectGeneration++;
            int generation = ++noteGeneration[note];

            if (noteGeneration[note] > 1)
                sendMessage(ShortMessage.NOTE_OFF, SFX_CHANNEL, note, 0);
            sendMessage(ShortMessage.NOTE_ON, SFX_CHANNEL, note, velocity);

            audioThread.schedule(() -> {
                if (noteGeneration[note] != generation)
                    return;

                sendMessage(ShortMessage.NOTE_OFF, SFX_CHANNEL, note, 0);

            }, durationMs, TimeUnit.MILLISECONDS);
        });
    }

    private void applySFXInstrument() {
        if (sfxInstrument < 0)
            return;
		
        sendMessage(ShortMessage.PROGRAM_CHANGE, SFX_CHANNEL, sfxInstrument, 0);
		sendMessage(ShortMessage.CONTROL_CHANGE, SFX_CHANNEL, 10, 64);
    }

    public void setSFXInstrument(int instrument) {
        if (instrument < 0 || instrument > 127)
            return;

        submitAudio(() -> {
            sfxInstrument = instrument;
            applySFXInstrument();
        });
    }

    public boolean isAudioEnabled() {
        return audioEnabled;
    }

    public void shutdown() {
		noiseThread.shutdownNow();
        if (audioThread.isShutdown())
            return;

        try {
            audioThread.submit(() -> {
                if (sequencer != null)
                    sequencer.stop();

                if (transmitter != null) {
                    transmitter.close();
                    transmitter = null;
                }

                disconnectAudio();

                if (sequencer != null) {
                    sequencer.close();
                    sequencer = null;
                }

            }).get();

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (Exception e) {
        } finally {
            audioThread.shutdownNow();
        }
    }
	
	private static final int SAMPLE_RATE = 22050;

	private static final short[] BROWN_NOISE = new short[SAMPLE_RATE * 10];

	public static void initBrownNoise(IntSupplier rng) {
		int deep = 0;
		int middle = 0;
		int high = 0;

		for (int i = 0; i < BROWN_NOISE.length; i++) {
			int white = rng.getAsInt() - 128;

			// Deep rumble
			deep += white - deep / 128;

			// Rolling thunder
			middle += white - middle / 16;

			// Higher frequency texture
			high += white - high / 4;

			// Mix frequency components
			int sample = deep * 14 +
						 middle * 8 +
						 high * 3;

			if (sample > 32767)
				sample = 32767;

			if (sample < -32768)
				sample = -32768;

			BROWN_NOISE[i] = (short)sample;
		}
	}
	
	public void setSFXPitch(int pitch) {
		pitch = Math.max(0, Math.min(16383, pitch));

		int value = pitch;

		submitAudio(() -> {
			sendMessage(
				ShortMessage.PITCH_BEND,
				SFX_CHANNEL,
				value & 0x7F,
				(value >> 7) & 0x7F
			);
		});
	}

    private ScheduledFuture<?> textScroll;
    private String lastText;
    private int lastTextDelay;

    public void sendText(String text) {
        sendText(text, 250);
    }

    public void sendText(String text, int speed) {
        if (text == null)
            return;

        int delay = Math.max(50, speed);

        submitAudio(() -> {
            if (audioMode != MUNT || muntReceiver == null)
                return;

            if (text.equals(lastText) && delay == lastTextDelay)
                return;

            lastText = text;
            lastTextDelay = delay;

            if (textScroll != null)
                textScroll.cancel(false);

            if (text.length() <= 20) {
                writeText(text);
                return;
            }

            final String marquee = text + "     ";
            final String display = marquee + marquee.substring(0, 20);
            final int[] position = {0};
            writeText(display.substring(0, 20));

            textScroll = audioThread.scheduleWithFixedDelay(() -> {
                if (audioMode != MUNT || muntReceiver == null) {
                    textScroll.cancel(false);
                    return;
                }

                position[0] = (position[0] + 1) % marquee.length();
                writeText(display.substring(position[0], position[0] + 20));

            }, delay, delay, TimeUnit.MILLISECONDS);
        });
    }

    // MT-32 LCD: Roland DT1, display address 20 00 00
    private void writeText(String text) {
        byte[] data = new byte[30];
        data[0] = (byte)0xF0;
        data[1] = 0x41;
        data[2] = 0x10;
        data[3] = 0x16;
        data[4] = 0x12;
        data[5] = 0x20;
        int sum = 0x20;

        for (int i = 0; i < 20; i++) {
            char c = i < text.length() ? text.charAt(i) : ' ';
            data[8 + i] = (byte)(c >= 32 && c <= 126 ? c : '?');
            sum += data[8 + i];
        }

        data[28] = (byte)((128 - (sum & 127)) & 127);
        data[29] = (byte)0xF7;

        try {
            SysexMessage message = new SysexMessage();
            message.setMessage(data, data.length);
            muntReceiver.send(message, -1);
        } catch (Exception e) {
        }
    }

    public void setSFXModulation(int value) {
        int amount = Math.max(0, Math.min(127, value));
        submitAudio(() -> sendMessage(ShortMessage.CONTROL_CHANGE, SFX_CHANNEL, 1, amount));
    }

    public void setSFXExpression(int value) {
        int amount = Math.max(0, Math.min(127, value));
        submitAudio(() -> sendMessage(ShortMessage.CONTROL_CHANGE, SFX_CHANNEL, 11, amount));
    }

    // One melodic effect at a time: pitch bend affects the entire part.
    private int effectGeneration = 0;

    private void effectPitch(int pitch) {
        sendMessage(ShortMessage.PITCH_BEND, SFX_CHANNEL, pitch & 127, (pitch >> 7) & 127);
    }

    private void effectStep(int generation, int delay, Runnable action) {
        audioThread.schedule(() -> {
            if (audioEnabled && generation == effectGeneration)
                action.run();
        }, delay, TimeUnit.MILLISECONDS);
    }

    private void playEffect(boolean scream) {
        submitAudio(() -> {
            if (!audioEnabled)
                return;

            int generation = ++effectGeneration;
            for (int i = 0; i < noteGeneration.length; i++)
                noteGeneration[i]++;

            sendMessage(ShortMessage.CONTROL_CHANGE, SFX_CHANNEL, 120, 0);
            sendMessage(ShortMessage.CONTROL_CHANGE, SFX_CHANNEL, 123, 0);
            sendMessage(ShortMessage.CONTROL_CHANGE, SFX_CHANNEL, 11, 127);
            sendMessage(ShortMessage.CONTROL_CHANGE, SFX_CHANNEL, 1, 0);
            applySFXVolume();

            // Experimental factory patches; GM fallback uses its own map.
            int instrument = audioMode == MUNT ? (scream ? 24 : 117) : (scream ? 81 : 127);
            int note = scream ? 76 : 48;
            sendMessage(ShortMessage.PROGRAM_CHANGE, SFX_CHANNEL, instrument, 0);
			sendMessage(ShortMessage.CONTROL_CHANGE, SFX_CHANNEL, 10, 64);
			effectPitch(scream ? 10000 : 8192);
			sendMessage(ShortMessage.NOTE_ON, SFX_CHANNEL, note, 115);

            if (scream) {
                effectStep(generation, 70, () -> effectPitch(15000));
                effectStep(generation, 180, () -> effectPitch(11000));
                effectStep(generation, 300, () -> effectPitch(14500));
                effectStep(generation, 450, () -> effectPitch(4000));
            } else {
                effectStep(generation, 25, () -> effectPitch(2000));
            }

            effectStep(generation, scream ? 650 : 180, () -> {
                sendMessage(ShortMessage.NOTE_OFF, SFX_CHANNEL, note, 0);
            });
            effectStep(generation, scream ? 1000 : 500, () -> {
                effectPitch(8192);
                applySFXInstrument();
            });
        });
    }
	
	public void playMagic() {
		submitAudio(() -> {
			if (!audioEnabled)
				return;

			int generation = ++effectGeneration;

			sendMessage(ShortMessage.CONTROL_CHANGE, SFX_CHANNEL, 120, 0);
			sendMessage(ShortMessage.CONTROL_CHANGE, SFX_CHANNEL, 123, 0);

			int instrument = audioMode == MUNT ? 0 : 81;
			int note = 84;

			sendMessage(ShortMessage.PROGRAM_CHANGE, SFX_CHANNEL, instrument, 0);
			sendMessage(ShortMessage.CONTROL_CHANGE, SFX_CHANNEL, 10, 64);
			sendMessage(ShortMessage.CONTROL_CHANGE, SFX_CHANNEL, 11, 100);
			sendMessage(ShortMessage.CONTROL_CHANGE, SFX_CHANNEL, 1, 0);

			applySFXVolume();
			effectPitch(15000);

			sendMessage(ShortMessage.NOTE_ON, SFX_CHANNEL, note, 90);

			effectStep(generation, 20, () -> effectPitch(12000));
			effectStep(generation, 40, () -> effectPitch(8000));
			effectStep(generation, 60, () -> effectPitch(4000));
			effectStep(generation, 90, () -> effectPitch(0));

			effectStep(generation, 110, () -> {
				sendMessage(ShortMessage.NOTE_OFF, SFX_CHANNEL, note, 0);
				effectPitch(8192);
			});
		});
	}

    private void deathPitch(int pitch) {
        sendMessage(ShortMessage.PITCH_BEND, DEATH_CHANNEL, pitch & 127, (pitch >> 7) & 127);
    }

    private void deathStep(int generation, int delay, Runnable action) {
        audioThread.schedule(() -> {
            if (audioEnabled && generation == deathGeneration) action.run();
        }, delay, TimeUnit.MILLISECONDS);
    }

    public void playScream() {
        submitAudio(() -> {
            if (!audioEnabled || sfxVolume == 0 || muntReceiver == null) return;
            int generation = ++deathGeneration;
            int note = 67;
            int instrument = audioMode == MUNT ? 39 : 85;
            sendMessage(ShortMessage.CONTROL_CHANGE, DEATH_CHANNEL, 120, 0);
            sendMessage(ShortMessage.CONTROL_CHANGE, DEATH_CHANNEL, 123, 0);
            sendMessage(ShortMessage.PROGRAM_CHANGE, DEATH_CHANNEL, instrument, 0);
            sendMessage(ShortMessage.CONTROL_CHANGE, DEATH_CHANNEL, 7, DEATH_VOLUME * sfxVolume / 100);
            sendMessage(ShortMessage.CONTROL_CHANGE, DEATH_CHANNEL, 10, 64);
            sendMessage(ShortMessage.CONTROL_CHANGE, DEATH_CHANNEL, 11, 127);
            sendMessage(ShortMessage.CONTROL_CHANGE, DEATH_CHANNEL, 1, 0);
            sendMessage(ShortMessage.CONTROL_CHANGE, DEATH_CHANNEL, 64, 0);
            deathPitch(10000);
            sendMessage(ShortMessage.NOTE_ON, DEATH_CHANNEL, note, 100);
            deathStep(generation, 45, () -> deathPitch(13000));
            deathStep(generation, 90, () -> deathPitch(10000));
            deathStep(generation, 150, () -> deathPitch(6500));
            deathStep(generation, 220, () -> deathPitch(2500));
            deathStep(generation, 300, () -> sendMessage(ShortMessage.NOTE_OFF, DEATH_CHANNEL, note, 0));
            deathStep(generation, 450, () -> deathPitch(8192));
        });
    }
}
