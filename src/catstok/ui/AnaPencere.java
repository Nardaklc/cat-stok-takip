package catstok.ui;

import catstok.model.Urun;
import catstok.service.StokServisi;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.Locale;

public class AnaPencere extends JFrame {

    private static final Locale TR = Locale.forLanguageTag("tr-TR");
    private static final String[] KOLONLAR = {"ID", "Ürün Adı", "Kategori", "Raf", "Adet",
            "Min. Stok", "Birim Fiyat", "Tedarikçi", "Durum"};

    private final StokServisi servis = new StokServisi();
    private final DefaultTableModel model = new DefaultTableModel(KOLONLAR, 0) {
        @Override
        public boolean isCellEditable(int satir, int sutun) {
            return false;
        }
    };
    private final JTable tablo = new JTable(model);
    private final JTextField aramaAlani = new JTextField();
    private final JComboBox<String> kategoriKutusu = new JComboBox<>();
    private final JLabel durumCubugu = new JLabel("Sistem hazır. Depo verileri aktif.");
    private final JLabel lblToplam = new JLabel();
    private final JLabel lblDeger = new JLabel();
    private final JLabel lblKritik = new JLabel();
    private final JLabel lblTukenen = new JLabel();
    private JButton otoButonu;
    private Timer otoZamanlayici;
    private boolean kutuGuncelleniyor;

