import java.util.*;

public class part2 {

    enum Atom { NEG, ZERO, POS }

    static final Set<Atom> BOT     = Set.of();
    static final Set<Atom> NEG     = Set.of(Atom.NEG);
    static final Set<Atom> ZERO    = Set.of(Atom.ZERO);
    static final Set<Atom> POS     = Set.of(Atom.POS);
    static final Set<Atom> NONPOS  = Set.of(Atom.NEG, Atom.ZERO);   // ≤0
    static final Set<Atom> NONNEG  = Set.of(Atom.ZERO, Atom.POS);   // ≥0
    static final Set<Atom> NONZERO = Set.of(Atom.NEG, Atom.POS);    // ≠0
    static final Set<Atom> TOP     = Set.of(Atom.NEG, Atom.ZERO, Atom.POS);

    static Set<Atom> lub(Set<Atom> a, Set<Atom> b) {
        EnumSet<Atom> r = EnumSet.noneOf(Atom.class);
        r.addAll(a); r.addAll(b);
        return r;
    }
    static Set<Atom> glb(Set<Atom> a, Set<Atom> b) {
        EnumSet<Atom> r = EnumSet.noneOf(Atom.class);
        for (Atom x : a) if (b.contains(x)) r.add(x);
        return r;
    }
    static Set<Atom> plus(Set<Atom> a, Set<Atom> b) {
        EnumSet<Atom> r = EnumSet.noneOf(Atom.class);
        for (Atom x : a) for (Atom y : b) {
            if (x == Atom.ZERO)      r.add(y);
            else if (y == Atom.ZERO) r.add(x);
            else if (x == y)         r.add(x);
            else { r.add(Atom.NEG); r.add(Atom.ZERO); r.add(Atom.POS); }
        }
        return r;
    }
    static Set<Atom> times(Set<Atom> a, Set<Atom> b) {
        EnumSet<Atom> r = EnumSet.noneOf(Atom.class);
        for (Atom x : a) for (Atom y : b) {
            if (x == Atom.ZERO || y == Atom.ZERO) r.add(Atom.ZERO);
            else if (x == y)                      r.add(Atom.POS);
            else                                  r.add(Atom.NEG); 
        }
        return r;
    }
    static Set<Atom> neg(Set<Atom> a) {
        EnumSet<Atom> r = EnumSet.noneOf(Atom.class);
        for (Atom x : a) {
            if (x == Atom.NEG)       r.add(Atom.POS);
            else if (x == Atom.POS)  r.add(Atom.NEG);
            else                     r.add(Atom.ZERO);
        }
        return r;
    }
    static String fmt(Set<Atom> s) {
        if (s.isEmpty())          return "⊥";
        if (s.equals(NEG))        return "<0";
        if (s.equals(ZERO))       return "=0";
        if (s.equals(POS))        return ">0";
        if (s.equals(NONPOS))     return "≤0";
        if (s.equals(NONNEG))     return "≥0";
        if (s.equals(NONZERO))    return "≠0";
        return "любой";
    }

    static void log(String point, Map<String, Set<Atom>> st) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Set<Atom>> e : st.entrySet())
            sb.append(e.getKey()).append('=').append(fmt(e.getValue())).append("  ");
        System.out.printf("%-34s %s%n", point + ":", sb.toString().trim());
    }


    public static int analyze(int x, int y) {
        int a = x + y;
        int b = x * y;
        if (a > 0) {
            b = b + 1;
        } else {
            b = b - 1;
        }
        int c = a * b;
        int d = c + a;
        int e = d * b;
        int f = e - c;
        int g = f + d;
        int h = g * e;
        int k = h - f;
        if (c < 0) {
            c = -c;
        }
        return c;
    }


    public static void main(String[] args) {
        Map<String, Set<Atom>> st = new TreeMap<>();
        st.put("x", POS);
        st.put("y", NEG);
        log("начало", st);

        st.put("a", plus(st.get("x"), st.get("y")));
        log("1: a = x + y", st);

        st.put("b", times(st.get("x"), st.get("y")));
        log("2: b = x * y", st);

        Set<Atom> aThen = glb(st.get("a"), POS);
        Set<Atom> aElse = glb(st.get("a"), NONPOS);
        Set<Atom> bThen = aThen.isEmpty() ? BOT : plus(st.get("b"), POS); // b+1
        Set<Atom> bElse = aElse.isEmpty() ? BOT : plus(st.get("b"), NEG); // b-1
        System.out.println("   then (a>0): a=" + fmt(aThen) + "  b=" + fmt(bThen)
                + (aThen.isEmpty() ? "  [недостижимо]" : ""));
        System.out.println("   else (a≤0): a=" + fmt(aElse) + "  b=" + fmt(bElse)
                + (aElse.isEmpty() ? "  [недостижимо]" : ""));
        st.put("a", lub(aThen, aElse));
        st.put("b", lub(bThen, bElse));
        log("после if (a>0), слияние", st);

        st.put("c", times(st.get("a"), st.get("b")));
        log("8: c = a * b", st);

        st.put("d", plus(st.get("c"), st.get("a")));
        log("9: d = c + a", st);

        st.put("e", times(st.get("d"), st.get("b")));
        log("10: e = d * b", st);

        st.put("f", plus(st.get("e"), neg(st.get("c"))));
        log("11: f = e - c", st);

        st.put("g", plus(st.get("f"), st.get("d")));
        log("12: g = f + d", st);

        st.put("h", times(st.get("g"), st.get("e")));
        log("13: h = g * e", st);

        st.put("k", plus(st.get("h"), neg(st.get("f"))));
        log("14: k = h - f", st);

        Set<Atom> cThen = glb(st.get("c"), NEG);
        Set<Atom> cElse = glb(st.get("c"), NONNEG);
        Set<Atom> cThenRes = cThen.isEmpty() ? BOT : neg(cThen);
        System.out.println("   then (c<0): c=" + fmt(cThenRes)
                + (cThen.isEmpty() ? "  [недостижимо]" : ""));
        System.out.println("   else (c≥0): c=" + fmt(cElse)
                + (cElse.isEmpty() ? "  [недостижимо]" : ""));
        st.put("c", lub(cThenRes, cElse));
        log("после if (c<0), слияние", st);

        System.out.println();
        System.out.println("ИТОГ: возвращаемое значение c — " + fmt(st.get("c")));
        System.out.println("Анализируемые переменные: " + st.keySet());
        System.out.println("Количество переменных: " + st.size());
        checkConcretely();
    }


    static void checkConcretely() {
        Random rnd = new Random(42);
        boolean ok = true;
        for (int i = 0; i < 100_000; i++) {
            int x = rnd.nextInt(2001) - 1000;
            int y = rnd.nextInt(2001) - 1000;
            if (analyze(x, y) < 0) { ok = false; break; }
        }
        System.out.println("Конкретная проверка (100000 случайных пар): "
                + (ok ? "результат всегда ≥ 0 — совпадает с абстрактным выводом"
                      : "НАЙДЕНО ОПРОВЕРЖЕНИЕ"));
    }
}