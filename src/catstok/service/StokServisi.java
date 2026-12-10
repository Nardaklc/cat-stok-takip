package catstok.service;

import catstok.model.Urun;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

public class StokServisi {

    public static final String TUM_KATEGORILER = "Tüm Kategoriler";
    private static final Locale TR = Locale.forLanguageTag("tr-TR");

    private final List<Urun> urunler = new ArrayList<>();
    private final Path dosya = Paths.get("stok_verileri.csv");

    public StokServisi() {
        if (Files.exists(dosya)) {
            yukle();
        }
        if (urunler.isEmpty()) {
            ornekVeriler();
            kaydet();
        }
    }

    public Urun ekle(String ad, String kategori, String raf, int adet,
                     int minStok, double fiyat, String tedarikci) {
        int id = urunler.stream().mapToInt(Urun::getId).max().orElse(0) + 1;
        Urun u = new Urun(id, ad, kategori, raf, adet, minStok, fiyat, tedarikci);
        urunler.add(u);
        kaydet();
        return u;
    }

    public void sil(int id) {
        urunler.removeIf(u -> u.getId() == id);
        kaydet();
    }

    public Urun bul(int id) {
        return urunler.stream().filter(u -> u.getId() == id).findFirst().orElse(null);
    }

    public void stokGir(int id, int miktar) {
        Urun u = bul(id);
        if (u == null || miktar <= 0) return;
        u.setAdet(u.getAdet() + miktar);
        if (u.getAdet() > u.getMinStok()) {
            u.setSiparisVerildi(false);
        }
        kaydet();
    }

    public void stokCik(int id, int miktar) {
        Urun u = bul(id);
        if (u == null || miktar <= 0) return;
        if (miktar > u.getAdet()) {
            throw new IllegalArgumentException("Yetersiz stok. Mevcut adet: " + u.getAdet());
        }
        u.setAdet(u.getAdet() - miktar);
        kaydet();
    }

    public int kritikleriSiparisEt() {
        int sayac = 0;
        for (Urun u : urunler) {
            if (u.getAdet() <= u.getMinStok() && !u.isSiparisVerildi()) {
                u.setSiparisVerildi(true);
                sayac++;
            }
        }
        if (sayac > 0) kaydet();
        return sayac;
    }

    public List<Urun> ara(String metin, String kategori) {
        String aranan = metin == null ? "" : metin.trim().toLowerCase(TR);
        return urunler.stream()
                .filter(u -> kategori == null || kategori.equals(TUM_KATEGORILER)
                        || u.getKategori().equals(kategori))
                .filter(u -> aranan.isEmpty() || (u.getAd() + " " + u.getKategori() + " "
                        + u.getRaf() + " " + u.getTedarikci()).toLowerCase(TR).contains(aranan))
                .collect(Collectors.toList());
    }

    public List<String> kategoriler() {
        return urunler.stream().map(Urun::getKategori).distinct().sorted().collect(Collectors.toList());
    }

    public int toplamUrun() {
        return urunler.size();
    }

    public double toplamDeger() {
        return urunler.stream().mapToDouble(Urun::getToplamDeger).sum();
    }

    public long kritikSayisi() {
        return urunler.stream().filter(u -> u.getAdet() > 0 && u.getAdet() <= u.getMinStok()).count();
    }

    public long tukenenSayisi() {
        return urunler.stream().filter(u -> u.getAdet() == 0).count();
    }

    public void csvAktar(Path hedef) throws IOException {
        StringBuilder sb = new StringBuilder("\uFEFF");
        sb.append("ID;Ürün Adı;Kategori;Raf;Adet;Min. Stok;Birim Fiyat;Tedarikçi;Durum\n");
        for (Urun u : urunler) {
            sb.append(u.getId()).append(';')
              .append(temizle(u.getAd())).append(';')
              .append(temizle(u.getKategori())).append(';')
              .append(temizle(u.getRaf())).append(';')
              .append(u.getAdet()).append(';')
              .append(u.getMinStok()).append(';')
              .append(String.format(TR, "%.2f", u.getFiyat())).append(';')
              .append(temizle(u.getTedarikci())).append(';')
              .append(u.getDurum()).append('\n');
        }
        Files.write(hedef, sb.toString().getBytes(StandardCharsets.UTF_8));
    }

    private String temizle(String s) {
        return s.replace(';', ',');
    }

    private void kaydet() {
        List<String> satirlar = new ArrayList<>();
        for (Urun u : urunler) {
            satirlar.add(String.join(";",
                    String.valueOf(u.getId()), temizle(u.getAd()), temizle(u.getKategori()),
                    temizle(u.getRaf()), String.valueOf(u.getAdet()), String.valueOf(u.getMinStok()),
                    String.valueOf(u.getFiyat()), temizle(u.getTedarikci()),
                    String.valueOf(u.isSiparisVerildi())));
        }
        try {
            Files.write(dosya, satirlar, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("Veriler kaydedilemedi: " + e.getMessage());
        }
    }

    private void yukle() {
        try {
            for (String satir : Files.readAllLines(dosya, StandardCharsets.UTF_8)) {
                String[] p = satir.split(";", -1);
                if (p.length < 9) continue;
                Urun u = new Urun(Integer.parseInt(p[0]), p[1], p[2], p[3],
                        Integer.parseInt(p[4]), Integer.parseInt(p[5]),
                        Double.parseDouble(p[6]), p[7]);
                u.setSiparisVerildi(Boolean.parseBoolean(p[8]));
                urunler.add(u);
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Veri dosyası okunamadı: " + e.getMessage());
            urunler.clear();
        }
    }

    private void ornekVeriler() {
        ekleSessiz("Logitech MX Master 3 Mouse", "Çevre Birimleri", "A-01", 34, 10, 2890, "Logitech TR");
        ekleSessiz("Dell 24\" Monitör", "Monitör", "B-03", 8, 10, 6450, "Dell Türkiye");
        ekleSessiz("Kablosuz Klavye", "Çevre Birimleri", "A-04", 52, 15, 1250, "Logitech TR");
        ekleSessiz("HP 85A Toner", "Sarf Malzeme", "C-02", 0, 6, 1890, "HP Distribütör");
        ekleSessiz("A4 Fotokopi Kağıdı (Koli)", "Kırtasiye", "D-01", 120, 40, 780, "Kağıtçı Toptan");
        ekleSessiz("USB-C Hub", "Aksesuar", "A-09", 5, 12, 640, "Ugreen");
        ekleSessiz("Ergonomik Ofis Koltuğu", "Mobilya", "E-02", 14, 5, 7900, "Koltuk Atölyesi");
    }

    private void ekleSessiz(String ad, String kat, String raf, int adet, int min, double fiyat, String ted) {
        urunler.add(new Urun(urunler.size() + 1, ad, kat, raf, adet, min, fiyat, ted));
    }
}
