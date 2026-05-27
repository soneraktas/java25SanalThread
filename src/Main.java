/*
Özetle
Timer ve TimerTask yapısı Java 25'te "legacy" (miras) olarak kabul edilir. Kodunuz çalışır, ancak
sanal thread'lerin (Project Loom) gücünden yararlanmaz. Eğer robotik veya yazılım geliştirme
kulübündeki projelerinizde modern bir yapı kurmak isterseniz, ScheduledExecutorService
yapısına geçmeniz hem hata yönetimi hem de ölçeklenebilirlik açısından çok daha profesyonel
olacaktır.
 */

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

void main() {
    // Sanal thread'leri destekleyen bir executor oluşturabiliriz
    // Not: Zamanlanmış görevler için özel bir ScheduledExecutor kullanılır

    try (ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor()) {
        // JavaFX Timeline benzeri her saniye çalışan görev
        executor.scheduleAtFixedRate(() -> {
            System.out.println("Saniye geçti...");
        }, 0, 1, TimeUnit.SECONDS);

        // Ana döngümüz (Virtual Thread içinde de çalıştırılabilir)
        Thread.ofVirtual().start(() -> {
            while (true) {
                // İş mantığı burada akar
                System.out.println("sonsuz döngü devam ediyor");
            }//end while
        });
    }//end try


}//end main



/*
3. Neden ScheduledExecutorService Tercih Etmelisiniz?
Özetle
Timer ve TimerTask yapısı Java 25'te "legacy" (miras) olarak kabul edilir. Kodunuz çalışır, ancak
sanal thread'lerin (Project Loom) gücünden yararlanmaz. Eğer robotik veya yazılım geliştirme
kulübündeki projelerinizde modern bir yapı kurmak isterseniz, ScheduledExecutorService
yapısına geçmeniz hem hata yönetimi hem de ölçeklenebilirlik açısından çok daha profesyonel
olacaktır.
Sanal Thread Uyumu: Timer , içsel olarak platform thread (işletim sistemi thread'i) kullanacak
şekilde tasarlanmıştır. Sanal thread'lerin getirdiği "milyonlarca thread oluşturabilme" ve
"bloklanınca kaynak tüketmeme" avantajlarından doğrudan faydalanamaz.
Hata Toleransı: TimerTask içinde bir RuntimeException oluşursa, Timer thread'i ölür ve
tüm zamanlayıcı durur. Modern Java standartlarında bu oldukça riskli bir yaklaşımdır.
Java
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
public class ModernZamanlayici {
public static void main(String[] args) {
// Sanal thread'leri destekleyen bir executor oluşturabiliriz
// Not: Zamanlanmış görevler için özel bir ScheduledExecutor kullanılır
try (ScheduledExecutorService executor =
Executors.newSingleThreadScheduledExecutor()) {
// JavaFX Timeline benzeri her saniye çalışan görev
executor.scheduleAtFixedRate(() -> {
System.out.println("Saniye geçti...");
}, 0, 1, TimeUnit.SECONDS);
// Ana döngümüz (Virtual Thread içinde de çalıştırılabilir)
Thread.ofVirtual().start(() -> {
while (true) {
// İş mantığı burada akar
}
});
}
}
}
Özellik Timer / TimerTask ScheduledExecutorService (Java
25 Önerilen)
Thread Yapısı Tek bir Platform Thread. Esnek (Fixed, Cached veya Sanal
uyumlu).
Hata Yönetimi Bir görev hata verirse her şey
durur.
Bir görev hata verse de diğerleri
devam eder.
Zamanlama Sadece duvar saati zamanı. Görevlerin ne kadar sürdüğünü
hesaba katan hassas zamanlama.
Sanal Thread Desteklemez. Executors.newScheduledThrea
dPool(n,
Thread.ofVirtual().factory(
)) ile tam uyum.

 */
