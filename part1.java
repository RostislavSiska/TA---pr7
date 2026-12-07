public class part1 {

    public static int add(int x, int y) {
        if (y == 0) return x;                            
        if (y > 0)  return Math.addExact(add(x, y - 1), 1);
        return Math.subtractExact(add(x, y + 1), 1);     
    }


    public static int mul(int x, int y) {
        if (y == 0) return 0;                            
        if (y > 0)  return Math.addExact(mul(x, y - 1), x);
        if (y == Integer.MIN_VALUE)                      
            throw new ArithmeticException("переполнение: -Integer.MIN_VALUE");
        return Math.negateExact(mul(x, -y));            
    }


    public static int f(int x, int y) {
        return mul(x, add(y, 1));
    }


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

        try {
            System.out.println("f(2, Integer.MAX_VALUE) = " + f(2, Integer.MAX_VALUE));
        } catch (ArithmeticException e) {
            System.out.println("f(2, Integer.MAX_VALUE): перехвачено — "
                    + e.getMessage() + " (выход за диапазон int)");
        }
    }
}