    public AnaPencere() {
        super("Çat Stok Takip Otomasyonu | Akıllı Depo Yönetimi");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1280, 800);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);

        JPanel kok = new JPanel(new BorderLayout());
        kok.add(yanMenuOlustur(), BorderLayout.WEST);
        kok.add(icerikOlustur(), BorderLayout.CENTER);
        setContentPane(kok);

        otoZamanlayici = new Timer(8000, e -> {
            int adet = servis.kritikleriSiparisEt();
            if (adet > 0) {
                yenile();
                mesaj(adet + " ürün için otomatik sipariş oluşturuldu.");
            }
        });

        yenile();
    }

    // ---------- Sol menü ----------

    private JPanel yanMenuOlustur() {
        JPanel yan = new JPanel();
        yan.setLayout(new BoxLayout(yan, BoxLayout.Y_AXIS));
        yan.setBackground(Tema.YAN);
        yan.setBorder(new EmptyBorder(30, 18, 18, 18));
        yan.setPreferredSize(new Dimension(300, 0));

        JLabel logo = new JLabel("ÇAT STOK");
        logo.setFont(Tema.font(Font.BOLD, 28));
        logo.setForeground(Tema.YESIL);
        JLabel alt = new JLabel("Depo Kontrol Paneli");
        alt.setFont(Tema.font(Font.PLAIN, 15));
        alt.setForeground(Tema.SOLUK);

        JButton yeni = Tema.buton("+ Yeni Ürün Ekle", Tema.YESIL);
        yeni.addActionListener(e -> urunEkle());

        JButton giris = Tema.buton("Stok Girişi Yap", Tema.MAVI);
        giris.addActionListener(e -> stokHareketi(true));

        otoButonu = Tema.buton("Otomatik Sipariş: KAPALI", Tema.MAVI);
        otoButonu.addActionListener(e -> otomatikModuDegistir());

        JButton siparis = Tema.buton("Kritikleri Otomatik Sipariş Et", Tema.TURUNCU);
        siparis.addActionListener(e -> {
            int adet = servis.kritikleriSiparisEt();
            yenile();
            mesaj(adet == 0 ? "Sipariş bekleyen kritik ürün yok."
                    : adet + " ürün için sipariş verildi.");
        });

        JButton cikis = Tema.buton("Stok Çıkışı Yap", Tema.GRI);
        cikis.addActionListener(e -> stokHareketi(false));

        JButton sil = Tema.buton("Seçili Ürünü Sil", Tema.KIRMIZI);
        sil.addActionListener(e -> urunSil());

        JButton csv = Tema.buton("CSV Raporu Dışa Aktar", Tema.GRI);
        csv.addActionListener(e -> csvAktar());

        yan.add(sola(logo));
        yan.add(Box.createVerticalStrut(2));
        yan.add(sola(alt));
        yan.add(Box.createVerticalStrut(30));
        yan.add(sola(yeni));
        yan.add(Box.createVerticalStrut(11));
        yan.add(sola(giris));
        yan.add(Box.createVerticalStrut(11));
        yan.add(sola(otoButonu));
        yan.add(Box.createVerticalStrut(11));
        yan.add(sola(siparis));
        yan.add(Box.createVerticalStrut(28));
        yan.add(sola(cikis));
        yan.add(Box.createVerticalStrut(11));
        yan.add(sola(sil));
        yan.add(Box.createVerticalStrut(28));
        yan.add(sola(csv));
        yan.add(Box.createVerticalGlue());

        JLabel surum = new JLabel("v1.0 • Katmanlı OOP Java Swing");
        surum.setFont(Tema.font(Font.PLAIN, 12));
        surum.setForeground(Tema.SOLUK);
        yan.add(sola(surum));
        return yan;
    }

    private <T extends JComponent> T sola(T bilesen) {
        bilesen.setAlignmentX(Component.LEFT_ALIGNMENT);
        return bilesen;
    }

    // ---------- Sağ içerik ----------

    private JPanel icerikOlustur() {
        JPanel icerik = new JPanel(new BorderLayout(0, 18));
        icerik.setBackground(Tema.ZEMIN);
        icerik.setBorder(new EmptyBorder(24, 30, 14, 30));

        icerik.add(ustAlanOlustur(), BorderLayout.NORTH);

        JPanel orta = new JPanel(new BorderLayout(0, 18));
        orta.setOpaque(false);
        orta.add(kartlariOlustur(), BorderLayout.NORTH);
        orta.add(tabloPaneliOlustur(), BorderLayout.CENTER);
        icerik.add(orta, BorderLayout.CENTER);

        durumCubugu.setFont(Tema.font(Font.PLAIN, 14));
        durumCubugu.setForeground(Tema.SOLUK);
        icerik.add(durumCubugu, BorderLayout.SOUTH);
        return icerik;
    }

    private JPanel ustAlanOlustur() {
        JPanel ust = new JPanel(new BorderLayout());
        ust.setOpaque(false);

        JLabel baslik = new JLabel("Canlı Depo İzleme ve Stok Yönetimi");
        baslik.setFont(Tema.font(Font.BOLD, 26));
        baslik.setForeground(Color.WHITE);
        ust.add(baslik, BorderLayout.WEST);

        JPanel sag = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        sag.setOpaque(false);
        JLabel ara = new JLabel("Ara:");
        ara.setFont(Tema.font(Font.BOLD, 14));
        ara.setForeground(Tema.SOLUK);

        aramaAlani.setPreferredSize(new Dimension(250, 40));
        aramaAlani.setBackground(Tema.KART);
        aramaAlani.setForeground(Tema.YAZI);
        aramaAlani.setCaretColor(Tema.YAZI);
        aramaAlani.setFont(Tema.font(Font.PLAIN, 14));
        aramaAlani.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(Tema.CIZGI), new EmptyBorder(0, 8, 0, 8)));
        aramaAlani.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { yenile(); }
            public void removeUpdate(DocumentEvent e) { yenile(); }
            public void changedUpdate(DocumentEvent e) { yenile(); }
        });

        kategoriKutusu.setPreferredSize(new Dimension(170, 34));
        kategoriKutusu.setBackground(Tema.KART);
        kategoriKutusu.setForeground(Tema.YAZI);
        kategoriKutusu.setFont(Tema.font(Font.PLAIN, 14));
        kategoriKutusu.addActionListener(e -> {
            if (!kutuGuncelleniyor) yenile();
        });

        sag.add(ara);
        sag.add(aramaAlani);
        sag.add(kategoriKutusu);
        ust.add(sag, BorderLayout.EAST);
        return ust;
    }

    private JPanel kartlariOlustur() {
        JPanel kartlar = new JPanel(new GridLayout(1, 4, 20, 0));
        kartlar.setOpaque(false);
        kartlar.setPreferredSize(new Dimension(0, 112));
        kartlar.add(kart("TOPLAM ÜRÜN", lblToplam, Color.WHITE));
        kartlar.add(kart("TOPLAM STOK DEĞERİ", lblDeger, Tema.MAVI));
        kartlar.add(kart("KRİTİK STOK", lblKritik, Tema.KIRMIZI));
        kartlar.add(kart("TÜKENEN", lblTukenen, Tema.YESIL));
        return kartlar;
    }

    private JPanel kart(String baslik, JLabel deger, Color renk) {
        Tema.YuvarlakPanel panel = new Tema.YuvarlakPanel(new BorderLayout(0, 6), 14);
        panel.setBorder(new EmptyBorder(18, 22, 14, 18));
        JLabel b = new JLabel(baslik);
        b.setFont(Tema.font(Font.BOLD, 12));
        b.setForeground(Tema.SOLUK);
        deger.setFont(Tema.font(Font.BOLD, 34));
        deger.setForeground(renk);
        panel.add(b, BorderLayout.NORTH);
        panel.add(deger, BorderLayout.CENTER);
        return panel;
    }

    private JPanel tabloPaneliOlustur() {
        Tema.YuvarlakPanel panel = new Tema.YuvarlakPanel(new BorderLayout(), 14);
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        tablo.setRowHeight(46);
        tablo.setBackground(Tema.KART);
        tablo.setForeground(Tema.YAZI);
        tablo.setGridColor(Tema.CIZGI);
        tablo.setFont(Tema.font(Font.PLAIN, 14));
        tablo.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablo.setFillsViewportHeight(true);
        tablo.setShowGrid(true);

        DefaultTableCellRenderer hucre = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sec,
                                                           boolean odak, int satir, int sutun) {
                super.getTableCellRendererComponent(t, v, sec, odak, satir, sutun);
                setBorder(new EmptyBorder(0, 12, 0, 12));
                setBackground(sec ? Tema.SECIM : Tema.KART);
                setForeground(Tema.YAZI);
                setFont(Tema.font(Font.PLAIN, 14));

                if (sutun == 4) {
                    int adet = (Integer) t.getValueAt(satir, 4);
                    int min = (Integer) t.getValueAt(satir, 5);
                    if (adet <= min) setForeground(Tema.KIRMIZI);
                }
                if (sutun == 8) {
                    setFont(Tema.font(Font.BOLD, 14));
                    switch (String.valueOf(v)) {
                        case Urun.YETERLI: setForeground(Tema.YESIL); break;
                        case Urun.KRITIK: setForeground(Tema.TURUNCU); break;
                        case Urun.TUKENDI: setForeground(Tema.KIRMIZI); break;
                        default: setForeground(Tema.MAVI);
                    }
                }
                return this;
            }
        };
        tablo.setDefaultRenderer(Object.class, hucre);

        DefaultTableCellRenderer baslikRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sec,
                                                           boolean odak, int satir, int sutun) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, sec, odak, satir, sutun);
                l.setHorizontalAlignment(CENTER);
                l.setOpaque(true);
                l.setBackground(Tema.YAN);
                l.setForeground(Tema.SOLUK);
                l.setFont(Tema.font(Font.BOLD, 14));
                l.setBorder(new LineBorder(Tema.YAZI, 1));
                return l;
            }
        };
        tablo.getTableHeader().setDefaultRenderer(baslikRenderer);
        tablo.getTableHeader().setPreferredSize(new Dimension(0, 46));
        tablo.getTableHeader().setReorderingAllowed(false);

        int[] genislik = {50, 230, 120, 70, 70, 90, 110, 140, 130};
        for (int i = 0; i < genislik.length; i++) {
            tablo.getColumnModel().getColumn(i).setPreferredWidth(genislik[i]);
        }

        JScrollPane kaydirma = new JScrollPane(tablo);
        kaydirma.setBorder(null);
        kaydirma.getViewport().setBackground(Tema.KART);
        panel.add(kaydirma, BorderLayout.CENTER);
        return panel;
    }

    // ---------- İşlemler ----------

    private void yenile() {
        kategoriKutusunuDoldur();
        String kategori = (String) kategoriKutusu.getSelectedItem();

        model.setRowCount(0);
        for (Urun u : servis.ara(aramaAlani.getText(), kategori)) {
            model.addRow(new Object[]{u.getId(), u.getAd(), u.getKategori(), u.getRaf(),
                    u.getAdet(), u.getMinStok(),
                    String.format(TR, "%,.2f ₺", u.getFiyat()),
                    u.getTedarikci(), u.getDurum()});
        }

        lblToplam.setText(String.valueOf(servis.toplamUrun()));
        lblDeger.setText(String.format(TR, "%,.0f ₺", servis.toplamDeger()));
        lblKritik.setText(String.valueOf(servis.kritikSayisi()));
        lblTukenen.setText(String.valueOf(servis.tukenenSayisi()));
    }

    private void kategoriKutusunuDoldur() {
        Object onceki = kategoriKutusu.getSelectedItem();
        kutuGuncelleniyor = true;
        kategoriKutusu.removeAllItems();
        kategoriKutusu.addItem(StokServisi.TUM_KATEGORILER);
        for (String k : servis.kategoriler()) {
            kategoriKutusu.addItem(k);
        }
        if (onceki != null) kategoriKutusu.setSelectedItem(onceki);
        if (kategoriKutusu.getSelectedItem() == null) kategoriKutusu.setSelectedIndex(0);
        kutuGuncelleniyor = false;
    }

    private Integer seciliId() {
        int satir = tablo.getSelectedRow();
        if (satir < 0) {
            mesaj("Önce tablodan bir ürün seçin.");
            return null;
        }
        return (Integer) model.getValueAt(tablo.convertRowIndexToModel(satir), 0);
    }

    private void urunEkle() {
        String[] etiket = {"Ürün Adı", "Kategori", "Raf", "Adet", "Min. Stok", "Birim Fiyat (₺)", "Tedarikçi"};
        String[] sonuc = formSor("Yeni Ürün Ekle", etiket, new String[]{"", "", "", "0", "5", "0", ""});
        if (sonuc == null) return;

        try {
            String ad = sonuc[0].trim();
            if (ad.isEmpty()) {
                mesaj("Ürün adı boş bırakılamaz.");
                return;
            }
            int adet = Integer.parseInt(sonuc[3].trim());
            int min = Integer.parseInt(sonuc[4].trim());
            double fiyat = Double.parseDouble(sonuc[5].trim().replace(',', '.'));
            if (adet < 0 || min < 0 || fiyat < 0) throw new NumberFormatException();

            servis.ekle(ad, sonuc[1].trim(), sonuc[2].trim(), adet, min, fiyat, sonuc[6].trim());
            yenile();
            mesaj("\"" + ad + "\" stoğa eklendi.");
        } catch (NumberFormatException ex) {
            mesaj("Adet, minimum stok ve fiyat alanlarına geçerli sayı girin.");
        }
    }

    private void stokHareketi(boolean giris) {
        Integer id = seciliId();
        if (id == null) return;

        String[] sonuc = formSor(giris ? "Stok Girişi" : "Stok Çıkışı",
                new String[]{"Miktar"}, new String[]{"1"});
        if (sonuc == null) return;

        try {
            int miktar = Integer.parseInt(sonuc[0].trim());
            if (miktar <= 0) throw new NumberFormatException();
            if (giris) servis.stokGir(id, miktar);
            else servis.stokCik(id, miktar);
            yenile();
            mesaj(miktar + " adet " + (giris ? "giriş" : "çıkış") + " işlemi yapıldı.");
        } catch (NumberFormatException ex) {
            mesaj("Miktar için sıfırdan büyük bir tam sayı girin.");
        } catch (IllegalArgumentException ex) {
            mesaj(ex.getMessage());
        }
    }

    private void urunSil() {
        Integer id = seciliId();
        if (id == null) return;
        Urun u = servis.bul(id);
        int cevap = JOptionPane.showConfirmDialog(this,
                "\"" + u.getAd() + "\" ürünü silinsin mi?", "Ürünü Sil",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (cevap == JOptionPane.YES_OPTION) {
            servis.sil(id);
            yenile();
            mesaj("Ürün silindi.");
        }
    }

    private void otomatikModuDegistir() {
        if (otoZamanlayici.isRunning()) {
            otoZamanlayici.stop();
            otoButonu.setText("Otomatik Sipariş: KAPALI");
            mesaj("Otomatik sipariş modu kapatıldı.");
        } else {
            otoZamanlayici.start();
            otoButonu.setText("Otomatik Sipariş: AÇIK");
            mesaj("Otomatik sipariş modu açıldı. Kritik ürünler düzenli kontrol edilecek.");
        }
    }

    private void csvAktar() {
        JFileChooser secici = new JFileChooser();
        secici.setSelectedFile(new File("stok_raporu.csv"));
        if (secici.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            servis.csvAktar(secici.getSelectedFile().toPath());
            mesaj("Rapor kaydedildi: " + secici.getSelectedFile().getName());
        } catch (IOException ex) {
            mesaj("Rapor kaydedilemedi: " + ex.getMessage());
        }
    }

    private String[] formSor(String baslik, String[] etiketler, String[] varsayilan) {
        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.setBackground(Tema.KART);
        JTextField[] alanlar = new JTextField[etiketler.length];
        for (int i = 0; i < etiketler.length; i++) {
            JLabel l = new JLabel(etiketler[i]);
            l.setForeground(Tema.YAZI);
            alanlar[i] = new JTextField(varsayilan[i], 16);
            form.add(l);
            form.add(alanlar[i]);
        }
        int cevap = JOptionPane.showConfirmDialog(this, form, baslik,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (cevap != JOptionPane.OK_OPTION) return null;

        String[] sonuc = new String[alanlar.length];
        for (int i = 0; i < alanlar.length; i++) sonuc[i] = alanlar[i].getText();
        return sonuc;
    }

    private void mesaj(String metin) {
        durumCubugu.setText(metin);
    }
}
