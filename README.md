# Лаборатори №12: Загварт суурилсан тест ба мини model checker (F.CSA313)

- **Овог, нэр:** Ундрах
- **Оюутны код:** B252270135

## Орчны мэдээлэл

### `java -version`
```text
java version "25.0.2" 2026-01-20 LTS
Java(TM) SE Runtime Environment (build 25.0.2+10-LTS-69)
Java HotSpot(TM) 64-Bit Server VM (build 25.0.2+10-LTS-69, mixed mode, sharing)
```

### `mvn -version`
```text
Apache Maven 3.10.0 (c43a36b8d67be7e0805a411bc0898af1a51f5472)
Maven home: /opt/homebrew/Cellar/maven/3.10.0/libexec
Java version: 27.0.1.0.3, vendor: Homebrew, runtime: /opt/homebrew/Cellar/openjdk/27.0.1.0.3/libexec/openjdk.jdk/Contents/Home
Default locale: en_MN, platform encoding: UTF-8, time zone: Asia/Ulaanbaatar
OS name: "mac os x", version: "26.2", arch: "aarch64", family: "mac"
```

---

## Хэсэг A: Бохь зарагч машины FSM (Mermaid)

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0] / gumballs=n, hasCoin=false
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0] / gumballs=0, hasCoin=false

    IDLE --> READY : insertCoin / hasCoin=true (true)
    IDLE --> IDLE : ejectCoin / өөрчлөлтгүй (false)
    IDLE --> IDLE : turnCrank / өөрчлөлтгүй (false)
    IDLE --> IDLE : refill(n) [n > 0] / gumballs+=n (true)

    READY --> READY : insertCoin / илүү зоос буцаана (false)
    READY --> IDLE : ejectCoin / hasCoin=false (true)
    READY --> IDLE : turnCrank [gumballs > 1] / gumballs--, dispensed++, hasCoin=false (true)
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / gumballs=0, dispensed++, hasCoin=false (true)
    READY --> READY : refill(n) [n > 0] / gumballs+=n (true)

    SOLD_OUT --> SOLD_OUT : insertCoin / зоос буцаана (false)
    SOLD_OUT --> SOLD_OUT : ejectCoin / өөрчлөлтгүй (false)
    SOLD_OUT --> SOLD_OUT : turnCrank / өөрчлөлтгүй (false)
    SOLD_OUT --> IDLE : refill(n) [n > 0] / gumballs+=n (true)
