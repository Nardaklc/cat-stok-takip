package catstok.model;

public class Urun {

    public static final String YETERLI = "Yeterli";
    public static final String KRITIK = "Kritik";
    public static final String TUKENDI = "Tükendi";
    public static final String SIPARIS = "Sipariş Verildi";

    private final int id;
    private String ad;
    private String kategori;
    private String raf;
    private int adet;
    private int minStok;
    private double fiyat;
    private String tedarikci;
    private boolean siparisVerildi;

    public Urun(int id, String ad, String kategori, String raf, int adet,
                int minStok, double fiyat, String tedarikci) {
        this.id = id;
        this.ad = ad;
        this.kategori = kategori;
        this.raf = raf;
        this.adet = adet;
        this.minStok = minStok;
        this.fiyat = fiyat;
        this.tedarikci = tedarikci;
    }

    public String getDurum() {
        if (adet <= minStok && siparisVerildi) return SIPARIS;
        if (adet == 0) return TUKENDI;
        if (adet <= minStok) return KRITIK;
        return YETERLI;
    }

    public double getToplamDeger() {
        return adet * fiyat;
    }

    public int getId() { return id; }
    public String getAd() { return ad; }
    public String getKategori() { return kategori; }
    public String getRaf() { return raf; }
    public int getAdet() { return adet; }
    public int getMinStok() { return minStok; }
    public double getFiyat() { return fiyat; }
    public String getTedarikci() { return tedarikci; }
    public boolean isSiparisVerildi() { return siparisVerildi; }

    public void setAdet(int adet) { this.adet = adet; }
    public void setSiparisVerildi(boolean siparisVerildi) { this.siparisVerildi = siparisVerildi; }
}
