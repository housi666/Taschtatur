// Taschtatur v0.2.0.2 · Build 25 · 2026-12-04
package ch.housi.taschtatur;

import android.content.Context;
import android.content.Intent;
import android.inputmethodservice.InputMethodService;
import android.media.AudioManager;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.text.InputType;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.Toast;

/** Der Eingabedienst (die eigentliche Tastatur, die Android in Textfeldern zeigt). */
public class TaschtaturService extends InputMethodService implements KeyboardView.Listener {

    private KeyboardView view;
    private int startModus = KeyboardView.M_ABC; // Modus beim Oeffnen des Feldes (Buchstaben oder Zahlenblock)
    private boolean zurueckGefangen = false;
    private AudioManager audio;
    private Vibrator vibrator;
    private int tonModus = Prefs.WIE_HANDY;
    private int vibModus = Prefs.WIE_HANDY;
    private boolean handyToene = true;

    @Override
    public void onCreate() {
        super.onCreate();
        audio = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        if (Build.VERSION.SDK_INT >= 31) {
            VibratorManager vm = (VibratorManager) getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
            vibrator = vm != null ? vm.getDefaultVibrator() : null;
        } else {
            vibrator = altVibrator();
        }
    }

    @SuppressWarnings("deprecation")
    private Vibrator altVibrator() {
        return (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
    }

    @Override
    public View onCreateInputView() {
        view = new KeyboardView(this);
        view.setListener(this);
        return view;
    }

    @Override
    public boolean onEvaluateFullscreenMode() {
        return false; // auch quer nie Vollbild-Eingabe
    }

    /**
     * Zurueck (Taste oder Wischgeste): Sind Symbole, Zahlenblock oder Emojis offen, geht es zuerst
     * zurueck zur Tastatur (Startmodus des Feldes). Erst danach schliesst Zurueck die Tastatur. (Housi 04.12.2026)
     */
    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK && isInputViewShown() && view != null
                && view.getModus() != startModus) {
            zurueckGefangen = true;
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    public boolean onKeyUp(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK && zurueckGefangen) {
            zurueckGefangen = false;
            if (view != null && !event.isCanceled()) view.setModus(startModus);
            return true;
        }
        return super.onKeyUp(keyCode, event);
    }

    @Override
    public void onStartInputView(EditorInfo info, boolean restarting) {
        super.onStartInputView(info, restarting);
        tonModus = Prefs.ton(this);
        vibModus = Prefs.vibration(this);
        handyToene = Prefs.handyBeruehrungstoene(this);
        if (view != null) {
            view.reset();
            view.setEnterLabel(enterLabel(info));
            view.setDesign(Design.laden(this));
            view.setTastenVorschau(Prefs.vorschau(this));
            view.setPfeilreihe(Prefs.get(this).getBoolean(Prefs.PFEILREIHE, true));
            view.setHoehe(Prefs.hoehe(this));
            // Zahlen-, Telefon- und Datumsfelder starten mit dem Zahlenblock «1234»
            int klasse = info.inputType & InputType.TYPE_MASK_CLASS;
            boolean zahlen = klasse == InputType.TYPE_CLASS_NUMBER || klasse == InputType.TYPE_CLASS_PHONE
                    || klasse == InputType.TYPE_CLASS_DATETIME;
            startModus = zahlen ? KeyboardView.M_ZAHL : KeyboardView.M_ABC;
            if (!restarting) view.setModus(startModus);
        }
        updateCaps();
    }

    @Override
    public void onFinishInputView(boolean finishingInput) {
        super.onFinishInputView(finishingInput);
        if (view != null) view.reset();
    }

    @Override
    public void onUpdateSelection(int oldSelStart, int oldSelEnd, int newSelStart, int newSelEnd,
                                  int candStart, int candEnd) {
        super.onUpdateSelection(oldSelStart, oldSelEnd, newSelStart, newSelEnd, candStart, candEnd);
        updateCaps();
    }

    /** Grossschreibung am Satzanfang, wenn das Textfeld das wuenscht. */
    private void updateCaps() {
        if (view == null) return;
        InputConnection ic = getCurrentInputConnection();
        EditorInfo ei = getCurrentInputEditorInfo();
        int caps = 0;
        if (ic != null && ei != null && ei.inputType != InputType.TYPE_NULL) {
            caps = ic.getCursorCapsMode(ei.inputType);
        }
        view.setAutoCaps(caps != 0);
    }

