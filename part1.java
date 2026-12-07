/**
 * Часть 1. Вычислитель f(x, y) = x * (y + 1)
 * исключительно средствами примитивной рекурсии,
 * расширенной на отрицательные значения (симметричное следование).
 *
 * Схемы:
 *   add(x, 0)   = x
 *   add(x, y+1) = add(x, y) + 1        (y >= 0)
 *   add(x, y-1) = add(x, y) - 1        (y < 0, симметрия)
 *
 *   mul(x, 0)   = 0
 *   mul(x, y+1) = add(mul(x, y), x)    (y >= 0)
 *   mul(x, -k)  = -mul(x, k)           (y < 0)
 *
 *   f(x, y)     = mul(x, add(y, 1))
 */
public class part1 {

    // Сложение целых чисел: примитивная рекурсия + симметрия для y < 0
    public static int add(int x, int y) {
        if (y == 0) return x;                            // база рекурсии
        if (y > 0)  return Math.addExact(add(x, y - 1), 1);      // S(add)
        return Math.subtractExact(add(x, y + 1), 1);     // симметричный шаг
    }

    
    // Умножение целых чисел: примитивная рекурсия через add
    public static int mul(int x, int y) {
        if (y == 0) return 0;                            // база рекурсии
        if (y > 0)  return Math.addExact(mul(x, y - 1), x);      // add(mul,x)
        if (y == Integer.MIN_VALUE)                      // -y не представим в int
            throw new ArithmeticException("переполнение: -Integer.MIN_VALUE");
        return Math.negateExact(mul(x, -y));             // x*(-k) = -(x*k)
    }


    // Целевая функция: композиция рекурсивных add и mul
    public static int f(int x, int y) {
        return mul(x, add(y, 1));
    }


    // Демонстрация вычислений
    public static void main(String[] args) {
        int[][] tests = {
                {5, 3}, {-2, 4}, {7, -3}, {0, 100},
                {-4, -1}, {3, -5}, {-6, 6}, {1, 0}, {-1, 0}
        };

        System.out.printf("%-6s %-6s %-14s %-10s %-16s%n",
                "x", "y", "y+1=add(y,1)", "f(x,y)", "x*(y+1) (long)");
        System.out.println("-------------------------------------------------------------");
        for (int[] t : tests) {
            int x = t[0], y = t[1];
            int yp1   = add(y, 1);
            int res   = f(x, y);
            long chk  = (long) x * ((long) y + 1);
            System.out.printf("%-6d %-6d %-14d %-10d %-16d%n", x, y, yp1, res, chk);
        }
        System.out.println();

        // Демонстрация контроля переполнения: add(MAX_VALUE, 1) переполняется
        try {
            System.out.println("f(2, Integer.MAX_VALUE) = " + f(2, Integer.MAX_VALUE));
        } catch (ArithmeticException e) {
            System.out.println("f(2, Integer.MAX_VALUE): перехвачено — "
                    + e.getMessage() + " (выход за диапазон int)");
        }
    }
}