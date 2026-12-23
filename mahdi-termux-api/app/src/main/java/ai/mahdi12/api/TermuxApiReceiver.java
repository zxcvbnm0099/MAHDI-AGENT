package ai.mahdi12.api;

/**
 * MAHDI: the termux-api package's binary (rewritten for MAHDI) sends to ai.mahdi12.api/.TermuxApiReceiver, which
 * Android reads as this class name. This app's own Java package stays com.termux.api.
 */
public class TermuxApiReceiver extends com.termux.api.TermuxApiReceiver {
}
