package Kalkulator;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;
import java.math.MathContext;

public class KalkulatorScientific extends JFrame {
    // Palet warna Minion (Kuning cerah + Biru denim)
    private static final Color BG = new Color(250, 204, 21);          // Kuning Minion
    private static final Color LAYAR_BG = new Color(254, 249, 195);    // Kuning muda untuk display
    private static final Color FUNGSI = new Color(29, 78, 216);        // Biru denim
    private static final Color FUNGSI_HOVER = new Color(37, 99, 235);
    private static final Color ANGKA = new Color(255, 251, 235);       // Putih kekuningan
    private static final Color ANGKA_HOVER = new Color(254, 240, 138);
    private static final Color GARIS = new Color(30, 58, 138);         // Biru gelap (outline)
    private static final Color AKSEN = new Color(15, 23, 42);          // Navy gelap untuk "="
    private static final Color AKSEN_HOVER = new Color(30, 41, 59);
    private static final Color TEKS_GELAP = new Color(15, 23, 42);
    private static final Color TEKS_BIRU = new Color(30, 58, 138);

    private final JLabel riwayat = new JLabel(" ", SwingConstants.RIGHT);
    private final JLabel layar = new JLabel("0", SwingConstants.RIGHT);
    private final JButton[] kolomKiri = new JButton[6];
    private JButton sudut, mc, mr;

    private String input = "";
    private boolean selesai, kedua, formatE;
    private Double memori;
    private int mode; // 0 = DEG, 1 = RAD, 2 = GRAD

    private final String[] label1 = {"x²", "²√x", "xʸ", "10ˣ", "log", "ln"};
    private final String[] label2 = {"x³", "∛x", "ʸ√x", "2ˣ", "logᵧx", "eˣ"};

