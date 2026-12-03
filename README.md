# Лаборатори №12: Загварт суурилсан тест ба мини model checker (F.CSA313)

- **Овог, нэр:** Ундрах
- **Оюутны код:** B252270135

## Орчны мэдээлэл

### `java -version`
```text
java version "25.0.2" 2026-01-20 LTS
Java(TM) SE Runtime Environment (build 25.0.2+10-LTS-69)
Java HotSpot(TM) 64-Bit Server VM (build 25.0.2+10-LTS-69, mixed mode, sharing)
Apache Maven 3.10.0 (c43a36b8d67be7e0805a411bc0898af1a51f5472)
Maven home: /opt/homebrew/Cellar/maven/3.10.0/libexec
Java version: 27.0.1.0.3, vendor: Homebrew, runtime: /opt/homebrew/Cellar/openjdk/27.0.1.0.3/libexec/openjdk.jdk/Contents/Home
Default locale: en_MN, platform encoding: UTF-8, time zone: Asia/Ulaanbaatar
OS name: "mac os x", version: "26.2", arch: "aarch64", family: "mac"
Хэсэг A: Бохь зарагч машины FSM (Mermaid)
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0] / gumballs=n, hasCoin=false
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0] / gumballs=0, hasCoin=false

    %% IDLE төлөвийн шилжилтүүд (4)
    IDLE --> READY : insertCoin / hasCoin=true (true)
    IDLE --> IDLE : ejectCoin / өөрчлөлтгүй (false)
    IDLE --> IDLE : turnCrank / өөрчлөлтгүй (false)
    IDLE --> IDLE : refill(n) [n > 0] / gumballs+=n (true)

    %% READY төлөвийн шилжилтүүд (5)
    READY --> READY : insertCoin / илүү зоос буцаана (false)
    READY --> IDLE : ejectCoin / hasCoin=false (true)
    READY --> IDLE : turnCrank [gumballs > 1] / gumballs--, dispensed++, hasCoin=false (true)
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / gumballs=0, dispensed++, hasCoin=false (true)
    READY --> READY : refill(n) [n > 0] / gumballs+=n (true)

    %% SOLD_OUT төлөвийн шилжилтүүд (4)
    SOLD_OUT --> SOLD_OUT : insertCoin / зоос буцаана (false)
    SOLD_OUT --> SOLD_OUT : ejectCoin / өөрчлөлтгүй (false)
    SOLD_OUT --> SOLD_OUT : turnCrank / өөрчлөлтгүй (false)
    SOLD_OUT --> IDLE : refill(n) [n > 0] / gumballs+=n (true)
Хэсэг B — Шилжилтийн 100% хамралттай тестүүд (Commit №3)

Одоо эхлэлийн 2 + үндсэн 13 = нийт 15 шилжилт бүрд зориулсан тусдаа тестүүдтэй `GumballMachineTest.java`-г үүсгээд, `mvn clean test`-ийг ажиллуулж гаралтыг `results/mvn-test-B.txt` файлд хадгалъя.

Доорх командыг хуулж ажиллуулна уу:

```bash
mkdir -p src/test/java/mn/edu/must/sqat

cat << 'EOF' > src/test/java/mn/edu/must/sqat/GumballMachineTest.java
package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static mn.edu.must.sqat.GumballMachine.State.*;

class GumballMachineTest {