    private static int action(EditorInfo ei) {
        if (ei == null) return EditorInfo.IME_ACTION_NONE;
        if ((ei.imeOptions & EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0) return EditorInfo.IME_ACTION_NONE;
        return ei.imeOptions & EditorInfo.IME_MASK_ACTION;
    }

    private static String enterLabel(EditorInfo ei) {
        switch (action(ei)) {
            case EditorInfo.IME_ACTION_GO: return "Los";
            case EditorInfo.IME_ACTION_SEARCH: return "Suchen";
            case EditorInfo.IME_ACTION_SEND: return "Senden";
            case EditorInfo.IME_ACTION_NEXT: return "Weiter";
            case EditorInfo.IME_ACTION_DONE: return "Fertig";
            case EditorInfo.IME_ACTION_PREVIOUS: return "Zurück";
            default: return null;
        }
    }

    // ------------------------------------------------------------------ KeyboardView.Listener

    @Override
    public void onText(String text) {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) ic.commitText(text, 1);
    }

    @Override
    public void onDelete() {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL);
    }

    @Override
    public void onEnter() {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        int a = action(getCurrentInputEditorInfo());
        if (a == EditorInfo.IME_ACTION_NONE || a == EditorInfo.IME_ACTION_UNSPECIFIED) {
            sendKeyChar('\n');
        } else {
            ic.performEditorAction(a);
        }
    }

    @Override
    public void onHinweis(String text) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
    }

    /** Werkzeugleiste und Pfeilreihe. */
    @Override
    public void onAktion(int type) {
        InputConnection ic = getCurrentInputConnection();
        switch (type) {
            case KeyboardView.K_KOPIEREN:
                if (ic != null) ic.performContextMenuAction(android.R.id.copy);
                break;
            case KeyboardView.K_EINFUEGEN:
                if (ic != null) ic.performContextMenuAction(android.R.id.paste);
                break;
            case KeyboardView.K_AUSSCHNEIDEN:
                if (ic != null) ic.performContextMenuAction(android.R.id.cut);
                break;
            case KeyboardView.K_ALLES:
                if (ic != null) ic.performContextMenuAction(android.R.id.selectAll);
                break;
            case KeyboardView.K_RUECK:
                // Rueckgaengig des Textfelds selbst; falls das Feld das nicht kennt: Strg+Z
                if (ic != null && !ic.performContextMenuAction(android.R.id.undo)) strgZ(ic);
                break;
            case KeyboardView.K_EINST: {
                Intent i = new Intent(this, SettingsActivity.class);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(i);
                requestHideSelf(0);
                break;
            }
            case KeyboardView.K_TABT: sendDownUpKeyEvents(KeyEvent.KEYCODE_TAB); break;
            case KeyboardView.K_HOCH: sendDownUpKeyEvents(KeyEvent.KEYCODE_DPAD_UP); break;
            case KeyboardView.K_RUNTER: sendDownUpKeyEvents(KeyEvent.KEYCODE_DPAD_DOWN); break;
            case KeyboardView.K_LINKS: sendDownUpKeyEvents(KeyEvent.KEYCODE_DPAD_LEFT); break;
            case KeyboardView.K_RECHTS: sendDownUpKeyEvents(KeyEvent.KEYCODE_DPAD_RIGHT); break;
            default:
        }
    }

    private static void strgZ(InputConnection ic) {
        long t = android.os.SystemClock.uptimeMillis();
        ic.sendKeyEvent(new KeyEvent(t, t, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_Z, 0, KeyEvent.META_CTRL_ON));
        ic.sendKeyEvent(new KeyEvent(t, t, KeyEvent.ACTION_UP, KeyEvent.KEYCODE_Z, 0, KeyEvent.META_CTRL_ON));
    }

    @Override
    public void onFeedback(int type) {
        // Ton: "Wie Handy" = Beruehrungstoene an und Handy nicht auf Lautlos/Vibrieren
        boolean ton = tonModus == Prefs.EIN
                || (tonModus == Prefs.WIE_HANDY && handyToene
                    && audio != null && audio.getRingerMode() == AudioManager.RINGER_MODE_NORMAL);
        if (ton && audio != null) {
            int fx;
            switch (type) {
                case KeyboardView.K_DEL: fx = AudioManager.FX_KEYPRESS_DELETE; break;
                case KeyboardView.K_ENTER: fx = AudioManager.FX_KEYPRESS_RETURN; break;
                case KeyboardView.K_SPACE: fx = AudioManager.FX_KEYPRESS_SPACEBAR; break;
                default: fx = AudioManager.FX_KEYPRESS_STANDARD;
            }
            audio.playSoundEffect(fx, -1f);
        }
        if (vibModus == Prefs.WIE_HANDY) {
            // Android entscheidet selbst nach "Vibration bei Berührung" und nutzt Samsungs Tastatur-Vibration
            if (view != null) view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
        } else if (vibModus == Prefs.EIN && vibrator != null && vibrator.hasVibrator()) {
            if (Build.VERSION.SDK_INT >= 29) {
                vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK));
            } else {
                vibrator.vibrate(VibrationEffect.createOneShot(15, VibrationEffect.DEFAULT_AMPLITUDE));
            }
        }
    }
}
