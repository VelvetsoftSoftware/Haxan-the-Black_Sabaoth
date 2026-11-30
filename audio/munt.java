package audio;

import javax.sound.midi.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class munt {

    public static final int NO_AUDIO = 0;
    public static final int MUNT = 1;
    public static final int BUILTIN = 2;
    public static final int SFX_CHANNEL = 0;

    private int audioMode = NO_AUDIO;

    private Sequencer sequencer;
    private MidiDevice muntDevice;
    private Receiver muntReceiver;
    private Transmitter transmitter;

    private boolean audioEnabled = false;

    private final List<File> playlist = new ArrayList<>();
    private int currentIndex = -1;

    public munt() {
        try {
            sequencer = MidiSystem.getSequencer(false);
            sequencer.open();
            transmitter = sequencer.getTransmitter();
            setAudioMode(MUNT);
        } catch (Exception e) {
            shutdown();
        }
    }

    public synchronized int getAudioMode() {
        return audioMode;
    }

    public synchronized void setAudioMode(int mode) {
        if (sequencer == null || !sequencer.isOpen())
            return;

        if (mode == audioMode && muntReceiver != null)
            return;

        boolean wasPlaying = sequencer.isRunning();
        long position = sequencer.getTickPosition();

        sequencer.stop();
        transmitter.setReceiver(null);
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
                audioEnabled = true;
                audioMode = mode;
            }

        } catch (Exception e) {
            disconnectAudio();
        }

        // No audio device available
        if (muntReceiver == null) {
            muntReceiver = new Receiver() {
                @Override
                public void send(MidiMessage message, long timestamp) {
                }

                @Override
                public void close() {
                }
            };
        }

        transmitter.setReceiver(muntReceiver);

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
        audioEnabled = false;
        audioMode = NO_AUDIO;

        if (muntReceiver != null) {
            // Stop all active notes, including sound effects
            for (int ch = 0; ch < 16; ch++) {
                try {
                    muntReceiver.send(new ShortMessage(ShortMessage.CONTROL_CHANGE, ch, 120, 0), -1);
                } catch (Exception e) {
                }
            }

            muntReceiver.close();
            muntReceiver = null;
        }

        if (muntDevice != null) {
            muntDevice.close();
            muntDevice = null;
        }
    }

    public synchronized void addFile(File f) {
        playlist.add(f);
    }

    public synchronized void playMidi(int index) {
        if (index < 0 || index >= playlist.size())
            return;

        if (sequencer == null)
            return;

        if (!playlist.get(index).exists())
            return;

        try {
            Sequence sequence = MidiSystem.getSequence(playlist.get(index));

            // Fade out
            if (audioEnabled && sequencer.isRunning()) {
                for (int vol = 127; ; vol = Math.max(0, vol - 16)) {
                    setVolume(vol);

                    if (vol == 0)
                        break;

                    Thread.sleep(50);
                }
            }

            sequencer.stop();
            sequencer.setSequence(sequence);
            currentIndex = index;

            if (audioEnabled)
                setVolume(0);

            sequencer.start();

            // Fade in
            if (audioEnabled) {
                for (int vol = 0; ; vol = Math.min(127, vol + 16)) {
                    setVolume(vol);

                    if (vol == 127)
                        break;

                    Thread.sleep(50);
                }
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (Exception e) {
        }
    }

    private void setVolume(int volume)
        throws InvalidMidiDataException {
            if (!audioEnabled || muntReceiver == null)
                return;

            for (int ch = 1; ch < 16; ch++) {
                muntReceiver.send(new ShortMessage(ShortMessage.CONTROL_CHANGE, ch, 7, volume), -1);
            }
    }

    public synchronized void play() {
        if (sequencer == null)
            return;

        if (currentIndex >= 0 && sequencer.getSequence() != null && !sequencer.isRunning())
            sequencer.start();
    }

    public synchronized void pause() {
        if (sequencer != null && sequencer.isRunning())
            sequencer.stop();
    }

    public synchronized void next() {
        if (playlist.isEmpty())
            return;

        playMidi((currentIndex + 1) % playlist.size());
    }

    public synchronized void previous() {
        if (playlist.isEmpty())
            return;

        playMidi(
            currentIndex < 0 ? playlist.size() - 1 :
            (currentIndex - 1 + playlist.size()) % playlist.size()
        );
    }

    public synchronized void playSoundEffect(int channel, int note, int velocity, int durationMs) {
        if (!audioEnabled || muntReceiver == null)
            return;

        Receiver receiver = muntReceiver;

        new Thread(() -> {
            try {
                receiver.send(new ShortMessage(ShortMessage.NOTE_ON, channel, note, velocity), -1);
                Thread.sleep(durationMs);
                receiver.send(new ShortMessage(ShortMessage.NOTE_OFF, channel, note, 0), -1);

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (Exception e) {
            }
        }).start();
    }

    public synchronized boolean isAudioEnabled() {
        return audioEnabled;
    }

    public synchronized void shutdown() {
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
    }
}