    // Эхлэлийн 2 шилжилт
    @Test
    void t01_init_withPositiveGumballs_goesToIdle() {
        GumballMachine m = new GumballMachine(3);
        assertEquals(IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertFalse(m.hasCoin());
    }

    @Test
    void t02_init_withZeroGumballs_goesToSoldOut() {
        GumballMachine m = new GumballMachine(0);
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertFalse(m.hasCoin());
    }

    // IDLE төлөвийн 4 шилжилт
    @Test
    void t03_idle_insertCoin_transitionsToReady() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.insertCoin());
        assertEquals(READY, m.getState());
        assertTrue(m.hasCoin());
    }

    @Test
    void t04_idle_ejectCoin_staysIdle() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.ejectCoin());
        assertEquals(IDLE, m.getState());
        assertFalse(m.hasCoin());
    }

    @Test
    void t05_idle_turnCrank_staysIdle() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.turnCrank());
        assertEquals(IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void t06_idle_refillPositive_addsGumballsAndStaysIdle() {
        GumballMachine m = new GumballMachine(2);
        assertTrue(m.refill(3));
        assertEquals(IDLE, m.getState());
        assertEquals(5, m.getGumballs());
    }

    // READY төлөвийн 5 шилжилт
    @Test
    void t07_ready_insertCoin_ignoredAndStaysReady() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();
        assertFalse(m.insertCoin());
        assertEquals(READY, m.getState());
        assertTrue(m.hasCoin());
    }

    @Test
    void t08_ready_ejectCoin_returnsCoinAndTransitionsToIdle() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();
        assertTrue(m.ejectCoin());
        assertEquals(IDLE, m.getState());
        assertFalse(m.hasCoin());
    }

    @Test
    void t09_ready_turnCrank_withMultipleGumballs_transitionsToIdle() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();
        assertTrue(m.turnCrank());
        assertEquals(IDLE, m.getState());
        assertEquals(2, m.getGumballs());
        assertEquals(1, m.getDispensed());
        assertFalse(m.hasCoin());
    }

    @Test
    void t10_ready_turnCrank_withLastGumball_transitionsToSoldOut() {
        GumballMachine m = new GumballMachine(1);
        m.insertCoin();
        assertTrue(m.turnCrank());
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(1, m.getDispensed());
        assertFalse(m.hasCoin());
    }

    @Test
    void t11_ready_refillPositive_addsGumballsAndStaysReady() {
        GumballMachine m = new GumballMachine(2);
        m.insertCoin();
        assertTrue(m.refill(3));
        assertEquals(READY, m.getState());
        assertEquals(5, m.getGumballs());
        assertTrue(m.hasCoin());
    }

    // SOLD_OUT төлөвийн 4 шилжилт
    @Test
    void t12_soldOut_insertCoin_ignoredAndStaysSoldOut() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.insertCoin());
        assertEquals(SOLD_OUT, m.getState());
        assertFalse(m.hasCoin());
    }

    @Test
    void t13_soldOut_ejectCoin_ignoredAndStaysSoldOut() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.ejectCoin());
        assertEquals(SOLD_OUT, m.getState());
        assertFalse(m.hasCoin());
    }

    @Test
    void t14_soldOut_turnCrank_ignoredAndStaysSoldOut() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.turnCrank());
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void t15_soldOut_refillPositive_addsGumballsAndTransitionsToIdle() {
        GumballMachine m = new GumballMachine(0);
        assertTrue(m.refill(4));
        assertEquals(IDLE, m.getState());
        assertEquals(4, m.getGumballs());
        assertFalse(m.hasCoin());
    }
}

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
- **Юу батлав ба юу баталж чадсангүй:** Шилжилтийн тестүүд нь ганц алхам бүрийн оролт, гаралтыг шалгаж, энэ шатанд `t10_ready_turnCrank_withLastGumball_transitionsToSoldOut` тест доторх `assertFalse(m.hasCoin())` нь инвариант I3 зөрчигдсөнийг шууд барьсан. Гэвч дан ганц шилжилтийн тестүүд нь олон үйлдэл дараалан хийгдэх үеийн бүх боломжит төлөвийн огторгуйг бүрэн шалгаж чадахгүй.

---

## Хэсэг C: Мини Bounded Model Checker

