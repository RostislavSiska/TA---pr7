import java.util.*;

public class part2 {

    // ===================== абстрактный домен =====================
    enum Atom { NEG, ZERO, POS }

    static final Set<Atom> BOT     = Set.of();
    static final Set<Atom> NEG     = Set.of(Atom.NEG);
    static final Set<Atom> ZERO    = Set.of(Atom.ZERO);
    static final Set<Atom> POS     = Set.of(Atom.POS);
    static final Set<Atom> NONPOS  = Set.of(Atom.NEG, Atom.ZERO);   // ≤0
    static final Set<Atom> NONNEG  = Set.of(Atom.ZERO, Atom.POS);   // ≥0
    static final Set<Atom> NONZERO = Set.of(Atom.NEG, Atom.POS);    // ≠0
    static final Set<Atom> TOP     = Set.of(Atom.NEG, Atom.ZERO, Atom.POS);

    // ===================== операции домена =====================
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
            else if (x == y)         r.add(x);                 // Neg+Neg, Pos+Pos
            else { r.add(Atom.NEG); r.add(Atom.ZERO); r.add(Atom.POS); } // +/− = TOP
        }
        return r;
    }
    static Set<Atom> times(Set<Atom> a, Set<Atom> b) {
        EnumSet<Atom> r = EnumSet.noneOf(Atom.class);
        for (Atom x : a) for (Atom y : b) {
            if (x == Atom.ZERO || y == Atom.ZERO) r.add(Atom.ZERO);
            else if (x == y)                      r.add(Atom.POS);  // Neg*Neg, Pos*Pos
            else                                  r.add(Atom.NEG);  // Neg*Pos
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

    // ===================== общий анализатор =====================
    static void log(String point, Map<String, Set<Atom>> st) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Set<Atom>> e : st.entrySet())
            sb.append(e.getKey()).append('=').append(fmt(e.getValue())).append("  ");
        System.out.printf("%-32s %s%n", point + ":", sb.toString().trim());
    }

    /** Прогоняет абстрактную интерпретацию процедуры analyze при заданных x0, y0. */
    static Set<Atom> runAnalysis(Set<Atom> x0, Set<Atom> y0, boolean verbose) {
        Map<String, Set<Atom>> st = new TreeMap<>();
        st.put("x", x0); st.put("y", y0);
        if (verbose) log("начало", st);

        // стр.1: a = x + y
        st.put("a", plus(st.get("x"), st.get("y")));
        if (verbose) log("1: a = x + y", st);

        // стр.2: b = x * y
        st.put("b", times(st.get("x"), st.get("y")));
        if (verbose) log("2: b = x * y", st);

        // стр.3: if (a > 0)
        Set<Atom> aThen = glb(st.get("a"), POS);
        Set<Atom> aElse = glb(st.get("a"), NONPOS);
        Set<Atom> bThen = aThen.isEmpty() ? BOT : plus(st.get("b"), POS); // b+1
        Set<Atom> bElse = aElse.isEmpty() ? BOT : plus(st.get("b"), NEG); // b-1

        if (verbose) {
            System.out.println("   then (a>0): a=" + fmt(aThen) + "  b=" + fmt(bThen)
                    + (aThen.isEmpty() ? "  [недостижимо]" : ""));
            System.out.println("   else (a≤0): a=" + fmt(aElse) + "  b=" + fmt(bElse)
                    + (aElse.isEmpty() ? "  [недостижимо]" : ""));
        }

        st.put("a", lub(aThen, aElse));
        st.put("b", lub(bThen, bElse));
        if (verbose) log("после if (a>0), слияние", st);

        // стр.7: c = a * b
        st.put("c", times(st.get("a"), st.get("b")));
        if (verbose) log("7: c = a * b", st);

        // стр.8: if (c < 0)
        Set<Atom> cThen = glb(st.get("c"), NEG);
        Set<Atom> cElse = glb(st.get("c"), NONNEG);
        Set<Atom> cThenRes = cThen.isEmpty() ? BOT : neg(cThen);          // c = -c

        if (verbose) {
            System.out.println("   then (c<0): c=" + fmt(cThenRes)
                    + (cThen.isEmpty() ? "  [недостижимо]" : ""));
            System.out.println("   else (c≥0): c=" + fmt(cElse)
                    + (cElse.isEmpty() ? "  [недостижимо]" : ""));
        }

        st.put("c", lub(cThenRes, cElse));
        if (verbose) log("после if (c<0), слияние", st);

        Set<Atom> result = st.get("c");
        if (verbose) System.out.println("ИТОГ: c — " + fmt(result) + "\n");
        return result;
    }

    // ===================== конкретная процедура (та же, что в части 2) =====================
    static int analyze(int x, int y) {
        int a = x + y;
        int b = x * y;
        if (a > 0) b = b + 1;
        else       b = b - 1;
        int c = a * b;
        if (c < 0) c = -c;
        return c;
    }

    // ===================== генератор конкретных значений из абстрактного =====================
    static int randomMatching(Set<Atom> s, Random rnd) {
        List<Atom> atoms = new ArrayList<>(s);
        Atom a = atoms.get(rnd.nextInt(atoms.size()));
        switch (a) {
            case NEG:  return -1 - rnd.nextInt(1000);
            case ZERO: return 0;
            default:   return  1 + rnd.nextInt(1000);
        }
    }
    static Set<Atom> signOf(int c) {
        if (c < 0) return NEG;
        if (c == 0) return ZERO;
        return POS;
    }

    // ===================== main =====================
    public static void main(String[] args) {
        Object[][] cases = {
                {"x>0, y>0",                POS,     POS},
                {"x<0, y<0",                NEG,     NEG},
                {"x>0, y<0",                POS,     NEG},
                {"x=0, y=0",                ZERO,    ZERO},
                {"x>0, y=0",                POS,     ZERO},
                {"x<0, y=0",                NEG,     ZERO},
                {"x=0, y>0",                ZERO,    POS},
                {"x=0, y<0",                ZERO,    NEG},
                {"x≥0, y≥0",                NONNEG,  NONNEG},
                {"x≤0, y≤0",                NONPOS,  NONPOS},
                {"x=0, y любой",            ZERO,    TOP},
                {"x≠0, y≠0",                NONZERO, NONZERO},
        };

        // --- 3 подробные трассы ---
        System.out.println("========== ПОДРОБНЫЕ ТРАССЫ ==========\n");
        runAnalysis(POS, POS, true);
        runAnalysis(NEG, NEG, true);
        runAnalysis(NONPOS, NONPOS, true);

        // --- сводная таблица + конкретная проверка ---
        System.out.println("========== СВОДНАЯ ТАБЛИЦА ==========");
        System.out.printf("%-22s %-8s %-10s %s%n",
                "Начальное состояние", "Итог c", "Проверка", "Комментарий");
        System.out.println("------------------------------------------------------------------");

        Random rnd = new Random(42);
        for (Object[] c : cases) {
            String label = (String) c[0];
            Set<Atom> x0 = (Set<Atom>) c[1], y0 = (Set<Atom>) c[2];
            Set<Atom> res = runAnalysis(x0, y0, false);

            // soundness-проверка: конкретный результат ⊆ абстрактного
            boolean ok = true;
            for (int i = 0; i < 5000; i++) {
                int x = randomMatching(x0, rnd);
                int y = randomMatching(y0, rnd);
                if (!res.containsAll(signOf(analyze(x, y)))) { ok = false; break; }
            }

            String comment =
                    res.equals(POS)    ? "всегда >0" :
                    res.equals(ZERO)   ? "всегда =0" :
                    res.equals(NONNEG) ? "всегда ≥0" : "";

            System.out.printf("%-22s %-8s %-10s %s%n",
                    label, fmt(res), ok ? "OK" : "FAIL", comment);
        }
    }
}