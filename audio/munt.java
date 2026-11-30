package audio;

import javax.sound.midi.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class munt {

    // false = MUNT or silence
    // true  = MUNT, Java synth, or silence
    private static final boolean USE_JAVA_FALLBACK = false;

    private Sequencer sequencer;
    private MidiDevice muntDevice;
    private Receiver muntReceiver;

    private boolean audioEnabled = false;

    private final List<File> playlist = new ArrayList<>();
    private int currentIndex = -1;

    public munt() {

        // Find external MUNT interface
        for (MidiDevice.Info info : MidiSystem.getMidiDeviceInfo()) {

            System.out.println("MIDI device: " + info.getName());

            String name = (info.getName() + " " +
                           info.getDescription()).toLowerCase(Locale.ROOT);

            if (name.contains("mt-32") ||
                name.contains("mt32") ||
                name.contains("mt 32") ||
                name.contains("munt")) {

                MidiDevice device = null;

                try {
                    device = MidiSystem.getMidiDevice(info);

                    if (device.getMaxReceivers() == 0)
                        continue;

                    device.open();

                    muntReceiver = device.getReceiver();
                    muntDevice = device;

                    audioEnabled = true;

                    System.out.println("Connected to: " + info.getName());
                    break;

                } catch (Exception e) {
                    if (device != null)
                        device.close();

                    System.out.println("Could not open: " + info.getName());
                }
            }
        }

        // Optional built-in Java synthesizer
        if (muntReceiver == null && USE_JAVA_FALLBACK) {
            try {
                muntDevice = MidiSystem.getSynthesizer();
                muntDevice.open();
                muntReceiver = muntDevice.getReceiver();

                audioEnabled = true;

                System.out.println("Using Java MIDI synthesizer.");

            } catch (Exception e) {
                if (muntDevice != null)
                    muntDevice.close();

                muntDevice = null;
                muntReceiver = null;
            }
        }

        // No MIDI device available
        if (muntReceiver == null) {
            muntReceiver = new Receiver() {

                @Override
                public void send(MidiMessage message, long timestamp) {
                    // Discard MIDI instructions
                }

                @Override
                public void close() {
                }
            };

            System.out.println("MUNT unavailable. Running silently.");
        }

        // Initialize independent MIDI sequencer
        try {
            sequencer = MidiSystem.getSequencer(false);

            sequencer.open();
            sequencer.getTransmitter().setReceiver(muntReceiver);

        } catch (Exception e) {
            System.out.println("Sequencer unavailable.");
            shutdown();
        }
    }

    public void addFile(File f) {
        playlist.add(f);

        if (!f.exists())
            System.out.println("Missing MIDI file: " + f);
    }

    public void playMidi(int index) {

        if (index < 0 || index >= playlist.size())
            return;

        currentIndex = index;

        if (!audioEnabled || sequencer == null)
            return;

        if (!playlist.get(index).exists())
            return;

        try {
            // Fade out
            for (int vol = 127; ; vol = Math.max(0, vol - 16)) {

                setVolume(vol);

                if (vol == 0)
                    break;

                Thread.sleep(50);
            }

            sequencer.stop();
            sequencer.setSequence(
                MidiSystem.getSequence(playlist.get(currentIndex))
            );

            sequencer.start();

            // Fade in
            for (int vol = 0; ; vol = Math.min(127, vol + 16)) {

                setVolume(vol);

                if (vol == 127)
                    break;

                Thread.sleep(50);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void setVolume(int volume)
            throws InvalidMidiDataException {

        for (int ch = 0; ch < 16; ch++) {
            muntReceiver.send(
                new ShortMessage(
                    ShortMessage.CONTROL_CHANGE,
                    ch,
                    7,
                    volume
                ),
                -1
            );
        }
    }

    public void play() {
        if (!audioEnabled || sequencer == null)
            return;

        if (currentIndex >= 0 && !sequencer.isRunning())
            sequencer.start();
    }

    public void pause() {
        if (sequencer != null && sequencer.isRunning())
            sequencer.stop();
    }

    public void next() {
        if (playlist.isEmpty())
            return;

        playMidi((currentIndex + 1) % playlist.size());
    }

    public void previous() {
        if (playlist.isEmpty())
            return;

        playMidi(
            (currentIndex - 1 + playlist.size()) % playlist.size()
        );
    }

    public void playSoundEffect(
            int channel,
            int note,
            int velocity,
            int durationMs) {

        if (!audioEnabled)
            return;

        new Thread(() -> {
            try {
                muntReceiver.send(
                    new ShortMessage(
                        ShortMessage.NOTE_ON,
                        channel,
                        note,
                        velocity
                    ),
                    -1
                );

                Thread.sleep(durationMs);

                muntReceiver.send(
                    new ShortMessage(
                        ShortMessage.NOTE_OFF,
                        channel,
                        note,
                        0
                    ),
                    -1
                );

            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    public boolean isAudioEnabled() {
        return audioEnabled;
    }

    public void shutdown() {

        audioEnabled = false;

        if (sequencer != null) {
            sequencer.close();
            sequencer = null;
        }

        if (muntReceiver != null)
            muntReceiver.close();

        if (muntDevice != null)
            muntDevice.close();
    }
}
