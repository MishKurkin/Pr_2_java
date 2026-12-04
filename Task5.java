import java.util.*;
import java.util.function.Consumer;

/** Задание 5: сравнение ArrayList и LinkedList (вставка, удаление, добавление, поиск). */
public class Task5 {
    static final int N = 50_000;   // размер коллекции
    static final int OPS = 20_000; // число операций для "дорогих" сценариев
    static final int RUNS = 5;     // повторов (берём медиану)

    static long time(Runnable r) {
        long t = System.nanoTime();
        r.run();
        return System.nanoTime() - t;
    }

    static long median(Runnable setup, Consumer<Void> unused, Runnable body) {
        long[] t = new long[RUNS];
        for (int i = 0; i < RUNS; i++) { setup.run(); t[i] = time(body); }
        Arrays.sort(t);
        return t[RUNS / 2];
    }

    static List<Integer> filled(List<Integer> l) {
        l.clear();
        for (int i = 0; i < N; i++) l.add(i);
        return l;
    }

    static void row(String op, long a, long l) {
        System.out.printf("%-42s %12.3f %12.3f   %s%n", op, a / 1e6, l / 1e6,
                a < l ? "ArrayList x" + String.format("%.1f", (double) l / a)
                      : "LinkedList x" + String.format("%.1f", (double) a / l));
    }

    static void bench(String op, List<Integer> al, List<Integer> ll, boolean prefill, Runnable[] bodies) {
        long a = median(() -> { if (prefill) filled(al); else al.clear(); }, null, bodies[0]);
        long l = median(() -> { if (prefill) filled(ll); else ll.clear(); }, null, bodies[1]);
        row(op, a, l);
    }

    public static void main(String[] args) {
        List<Integer> al = new ArrayList<>();
        List<Integer> ll = new LinkedList<>();
        Random rnd = new Random(42);

        // прогрев JIT
        for (int i = 0; i < 3; i++) { filled(al); filled(ll); al.contains(-1); ll.contains(-1); }

        System.out.printf("N = %d, операций в сценарии = %d, повторов = %d (медиана), время в мс%n", N, OPS, RUNS);
        System.out.printf("%-42s %12s %12s   %s%n", "Операция", "ArrayList", "LinkedList", "Быстрее");

        bench("Добавление N элементов в конец", al, ll, false,
                new Runnable[]{ () -> { for (int i = 0; i < N; i++) al.add(i); },
                                () -> { for (int i = 0; i < N; i++) ll.add(i); } });

        bench("Вставка в начало (add(0,x)), OPS раз", al, ll, true,
                new Runnable[]{ () -> { for (int i = 0; i < OPS; i++) al.add(0, i); },
                                () -> { for (int i = 0; i < OPS; i++) ll.add(0, i); } });

        bench("Вставка в середину (add(size/2,x)), OPS раз", al, ll, true,
                new Runnable[]{ () -> { for (int i = 0; i < OPS; i++) al.add(al.size() / 2, i); },
                                () -> { for (int i = 0; i < OPS; i++) ll.add(ll.size() / 2, i); } });

        bench("Вставка в конец (add(size,x)), OPS раз", al, ll, true,
                new Runnable[]{ () -> { for (int i = 0; i < OPS; i++) al.add(al.size(), i); },
                                () -> { for (int i = 0; i < OPS; i++) ll.add(ll.size(), i); } });

        bench("Удаление из начала (remove(0)), OPS раз", al, ll, true,
                new Runnable[]{ () -> { for (int i = 0; i < OPS; i++) al.remove(0); },
                                () -> { for (int i = 0; i < OPS; i++) ll.remove(0); } });

        bench("Удаление из середины, OPS раз", al, ll, true,
                new Runnable[]{ () -> { for (int i = 0; i < OPS; i++) al.remove(al.size() / 2); },
                                () -> { for (int i = 0; i < OPS; i++) ll.remove(ll.size() / 2); } });

        bench("Удаление с конца, OPS раз", al, ll, true,
                new Runnable[]{ () -> { for (int i = 0; i < OPS; i++) al.remove(al.size() - 1); },
                                () -> { for (int i = 0; i < OPS; i++) ll.remove(ll.size() - 1); } });

        int[] idx = new int[OPS];
        for (int i = 0; i < OPS; i++) idx[i] = rnd.nextInt(N);
        long sink[] = new long[1];
        bench("Доступ по индексу get(i), OPS случайных", al, ll, true,
                new Runnable[]{ () -> { long s = 0; for (int i : idx) s += al.get(i); sink[0] += s; },
                                () -> { long s = 0; for (int i : idx) s += ll.get(i); sink[0] += s; } });

        // поиск по значению: contains/indexOf для случайных значений
        bench("Поиск по значению indexOf(x), 2000 раз", al, ll, true,
                new Runnable[]{ () -> { long s = 0; for (int i = 0; i < 2000; i++) s += al.indexOf(idx[i]); sink[0] += s; },
                                () -> { long s = 0; for (int i = 0; i < 2000; i++) s += ll.indexOf(idx[i]); sink[0] += s; } });

        // поиск по образцу: коллекции строк, ищем элементы, содержащие подстроку
        List<String> sa = new ArrayList<>(), sl = new LinkedList<>();
        for (int i = 0; i < N; i++) { String s = "item-" + i; sa.add(s); sl.add(s); }
        long pa = median(() -> {}, null, () -> { int c = 0; for (String s : sa) if (s.contains("77")) c++; sink[0] += c; });
        long pl = median(() -> {}, null, () -> { int c = 0; for (String s : sl) if (s.contains("77")) c++; sink[0] += c; });
        row("Поиск по образцу (строки, contains(\"77\"))", pa, pl);

        System.out.println("(контрольная сумма: " + sink[0] + ")");
    }
}
