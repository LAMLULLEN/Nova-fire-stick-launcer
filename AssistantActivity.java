package nl.nova.launcher;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.regex.Pattern;

/**
 * NOVA-assistent. Echt werkend: typen, spraakherkenning (als het apparaat die heeft), voorlezen,
 * apps openen, tijd, datum, moppen. Nog NIET aanwezig: een AI-taalmodel/zoekdienst (zie handleiding).
 */
public class AssistantActivity extends Activity {
    private static final String[] JOKES = {
            "Waarom kunnen geesten zo slecht liegen? Omdat je er dwars doorheen kijkt.",
            "Wat zegt een nul tegen een acht? Mooie riem!",
            "Waarom nemen programmeurs een ladder mee? Voor de hogere programmeertalen.",
            "Wat is een vogel zonder vleugels? Een ei... of gewoon een heel stille vogel.",
            "Hoe heet een slapende stier? Een bulldozer."
    };

    private Prefs prefs;
    private Handler handler = new Handler(Looper.getMainLooper());
    private OrbView orb;
    private TextView status;
    private LinearLayout chat;
    private ScrollView chatScroll;
    private EditText input;
    private GlassButton mic;
    private SpeechRecognizer recognizer;
    private TextToSpeech tts;
    private boolean ttsReady;
    private final Random rnd = new Random();

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = new Prefs(this);
        final int glass = prefs.glass();
        FrameLayout root = new FrameLayout(this);
        View bg = new View(this);
        bg.setBackground(Backgrounds.make(this, prefs.background()));
        root.addView(bg, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout main = new LinearLayout(this);
        main.setOrientation(LinearLayout.HORIZONTAL);
        int pad = Util.dp(this, 40);
        main.setPadding(pad, pad, pad, pad);
        root.addView(main, new FrameLayout.LayoutParams(-1, -1));

        // Links: orb, status en suggestiekaarten
        LinearLayout left = new LinearLayout(this);
        left.setOrientation(LinearLayout.VERTICAL);
        left.setGravity(Gravity.CENTER_HORIZONTAL);
        orb = new OrbView(this);
        left.addView(orb, new LinearLayout.LayoutParams(Util.dp(this, 300), Util.dp(this, 300)));
        status = new TextView(this);
        status.setTextColor(0xFFFFFFFF);
        status.setTextSize(20);
        status.setText("NOVA");
        left.addView(status);
        String[] suggestions = {"Open Netflix", "Hoe laat is het?", "Vertel een mop"};
        for (final String s : suggestions) {
            GlassButton card = new GlassButton(this, s, glass);
            card.setTextSize(16);
            card.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { handle(s); }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(Util.dp(this, 300), -2);
            lp.topMargin = Util.dp(this, 12);
            left.addView(card, lp);
        }
        main.addView(left, new LinearLayout.LayoutParams(Util.dp(this, 340), -1));

        // Rechts: glazen gesprekspaneel
        LinearLayout right = new LinearLayout(this);
        right.setOrientation(LinearLayout.VERTICAL);
        right.setBackground(new GlassDrawable(Util.dp(this, 32), getResources().getDisplayMetrics().density, Math.max(8, glass - 5)));
        int ip = Util.dp(this, 28);
        right.setPadding(ip, ip, ip, ip);

        chatScroll = new ScrollView(this);
        chatScroll.setVerticalScrollBarEnabled(false);
        chat = new LinearLayout(this);
        chat.setOrientation(LinearLayout.VERTICAL);
        chatScroll.addView(chat, new ScrollView.LayoutParams(-1, -2));
        right.addView(chatScroll, new LinearLayout.LayoutParams(-1, 0, 1f));

        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        input = new EditText(this);
        input.setHint("Typ een bericht...");
        input.setHintTextColor(0x88FFFFFF);
        input.setTextColor(0xFFFFFFFF);
        input.setTextSize(20);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setImeOptions(EditorInfo.IME_ACTION_SEND);
        input.setBackground(new GlassDrawable(Util.dp(this, 26), getResources().getDisplayMetrics().density, glass));
        int h = Util.dp(this, 24), v = Util.dp(this, 14);
        input.setPadding(h, v, h, v);
        input.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override public boolean onEditorAction(TextView t, int action, android.view.KeyEvent e) {
                sendTyped();
                return true;
            }
        });
        bar.addView(input, new LinearLayout.LayoutParams(0, -2, 1f));
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-2, -2);
        bp.leftMargin = Util.dp(this, 12);
        GlassButton send = new GlassButton(this, "Verstuur", glass);
        send.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) { sendTyped(); }
        });
        mic = new GlassButton(this, "Spreek", glass);
        mic.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) { startListening(); }
        });
        bar.addView(send, bp);
        bar.addView(mic, bp);
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(-1, -2);
        barLp.topMargin = Util.dp(this, 16);
        right.addView(bar, barLp);
        LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(0, -1, 1f);
        rp.leftMargin = Util.dp(this, 32);
        main.addView(right, rp);
        setContentView(root);

        tts = new TextToSpeech(this, new TextToSpeech.OnInitListener() {
            @Override public void onInit(int st) {
                if (st != TextToSpeech.SUCCESS) return;
                int r = tts.setLanguage(Locale.forLanguageTag(prefs.lang()));
                ttsReady = r >= TextToSpeech.LANG_AVAILABLE;
                tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                    @Override public void onStart(String id) { setState(OrbView.SPEAKING, "NOVA spreekt..."); }
                    @Override public void onDone(String id) { setState(OrbView.IDLE, "NOVA"); }
                    @Override public void onError(String id) { setState(OrbView.IDLE, "NOVA"); }
                });
            }
        });

        addBubble(prefs.lang().startsWith("nl")
                ? "Hoi! Ik kan apps openen, de tijd en datum vertellen en een mop maken. Typ of druk op Spreek."
                : "Hi! I can open apps, tell the time and date and tell a joke. Type or press Speak.", false);
        mic.requestFocus();
    }

    private void setState(final int s, final String text) {
        runOnUiThread(new Runnable() {
            @Override public void run() { orb.setState(s); status.setText(text); }
        });
    }

    private void sendTyped() {
        String t = input.getText().toString().trim();
        if (t.isEmpty()) return;
        input.setText("");
        handle(t);
    }

    private void addBubble(String text, boolean user) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextColor(0xFFFFFFFF);
        t.setTextSize(20);
        int h = Util.dp(this, 20), v = Util.dp(this, 12);
        t.setPadding(h, v, h, v);
        GradientDrawable g = new GradientDrawable();
        g.setCornerRadius(Util.dp(this, 22));
        g.setColor(user ? 0x667CE7FF : 0x33FFFFFF);
        g.setStroke(Util.dp(this, 1), 0x55FFFFFF);
        t.setBackground(g);
        t.setMaxWidth(Util.dp(this, 640));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.gravity = user ? Gravity.END : Gravity.START;
        lp.topMargin = Util.dp(this, 10);
        chat.addView(t, lp);
        chatScroll.post(new Runnable() {
            @Override public void run() { chatScroll.fullScroll(View.FOCUS_DOWN); }
        });
    }

    private void handle(final String text) {
        addBubble(text, true);
        setState(OrbView.THINKING, "NOVA denkt na...");
        handler.postDelayed(new Runnable() {
            @Override public void run() { reply(answer(text)); }
        }, 500);
    }

    private void reply(String text) {
        addBubble(text, false);
        if (prefs.speak() && ttsReady) {
            if (Build.VERSION.SDK_INT >= 21) tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "nova");
            else tts.speak(text, TextToSpeech.QUEUE_FLUSH, null);
        } else {
            setState(OrbView.IDLE, "NOVA");
        }
    }

    private static boolean has(String s, String... words) {
        for (String w : words)
            if (Pattern.compile("\\b" + Pattern.quote(w) + "\\b").matcher(s).find()) return true;
        return false;
    }

    private String answer(String raw) {
        String s = raw.toLowerCase(new Locale("nl", "NL")).trim();
        Locale nl = new Locale("nl", "NL");
        if (has(s, "open", "start")) {
            String name = s.replaceFirst(".*\\b(open|start)\\b\\s*", "").replaceAll("[.!?]", "").trim();
            if (!name.isEmpty()) {
                for (AppInfo a : AppRepo.load(this, true)) {
                    String l = a.label.toLowerCase(nl);
                    if (l.contains(name) || name.contains(l)) {
                        return AppRepo.launch(this, a.pkg) ? "Ik open " + a.label + "." : "Ik kon " + a.label + " niet openen.";
                    }
                }
                return "Ik kan geen app vinden die '" + name + "' heet.";
            }
        }
        if (has(s, "tijd") || s.contains("hoe laat"))
            return "Het is " + new SimpleDateFormat("HH:mm", nl).format(new Date()) + ".";
        if (has(s, "datum", "dag") || s.contains("welke dag"))
            return "Het is " + new SimpleDateFormat("EEEE d MMMM yyyy", nl).format(new Date()) + ".";
        if (has(s, "mop", "grappig", "grap")) return JOKES[rnd.nextInt(JOKES.length)];
        if (has(s, "hallo", "hoi", "hey", "goedemorgen", "goedenavond")) return "Hoi! Waar kan ik mee helpen?";
        if (has(s, "help") || s.contains("wat kun je"))
            return "Ik kan apps openen (zeg: open Netflix), de tijd en datum vertellen en een mop vertellen.";
        return "Dat kan ik nog niet beantwoorden. Daarvoor heeft NOVA nog een AI-koppeling nodig (zie de handleiding). "
                + "Ik kan nu wel apps openen, de tijd, de datum en een mop.";
    }

    private void startListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            reply("Spraakherkenning is op dit apparaat niet beschikbaar. Je kunt wel typen.");
            return;
        }
        if (Build.VERSION.SDK_INT >= 23
                && checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 1);
            return;
        }
        if (recognizer != null) recognizer.destroy();
        recognizer = SpeechRecognizer.createSpeechRecognizer(this);
        recognizer.setRecognitionListener(new RecognitionListener() {
            @Override public void onReadyForSpeech(Bundle p) { setState(OrbView.LISTENING, "NOVA luistert..."); }
            @Override public void onBeginningOfSpeech() {}
            @Override public void onRmsChanged(float rms) {}
            @Override public void onBufferReceived(byte[] buf) {}
            @Override public void onEndOfSpeech() { setState(OrbView.THINKING, "NOVA denkt na..."); }
            @Override public void onError(int error) {
                setState(OrbView.IDLE, "NOVA");
                reply("Ik heb je niet verstaan. Probeer het nog eens of typ je vraag.");
            }
            @Override public void onResults(Bundle r) {
                ArrayList<String> list = r.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if (list != null && !list.isEmpty()) handle(list.get(0));
                else setState(OrbView.IDLE, "NOVA");
            }
            @Override public void onPartialResults(Bundle p) {}
            @Override public void onEvent(int t, Bundle p) {}
        });
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, prefs.lang());
        recognizer.startListening(i);
    }

    @Override public void onRequestPermissionsResult(int code, String[] perms, int[] res) {
        if (res.length > 0 && res[0] == PackageManager.PERMISSION_GRANTED) startListening();
        else reply("Zonder microfoontoegang kan ik niet luisteren. Je kunt wel typen.");
    }

    @Override protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
        if (recognizer != null) recognizer.destroy();
        if (tts != null) { tts.stop(); tts.shutdown(); }
    }
}
