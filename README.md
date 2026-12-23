# Courier Tracking

Kuryelerin konumlarını alan, Migros mağazalarına girişlerini kaydeden ve toplam gittikleri mesafeyi tutan bir Spring Boot uygulaması.

## Çalıştırma

Java 17 veya üstü yeterli, Maven kurmaya gerek yok.

```bash
docker compose up -d
./mvnw spring-boot:run
```

Windows'ta ikinci komut yerine `.\mvnw.cmd spring-boot:run` kullanılır.

İlk komut Redis'i başlatır ve isteğe bağlıdır. Redis'e bağlanılamazsa veriler uygulama kapanana kadar bellekte tutulur.

Testler için:

```bash
./mvnw test
```

## Swagger

Uygulama açıldıktan sonra endpoint'ler tarayıcıdan denenebilir:

http://localhost:8080/swagger-ui.html

## Endpoint'ler

### POST /couriers/locations

Kuryenin konumunu gönderir.

```json
{
  "courierId": "kurye-1",
  "lat": 40.9923307,
  "lng": 29.1244229,
  "time": "2026-12-22T10:00:00Z"
}
```

Konum alınırsa `202`, eksik veya hatalı bilgi varsa `400` döner. Kuryenin son konumundan daha eski saatli konumlar da `202` döner ama işlenmez.

### GET /couriers/{courierId}/total-distance

Kuryenin toplam gittiği mesafeyi metre olarak döner. Kurye bulunamazsa `404` döner.

```json
{
  "courierId": "kurye-1",
  "totalDistanceMeters": 987.9
}
```

### GET /couriers/{courierId}/store-entrances

Kuryenin mağaza girişlerini listeler. Giriş yoksa boş liste döner.

```json
[
  {
    "courierId": "kurye-1",
    "storeName": "Ataşehir MMM Migros",
    "time": "2026-12-22T10:00:00Z"
  }
]
```

## Mağazaya giriş kuralı

- Kurye mağazanın 100 metre yakınına girince giriş sayılır ve loglanır.
- Çıkıp 1 dakika içinde geri dönerse yeni giriş sayılmaz.
- Mağazadan çıkmadan beklerse tek giriş sayılır.

Mağazalar `src/main/resources/stores.json` dosyasından okunur.

## Kullanılan design pattern'ler

- **Strategy:** Mesafe hesabı `DistanceCalculator` arayüzü üzerinden yapılır.
- **Observer:** Mağazaya girişte bir event yayınlanır, listener bunu loglar ve kaydeder.
- **Repository:** Verinin Redis'te mi bellekte mi tutulduğu servisten gizlenir.