- **Нийт шалгасан дараалал (`results/checker-bug.txt`):** `4095`
- **Нийт зөрчлийн тоо:** `196`
- **Хамгийн богино сөрөг жишээ:** `Эхний бохь = 1`, `Дараалал = [insertCoin, turnCrank]` → **Зөрчил:** `I3 (hasCoin <=> READY)`
- **Шинжилгээ:** `GumballMachine.turnCrank()` функц дотор сүүлийн бохийг гаргасны дараа (`gumballs == 0`) төлөвийг `SOLD_OUT` болгосон боловч `hasCoin = false;` болгохыг мартсан байна. Хэсэг B-гийн `t10_ready_turnCrank_withLastGumball_transitionsToSoldOut` тест дотор `assertFalse(m.hasCoin())` шалгалт байсан тул Хэсэг B дээр ч мөн баригдсан (хэрэв зөвхөн `getState()` ба `getGumballs()`-ийг шалгасан бол Хэсэг B ногоон гарч алдааг алдах байсан).

---

## Хэсэг D: Алдааг засах ба дахин баталгаажуулах

### Засварын diff (`git diff`)
```diff
-        if (gumballs > 0) {
-            hasCoin = false;
-            state = State.IDLE;
-        } else {
-            state = State.SOLD_OUT;
-        }
+        hasCoin = false;
+        if (gumballs > 0) {
+            state = State.IDLE;
+        } else {
+            state = State.SOLD_OUT;
+        }
```

- **Регресс тест (`regression_lastGumballTurnCrank_resetsHasCoinAndSatisfiesI3`):** Засварын өмнө `results/mvn-test-regression-red.txt` дээр улаан (FAIL), засварын дараа `results/mvn-test-final.txt` дээр ногоон (PASS) болсон.
- **Цэвэр checker гаралт (`results/checker-clean.txt`):** Нийт шалгасан дараалал `4095`, зөрчлийн тоо `0`.
- **Эцсийн тест (`results/mvn-test-final.txt`):** Нийт `17` тест (`16` шилжилтийн болон регресс тест + `1` model checker) бүгд амжилттай.
- **«Гүн 5-д зөрчилгүй» гэдэг нь баталгаа мөн үү?** Bounded model checking нь зөвхөн тухайн сонгосон гүн (5 алхам) болон эхлэл/оролтын утгуудын (`{0, 1, 3}`, `refill(2)`) хүрээнд л алдаагүй болохыг баталдаг. Энэ нь 6 ба түүнээс дээш алхамтай урт дараалал эсвэл шалгагдаагүй өөр оролтын утгууд дээр үүсэх алдааг илрүүлж чадахгүй тул программыг 100% алдаагүй гэсэн туйлын баталгаа болохгүй.

---

## Дүгнэлт

1. **Загвараас тест гаргах vs Инвариант шалгах:** Загварт суурилсан тест (MBT) нь FSM-ийн бүх шилжилт болон guard нөхцөлүүдийг нэг бүрчлэн нягталж, код спецификацийн дагуу ажиллаж байгаа эсэхийг баталгаажуулсан. Харин мини bounded model checker нь хүний урьдчилан таамаглаагүй 4095 төрлийн дарааллыг автоматаар үүсгэж, системийн инвариантууд (I1–I3) ямар ч үед зөрчигдөхгүй байгааг системтэйгээр шалгаж өгсөн. Эдгээр хоёр арга нь бие биеэ нөхөж, ганц алхмын логик алдаа болон олон алхмын дарааллаас үүсэх төлөвийн гажуудлыг хоёуланг нь илрүүлэх боломж олгодог.
2. **TLA+ шиг хэрэгсэл энэ лабын аль хэсгийг «том» болгодог вэ?** Бидний бичсэн мини checker нь зөвхөн гүн 5 хүртэлх цөөн төлөвтэй дарааллыг шалгасан бол TLA+ зэрэг формаль спецификаци ба model checking хэрэгслүүд нь хязгааргүй төлөвийн огторгуй, олон зэрэгцээ ажиллах процесс (concurrency), мөн зөвхөн аюулгүй байдлын инвариант төдийгүй амьд байх шинж чанаруудыг (liveness properties) математикийн түвшинд бүрэн баталгаажуулдгаараа цар хүрээг нь асар том болгодог.