```

---

## Хэсэг B: Шилжилтийн 100% хамралттай тестүүд

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
|---|---|---|---|---|---|
| 1 | `[*]` | `new GumballMachine(n)` | `n > 0` | `IDLE` | `t01_init_withPositiveGumballs_goesToIdle` |
| 2 | `[*]` | `new GumballMachine(n)` | `n == 0` | `SOLD_OUT` | `t02_init_withZeroGumballs_goesToSoldOut` |
| 3 | `IDLE` | `insertCoin` | - | `READY` | `t03_idle_insertCoin_transitionsToReady` |
| 4 | `IDLE` | `ejectCoin` | - | `IDLE` | `t04_idle_ejectCoin_staysIdle` |
| 5 | `IDLE` | `turnCrank` | - | `IDLE` | `t05_idle_turnCrank_staysIdle` |
| 6 | `IDLE` | `refill(n)` | `n > 0` | `IDLE` | `t06_idle_refillPositive_addsGumballsAndStaysIdle` |
| 7 | `READY` | `insertCoin` | - | `READY` | `t07_ready_insertCoin_ignoredAndStaysReady` |
| 8 | `READY` | `ejectCoin` | - | `IDLE` | `t08_ready_ejectCoin_returnsCoinAndTransitionsToIdle` |
| 9 | `READY` | `turnCrank` | `gumballs > 1` | `IDLE` | `t09_ready_turnCrank_withMultipleGumballs_transitionsToIdle` |
| 10 | `READY` | `turnCrank` | `gumballs == 1` | `SOLD_OUT` | `t10_ready_turnCrank_withLastGumball_transitionsToSoldOut` |
| 11 | `READY` | `refill(n)` | `n > 0` | `READY` | `t11_ready_refillPositive_addsGumballsAndStaysReady` |
| 12 | `SOLD_OUT` | `insertCoin` | - | `SOLD_OUT` | `t12_soldOut_insertCoin_ignoredAndStaysSoldOut` |
| 13 | `SOLD_OUT` | `ejectCoin` | - | `SOLD_OUT` | `t13_soldOut_ejectCoin_ignoredAndStaysSoldOut` |
| 14 | `SOLD_OUT` | `turnCrank` | - | `SOLD_OUT` | `t14_soldOut_turnCrank_ignoredAndStaysSoldOut` |
| 15 | `SOLD_OUT` | `refill(n)` | `n > 0` | `IDLE` | `t15_soldOut_refillPositive_addsGumballsAndTransitionsToIdle` |

- **Tests run (`results/mvn-test-B.txt`):** `15` (`14` амжилттай, `1` унасан)
- **Юу батлав ба юу баталж чадсангүй:** Шилжилтийн тестүүд нь ганц алхам бүрийн оролт, гаралтыг шалгаж, энэ шатанд `t10_ready_turnCrank_withLastGumball_transitionsToSoldOut` тест доторх `assertFalse(m.hasCoin())` нь инвариант I3 зөрчигдсөнийг шууд барьсан. Гэвч дан ганц шилжилтийн тестүүд нь олон үйлдэл дараалан хийгдэх үеийн бүх боломжит төлөвийн огторгуй болон инвариантуудыг системтэйгээр бүрэн шалгаж чадахгүй.

---

## Хэсэг C: Мини Bounded Model Checker

- **Нийт шалгасан дараалал (`results/checker-bug.txt`):** `4095`
- **Нийт зөрчлийн тоо:** `196`
- **Хамгийн богино сөрөг жишээ:** `Эхний бохь = 1`, `Дараалал = [insertCoin, turnCrank]` → **Зөрчил:** `I3 (hasCoin <=> READY)`
- **Шинжилгээ:** `GumballMachine.turnCrank()` функц дотор сүүлийн бохийг гаргасны дараа (`gumballs == 0`) төлөвийг `SOLD_OUT` болгосон боловч `hasCoin = false;` болгохыг мартсан байна. Хэсэг B-гийн `t10_ready_turnCrank_withLastGumball_transitionsToSoldOut` тест дотор `assertFalse(m.hasCoin())` шалгалт байсан тул Хэсэг B дээр ч баригдсан (хэрэв зөвхөн `getState()` ба `getGumballs()`-ийг шалгасан бол Хэсэг B ногоон гарч энэ алдааг алдах байсан).

---

## Хэсэг D: Алдааг засах ба дахин баталгаажуулах

### Засварын бодит diff (`git show 5651319 -- src/main`)
```diff
diff --git a/src/main/java/mn/edu/must/sqat/GumballMachine.java b/src/main/java/mn/edu/must/sqat/GumballMachine.java
index f43ac6d..4372a2e 100644
--- a/src/main/java/mn/edu/must/sqat/GumballMachine.java
+++ b/src/main/java/mn/edu/must/sqat/GumballMachine.java
@@ -60,8 +60,8 @@ public class GumballMachine {
         if (state != State.READY) return false;
         gumballs--;
         dispensed++;
+        hasCoin = false;
         if (gumballs > 0) {
-            hasCoin = false;
             state = State.IDLE;
         } else {
             state = State.SOLD_OUT;
```

- **Регресс тест (`regression_lastGumballTurnCrank_resetsHasCoinAndSatisfiesI3`):** Засварын өмнө `results/mvn-test-regression-red.txt` дээр улаан (FAIL), засварын дараа `results/mvn-test-final.txt` дээр ногоон (PASS) болсон.
- **Цэвэр checker гаралт (`results/checker-clean.txt`):** Нийт шалгасан дараалал `4095`, зөрчлийн тоо `0`.
- **Эцсийн тест (`results/mvn-test-final.txt`):** Нийт `17` тест (`16` шилжилтийн болон регресс тест + `1` model checker) бүгд амжилттай.
- **«Гүн 5-д зөрчилгүй» гэдэг нь баталгаа мөн үү?** Bounded model checking нь зөвхөн тухайн сонгосон гүн (5 алхам) болон эхлэл/оролтын утгуудын (`{0, 1, 3}`, `refill(2)`) хүрээнд л инвариант зөрчигдөхгүй болохыг баталдаг. Энэ нь 6 ба түүнээс дээш алхамтай урт дараалал эсвэл шалгагдаагүй өөр оролтын утгууд дээр үүсэх алдааг илрүүлж чадахгүй тул программыг 100% алдаагүй гэсэн туйлын баталгаа болохгүй.

---

## Дүгнэлт

Загварт суурилсан тест (MBT) нь төлөвийн шилжилтийн диаграм дээр үндэслэн шилжилт болон guard нөхцөл бүрийг нэг бүрчлэн нягталж, код спецификацийн дагуу ажиллаж байгаа эсэхийг шалгасан. Харин мини bounded model checker нь хүний урьдчилан таамаглаагүй 4095 богино дарааллыг автоматаар үүсгэж, системийн инвариантууд (I1–I3) ямар ч дарааллын дараа зөрчигдөхгүй байгааг системтэйгээр шалгаж өгсөн. Энэ хоёр арга нь бие биеэ нөхөж, ганц алхмын үйлдлийн алдаа болон олон алхмын дарааллаас үүсэх төлөвийн гажуудлыг хоёуланг нь илрүүлэх боломж олгодог. TLA+ шиг формаль баталгаажуулалтын хэрэгслийн тухайд TLC model checker нь мөн хязгаарлагдмал загвар дээр бүх төлөвийг давж шалгадаг боловч бидний мини checker-ээс хамаагүй том цар хүрээтэй ажилладаг. Тухайлбал, TLC нь олон процесс болон зэрэгцээ ажиллагаа (concurrency), зөвхөн аюулгүй байдлын инвариант төдийгүй амьд байх шинж чанаруудыг (liveness properties) сая сая төлөвийн огторгуйд автоматаар шалгаж чаддаг. Харин төлөвийн тооноос үл хамаарсан хязгааргүй математик баталгааг TLA+-ийн TLAPS (TLA+ Proof System) баталгаажуулагч гүйцэтгэдэг. Иймд жижиг системд өөрсдийн бичсэн хязгаарлагдмал шалгагч хангалттай бол томоохон тархсан системүүдэд TLA+ зэрэг мэргэжлийн хэрэгслүүд зайлшгүй шаардлагатай.