    public KalkulatorScientific() {
        super("Minion Scientific Calculator");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(520, 740);
        setMinimumSize(new Dimension(440, 640));
        setLocationRelativeTo(null);

        JPanel atas = new JPanel();
        atas.setLayout(new BoxLayout(atas, BoxLayout.Y_AXIS));
        atas.setOpaque(false);

        JLabel judul = new JLabel(" Nazkila Scientific");
        judul.setFont(new Font("Segoe UI", Font.BOLD, 19));
        judul.setForeground(GARIS);
        judul.setBorder(BorderFactory.createEmptyBorder(2, 0, 8, 0));

        // Panel layar ala goggle/display Minion
        JPanel panelLayar = new JPanel(new BorderLayout(0, 4));
        panelLayar.setBackground(LAYAR_BG);
        panelLayar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GARIS, 2, true),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));

        riwayat.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        riwayat.setForeground(TEKS_BIRU);
        layar.setFont(new Font("Segoe UI", Font.BOLD, 46));
        layar.setForeground(TEKS_GELAP);

        panelLayar.add(riwayat, BorderLayout.NORTH);
        panelLayar.add(layar, BorderLayout.CENTER);

        atas.add(baris(new BorderLayout(), judul));
        atas.add(panelLayar);
        atas.add(Box.createVerticalStrut(8));

        sudut = tombol("DEG", BG);
        atas.add(baris(new GridLayout(1, 5, 4, 0), sudut, tombol("F-E", BG),
                new JLabel(), new JLabel(), new JLabel()));
        mc = tombol("MC", BG);
        mr = tombol("MR", BG);
        mc.setEnabled(false);
        mr.setEnabled(false);
        atas.add(baris(new GridLayout(1, 5, 4, 0), mc, mr,
                tombol("M+", BG), tombol("M−", BG), tombol("MS", BG)));

        JButton trig = tombol("Trigonometry ▾", BG), fungsi = tombol("Function ▾", BG);
        JPopupMenu menuTrig = new JPopupMenu(), menuFungsi = new JPopupMenu();
        String[][] jenis = {{"Standar", "", ""}, {"Invers", "a", ""},
                {"Hiperbolik", "", "h"}, {"Invers hiperbolik", "a", "h"}};
        for (String[] j : jenis) {
            JMenu sub = new JMenu(j[0]);
            for (String f : new String[]{"sin", "cos", "tan", "sec", "csc", "cot"}) {
                String nama = j[1] + f + j[2];
                sub.add(nama).addActionListener(e -> awalan(nama + "("));
            }
            menuTrig.add(sub);
        }
        for (String f : new String[]{"abs", "floor", "ceil", "dms", "deg"}) {
            menuFungsi.add(f).addActionListener(e -> awalan(f + "("));
        }
        menuFungsi.add("rand").addActionListener(e -> sisip(format(Math.random())));
        trig.addActionListener(e -> menuTrig.show(trig, 0, trig.getHeight()));
        fungsi.addActionListener(e -> menuFungsi.show(fungsi, 0, fungsi.getHeight()));
        atas.add(baris(new FlowLayout(FlowLayout.LEFT, 4, 2), trig, fungsi));

        String[] tombolTombol = {
                "2ⁿᵈ", "π", "e", "C", "⌫",
                "x²", "¹/x", "|x|", "exp", "mod",
                "²√x", "(", ")", "n!", "÷",
                "xʸ", "7", "8", "9", "×",
                "10ˣ", "4", "5", "6", "−",
                "log", "1", "2", "3", "+",
                "ln", "+/−", "0", ",", "="};
        JPanel grid = new JPanel(new GridLayout(7, 5, 6, 6));
        grid.setOpaque(false);
        for (int i = 0; i < tombolTombol.length; i++) {
            String t = tombolTombol[i];
            Color warna = t.equals("=") ? AKSEN
                    : t.matches("[0-9,]|\\+/−") ? ANGKA
                    : FUNGSI;
            JButton b = tombol(t, warna);
            if (i % 5 == 0 && i > 0) kolomKiri[i / 5 - 1] = b;
            grid.add(b);
        }

        JPanel isi = new JPanel(new BorderLayout(0, 8));
        isi.setBackground(BG);
        isi.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        isi.add(atas, BorderLayout.NORTH);
        isi.add(grid, BorderLayout.CENTER);
        setContentPane(isi);
        pasangKeyboard();
    }

    private JPanel baris(LayoutManager layout, Component... isi) {
        JPanel p = new JPanel(layout);
        p.setOpaque(false);
        for (Component c : isi) p.add(c);
        return p;
    }

    private JButton tombol(String teks, Color warna) {
        JButton b = new JButton(teks) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean isAksen = warna.equals(AKSEN);
                boolean isFungsi = warna.equals(FUNGSI);
                boolean isAngka = warna.equals(ANGKA);

                Color hover = isAksen ? AKSEN_HOVER : isFungsi ? FUNGSI_HOVER : ANGKA_HOVER;
                Color bgAktif = getModel().isPressed() ? warna.darker()
                        : getModel().isRollover() ? hover
                        : warna;

                g2.setColor(bgAktif);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);

                if (isFungsi || isAngka || isAksen) {
                    g2.setColor(GARIS);
                    g2.setStroke(new BasicStroke(1.5f));
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusable(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setMargin(new Insets(4, 4, 4, 4));
        b.setFont(new Font("Segoe UI", teks.matches("[0-9=]") ? Font.BOLD : Font.PLAIN, 16));

        if (warna.equals(AKSEN) || warna.equals(FUNGSI)) {
            b.setForeground(Color.WHITE);
        } else if (warna.equals(ANGKA)) {
            b.setForeground(TEKS_GELAP);
        } else {
            b.setForeground(TEKS_BIRU);
        }

        if (!teks.endsWith("▾")) b.addActionListener(e -> tekan(b.getText()));
        return b;
    }

    private void tekan(String t) {
        switch (t) {
            case "0": case "1": case "2": case "3": case "4":
            case "5": case "6": case "7": case "8": case "9":
            case "π": case "e": case "(": sisip(t); break;
            case ")":
                if (hitung(input, '(') > hitung(input, ')')) lanjut(")");
                break;
            case ",":
                if (selesai || !input.matches(".*[0-9]+,[0-9]*$"))
                    sisip(!selesai && input.matches(".*[0-9]$") ? "," : "0,");
                break;
            case "+": case "−": case "×": case "÷": case "mod": lanjut(t); break;
            case "xʸ": lanjut("^"); break;
            case "ʸ√x": lanjut("root"); break;
            case "logᵧx": lanjut("logbase"); break;
            case "x²": lanjut("²"); break;
            case "x³": lanjut("³"); break;
            case "n!": lanjut("!"); break;
            case "¹/x": lanjut("^(−1)"); break;
            case "exp":
                if (input.matches(".*[0-9]$")) lanjut("E");
                break;
            case "|x|": awalan("abs("); break;
            case "²√x": awalan("√("); break;
            case "∛x": awalan("∛("); break;
            case "10ˣ": awalan("10^("); break;
            case "2ˣ": awalan("2^("); break;
            case "eˣ": awalan("e^("); break;
            case "log": case "ln": awalan(t + "("); break;
            case "+/−":
                if (selesai) input = "−(" + input + ")";
                else if (input.matches(".*\\(−[0-9,]+\\)$"))
                    input = input.replaceFirst("\\(−([0-9,]+)\\)$", "$1");
                else input = input.replaceFirst("([0-9,]+)$", "(−$1)");
                selesai = false;
                break;
            case "⌫":
                if (selesai) riwayat.setText(" ");
                else input = input.replaceFirst("([a-z]+\\(|√\\(|∛\\(|logbase|root|mod|.)$", "");
                break;
            case "C":
                input = "";
                selesai = false;
                riwayat.setText(" ");
                break;
            case "=": samaDengan(); return;
            case "2ⁿᵈ":
                kedua = !kedua;
                for (int i = 0; i < 6; i++) kolomKiri[i].setText(kedua ? label2[i] : label1[i]);
                break;
            case "DEG": case "RAD": case "GRAD":
                mode = (mode + 1) % 3;
                sudut.setText(new String[]{"DEG", "RAD", "GRAD"}[mode]);
                break;
            case "F-E":
                formatE = !formatE;
                if (selesai) input = format(nilai(input));
                break;
            case "MS": case "M+": case "M−":
                try {
                    double v = input.isEmpty() ? 0 : nilai(input);
                    double lama = memori == null ? 0 : memori;
                    memori = t.equals("MS") ? v : t.equals("M+") ? lama + v : lama - v;
                    selesai = true;
                    input = format(v);
                } catch (RuntimeException ex) {
                    riwayat.setText("Ekspresi tidak valid");
                }
                break;
            case "MR":
                if (memori != null) sisip(format(memori));
                break;
            case "MC": memori = null; break;
        }
        perbarui();
    }

    /** Angka atau konstanta: memulai hitungan baru jika hasil sedang tampil. */
    private void sisip(String s) {
        if (selesai) input = "";
        selesai = false;
        input += s;
        perbarui();
    }

    /** Operator: melanjutkan dari hasil sebelumnya. */
    private void lanjut(String s) {
        if (input.isEmpty()) input = "0";
        input += s;
        selesai = false;
    }

    /** Fungsi: jika hasil sedang tampil, fungsi diterapkan ke hasil itu. */
    private void awalan(String f) {
        input = selesai ? f + input + ")" : input + f;
        selesai = false;
        perbarui();
    }

    private void samaDengan() {
        if (input.isEmpty()) return;
        try {
            String hasil = format(nilai(input));
            riwayat.setText(input + " =");
            input = hasil;
            selesai = true;
        } catch (RuntimeException ex) {
            riwayat.setText("Tidak dapat dihitung, periksa ekspresi");
        }
        perbarui();
    }

    private void perbarui() {
        layar.setText(input.isEmpty() ? "0" : input);
        layar.setFont(layar.getFont().deriveFont(input.length() > 16 ? 26f : 46f));
        layar.setToolTipText(input);
        mc.setEnabled(memori != null);
        mr.setEnabled(memori != null);
    }

    private static long hitung(String s, char c) {
        return s.chars().filter(x -> x == c).count();
    }

    private String format(double v) {
        BigDecimal b = new BigDecimal(v).round(new MathContext(15)).stripTrailingZeros();
        double a = Math.abs(v);
        boolean ilmiah = formatE || (a != 0 && (a >= 1e16 || a < 1e-9));
        return (ilmiah ? b.toString() : b.toPlainString()).replace('.', ',').replace('-', '−');
    }

    private void pasangKeyboard() {
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(e -> {
            if (e.getID() == KeyEvent.KEY_TYPED) {
                char c = e.getKeyChar();
                if (Character.isDigit(c) || "+()".indexOf(c) >= 0) tekan("" + c);
                else if (c == '-') tekan("−");
                else if (c == '*') tekan("×");
                else if (c == '/') tekan("÷");
                else if (c == '^') tekan("xʸ");
                else if (c == ',' || c == '.') tekan(",");
                else if (c == '=' || c == '\n') tekan("=");
                else if (c == '\b') tekan("⌫");
                else if (c == 27) tekan("C");
            }
            return false;
        });
    }

    // ===== Penghitung ekspresi (mendukung urutan operasi dan kurung) =====
    private String s;
    private int pos;

    private double nilai(String ekspresi) {
        s = ekspresi;
        pos = 0;
        double v = jumlah();
        if (pos < s.length() || Double.isNaN(v) || Double.isInfinite(v))
            throw new ArithmeticException();
        return v;
    }

    private boolean ambil(String t) {
        if (!s.startsWith(t, pos)) return false;
        pos += t.length();
        return true;
    }

    private double jumlah() {
        double v = kali();
        while (true) {
            if (ambil("+")) v += kali();
            else if (ambil("−")) v -= kali();
            else return v;
        }
    }

    private double kali() {
        double v = unary();
        while (true) {
            if (ambil("×")) v *= unary();
            else if (ambil("÷")) v /= unary();
            else if (ambil("mod")) v %= unary();
            else if (pos < s.length() && (Character.isLetterOrDigit(s.charAt(pos))
                    || "(√∛".indexOf(s.charAt(pos)) >= 0)) v *= unary(); // contoh: 2π
            else return v;
        }
    }

    private double unary() {
        return ambil("−") ? -unary() : pangkat();
    }

    private double pangkat() {
        double v = akhiran();
        if (ambil("^")) return Math.pow(v, unary());
        if (ambil("root")) {
            double n = unary();
            return v < 0 && Math.abs(n % 2) == 1 ? -Math.pow(-v, 1 / n) : Math.pow(v, 1 / n);
        }
        if (ambil("logbase")) return Math.log(v) / Math.log(unary());
        return v;
    }

    private double akhiran() {
        double v = dasar();
        while (true) {
            if (ambil("²")) v *= v;
            else if (ambil("³")) v = v * v * v;
            else if (ambil("!")) v = faktorial(v);
            else return v;
        }
    }

    private double dasar() {
        if (ambil("π")) return Math.PI;
        if (ambil("e")) return Math.E;
        if (ambil("(")) return tutup(jumlah());
        if (ambil("√(")) return Math.sqrt(tutup(jumlah()));
        if (ambil("∛(")) return Math.cbrt(tutup(jumlah()));
        int awal = pos;
        while (pos < s.length() && s.charAt(pos) >= 'a' && s.charAt(pos) <= 'z') pos++;
        if (pos > awal) {
            String nama = s.substring(awal, pos);
            if (!ambil("(")) throw new ArithmeticException();
            return fungsi(nama, tutup(jumlah()));
        }
        while (pos < s.length() && "0123456789,".indexOf(s.charAt(pos)) >= 0) pos++;
        if (pos > awal && ambil("E")) {
            if (!ambil("+")) ambil("−");
            while (pos < s.length() && Character.isDigit(s.charAt(pos))) pos++;
        }
        return Double.parseDouble(s.substring(awal, pos).replace(',', '.').replace('−', '-'));
    }

    private double tutup(double v) {
        ambil(")"); // kurung yang belum ditutup dianggap tertutup di akhir
        return v;
    }

    private double faktorial(double n) {
        if (n < 0 || n > 170 || n != Math.floor(n)) throw new ArithmeticException();
        double h = 1;
        for (int i = 2; i <= n; i++) h *= i;
        return h;
    }

    private double fungsi(String f, double x) {
        double keRad = mode == 0 ? Math.PI / 180 : mode == 1 ? 1 : Math.PI / 200;
        double r = x * keRad;
        switch (f) {
            case "log": return Math.log10(x);
            case "ln": return Math.log(x);
            case "abs": return Math.abs(x);
            case "floor": return Math.floor(x);
            case "ceil": return Math.ceil(x);
            case "sin": return nol(Math.sin(r));
            case "cos": return nol(Math.cos(r));
            case "tan": return nol(Math.sin(r)) / nol(Math.cos(r));
            case "sec": return 1 / nol(Math.cos(r));
            case "csc": return 1 / nol(Math.sin(r));
            case "cot": return nol(Math.cos(r)) / nol(Math.sin(r));
            case "asin": return Math.asin(x) / keRad;
            case "acos": return Math.acos(x) / keRad;
            case "atan": return Math.atan(x) / keRad;
            case "asec": return Math.acos(1 / x) / keRad;
            case "acsc": return Math.asin(1 / x) / keRad;
            case "acot": return (Math.PI / 2 - Math.atan(x)) / keRad;
            case "sinh": return Math.sinh(x);
            case "cosh": return Math.cosh(x);
            case "tanh": return Math.tanh(x);
            case "sech": return 1 / Math.cosh(x);
            case "csch": return 1 / Math.sinh(x);
            case "coth": return 1 / Math.tanh(x);
            case "asinh": return Math.log(x + Math.sqrt(x * x + 1));
            case "acosh": return Math.log(x + Math.sqrt(x * x - 1));
            case "atanh": return 0.5 * Math.log((1 + x) / (1 - x));
            case "asech": return Math.log((1 + Math.sqrt(1 - x * x)) / x);
            case "acsch": return Math.log(1 / x + Math.sqrt(1 / (x * x) + 1));
            case "acoth": return 0.5 * Math.log((x + 1) / (x - 1));
            case "dms": { // derajat desimal ke D,MMSS
                double a = Math.abs(x), d = Math.floor(a), m = Math.floor((a - d) * 60 + 1e-9);
                double dtk = ((a - d) * 60 - m) * 60;
                return Math.signum(x) * (d + m / 100 + dtk / 10000);
            }
            case "deg": { // D,MMSS ke derajat desimal
                double a = Math.abs(x), d = Math.floor(a), m = Math.floor((a - d) * 100 + 1e-9);
                double dtk = ((a - d) * 100 - m) * 100;
                return Math.signum(x) * (d + m / 60 + dtk / 3600);
            }
            default: throw new ArithmeticException();
        }
    }

    private static double nol(double v) {
        return Math.abs(v) < 1e-14 ? 0 : v;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new KalkulatorScientific().setVisible(true));
    }
}