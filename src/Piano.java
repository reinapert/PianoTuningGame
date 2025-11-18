import java.awt.Color;
import java.awt.Graphics;
import java.util.HashMap;
import javax.sound.midi.*;

public class Piano {
    public static final int NUM_KEYS = 17;

    // How far each key is detuned from standard tuning in half-steps
    private double[] pitchBendFactors = new double[NUM_KEYS];
    private Synthesizer pianoSynthesizer;
    private Synthesizer tuningForkSynthesizer;
    private HashMap<Integer, Integer> channelsUsed = new HashMap<>();
    private char[] whiteKeyComputerKeys = new char[] {'A', 'S', 'D', 'F', 'G', 'H', 'J', 'K', 'L', ';'};
    private char[] blackKeyComputerKeys = new char[] {'W', 'E', 'R', 'Y', 'U', 'O', 'P'};

    private int lastPressedKey;
    private int lastPressedChannel;

    private boolean showScoreForLastKey = false;
    private boolean showStats = false;

    public Piano() throws MidiUnavailableException {
        pianoSynthesizer = MidiSystem.getSynthesizer();
        pianoSynthesizer.open();

        Soundbank soundbank = pianoSynthesizer.getDefaultSoundbank();
        Instrument piano = soundbank.getInstruments()[0];

        pianoSynthesizer.loadInstrument(piano);

        tuningForkSynthesizer = MidiSystem.getSynthesizer();
        tuningForkSynthesizer.open();
        tuningForkSynthesizer.loadInstrument(soundbank.getInstruments()[0]); // Tuning fork sound is 14

        // Randomly detune each key slightly
        for (int i = 0; i < NUM_KEYS; i++) {
            pitchBendFactors[i] = ((((int)(Math.random() * 20))/20.0) * 0.2 - 0.1);
        }
    }

    private boolean isWhiteKey(int keyIndex) {
        int mod = keyIndex % 12;
        return mod == 0 || mod == 2 || mod == 4 || mod == 6 || mod == 7 || mod == 9 || mod == 11;
    }

    public void playKey(int keyIndex) {
        int channel = -1;
        for (int i = 0; i < pianoSynthesizer.getChannels().length; i++) {
            if (!channelsUsed.containsKey(i)) {
                channel = i;
                break;
            }
        }

        if (channel < 0) {
            return;
        }

        pianoSynthesizer.getChannels()[channel].setPitchBend((int)(8192 + pitchBendFactors[keyIndex] * 4096));
        pianoSynthesizer.getChannels()[channel].noteOn(53 + keyIndex, 100);
        channelsUsed.put(channel, keyIndex);
        lastPressedKey = keyIndex;
        lastPressedChannel = channel;
    }

    public void releaseKey(int keyIndex) {
        if (!channelsUsed.containsValue(keyIndex)) {
            return;
        }
        int channel = channelsUsed.entrySet().stream()
                .filter(entry -> entry.getValue() == keyIndex)
                .map(entry -> entry.getKey())
                .findFirst()
                .orElse(-1);

        if (channel < 0) {
            return;
        }

        pianoSynthesizer.getChannels()[channel].allNotesOff();
        channelsUsed.remove(channel);
    }

    public void tuneLastPressedKey(double adjustment) {
        pitchBendFactors[lastPressedKey] += adjustment;
        pianoSynthesizer.getChannels()[lastPressedChannel]
                .setPitchBend((int)(8192 + pitchBendFactors[lastPressedKey] * 4096));
    }

    public void playTuningFork() {
        MidiChannel channel = tuningForkSynthesizer.getChannels()[0];
        channel.programChange(4); // Set to tuning fork sound
        channel.noteOn(69, 100); // A4
    }

    public void releaseTuningFork() {
        MidiChannel channel = tuningForkSynthesizer.getChannels()[0];
        channel.allNotesOff();
    }

    private void drawHorizontallyCenteredRect(Graphics g, int xCenter, int y, int width, int height) {
        g.fillRect(xCenter - width / 2, y, width, height);
    }

    public void setShowScoreForLastKey(boolean show) {
        this.showScoreForLastKey = show;
    }

    public void setShowStats(boolean show) {
        this.showStats = show;
    }

    private double calcTuningStandardDeviation() {
        double sum = 0.0;
        double mean = 0.0;
        double standardDeviation = 0.0;
        int n = pitchBendFactors.length;

        for (double num : pitchBendFactors) {
            sum += num;
        }
        mean = (sum / n) * 100;

        for (double num : pitchBendFactors) {
            standardDeviation += Math.pow(num - mean, 2);
        }
        return Math.sqrt(standardDeviation / n);
    }

    private double calcTuningAverage() {
        double sum = 0.0;
        int n = pitchBendFactors.length;

        for (double num : pitchBendFactors) {
            sum += num;
        }
        return (sum / n) * 100;
    }

    public void drawKeyboard(Graphics g, int width, int height) {
        int numWhiteKeys = 10;
        int whiteKeyWidth = width / numWhiteKeys;
        int blackKeyWidth = whiteKeyWidth / 2;
        int blackKeyHeight = (int)(height * 0.6);

        double x = 0;
        for (int keyIndex = 0; keyIndex < NUM_KEYS; keyIndex++) {
            if (isWhiteKey(keyIndex)) {
                if (this.channelsUsed.containsValue(keyIndex)) {
                    g.setColor(java.awt.Color.LIGHT_GRAY);
                } else {
                    g.setColor(java.awt.Color.WHITE);
                }
                g.fillRect((int)(x * whiteKeyWidth), 0, whiteKeyWidth, height);
                g.setColor(java.awt.Color.BLACK);
                g.drawRect((int)(x * whiteKeyWidth), 0, whiteKeyWidth, height);
                g.drawString("" + whiteKeyComputerKeys[(int)x], (int)(x * whiteKeyWidth) + whiteKeyWidth/2, height - 10);

                x++;
            }
        }

        x = 0;
        int blackKeyCount = 0;
        for (int keyIndex = 0; keyIndex < NUM_KEYS; keyIndex++) {
            if (!isWhiteKey(keyIndex)) {
                if (this.channelsUsed.containsValue(keyIndex)) {
                    g.setColor(java.awt.Color.DARK_GRAY);
                } else {
                    g.setColor(java.awt.Color.BLACK);
                }

                drawHorizontallyCenteredRect(g, (int)(x * whiteKeyWidth), 0, blackKeyWidth, blackKeyHeight);
                g.setColor(Color.WHITE);
                g.drawString("" + blackKeyComputerKeys[blackKeyCount], (int)(x * whiteKeyWidth), blackKeyHeight - 10);
                blackKeyCount++;
            }
            else {
                x++;
            }
        }

        String scoreForLastKeyText = "Press 'Z' to show how far off the last pressed key is in cents: ";
        if (showScoreForLastKey) {
            scoreForLastKeyText += String.format("%.2f cents", pitchBendFactors[lastPressedKey] * 100);
        }
        g.setColor(Color.BLACK);
        g.drawString(scoreForLastKeyText, 10, height + 15);

        String statsText = "Press 'X' to toggle statistics display (average and standard deviation of detuning): ";
        if (showStats) {
            double average = calcTuningAverage();
            double stddev = calcTuningStandardDeviation();
            statsText += String.format(" Avg = %.2f cents, Std Dev = %.2f cents", average, stddev);
        }

        g.drawString(statsText, 10, height + 30);
        g.drawString("Press 'Space' to play the reference pitch (A4)", 10, height + 45);
        g.drawString("Press left arrow to flatten or right arrow to sharpen the last pressed note", 10, height + 60);
    }
}
