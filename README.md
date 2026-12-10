# Sudoku

Android için sudoku oyunu (Kotlin + Jetpack Compose).

## Özellikler

- Standart sudoku kuralları; her bulmacanın tek bir çözümü vardır.
- 4 kategori: Basit, Orta, Zor, Çok Zor. Oyun bitince aynı kategoride yeni bulmaca üretilir.
- Tahtanın üstünde kategori, hata sayısı (3 hatada oyun biter), süre ve duraklat düğmesi.
  Duraklatınca tahta bulanıklaşır.
- Tahtanın altında geri al, sil ve 1-9 rakamları; tamamlanan rakam listeden kalkar.
- Seçili rakamın tablodaki tüm tekrarları vurgulanır.
- İstatistik: her kategoride en hızlı süre, oynanan ve kazanılan oyun sayısı.
- Yarım kalan oyun kaydedilir; uygulama açılınca kaldığın yerden devam edebilirsin.

## Derleme

Derleme GitHub Actions'ta yapılır (`.github/workflows/android.yml`). `main` dalına her
gönderimde testler çalışır, APK derlenir ve **Releases** bölümünde `build-<numara>`
sürümü olarak yayınlanır.

Yerelde derlemek için JDK 17 ve Android SDK gerekir:

```
./gradlew testDebugUnitTest assembleRelease
```

Release APK şimdilik debug anahtarıyla imzalanır (telefona doğrudan kurulabilsin diye).
