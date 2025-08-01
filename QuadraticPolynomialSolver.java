import java.io.*;
import java.math.BigInteger;
import java.nio.file.*;
import java.util.*;

public class QuadraticPolynomialSolver {

    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            System.out.println("Usage: java QuadraticPolynomialSolver <input_file.json>");
            return;
        }

        String fileName = args[0]; // Now reads from command-line
        String jsonText = new String(Files.readAllBytes(Paths.get(fileName)));

        // Parse k manually
        int k = Integer.parseInt(jsonText.split("\"k\"\\s*:\\s*")[1].split("[,}]")[0].trim());

        List<BigInteger> xList = new ArrayList<>();
        List<BigInteger> yList = new ArrayList<>();

        Scanner scanner = new Scanner(jsonText);
        while (scanner.findWithinHorizon("\"(\\d+)\"\\s*:\\s*\\{[^}]+\\}", 0) != null && xList.size() < k) {
            String match = scanner.match().group();
            String xStr = match.split(":")[0].replaceAll("\"", "").trim();
            String baseStr = match.split("\"base\"\\s*:\\s*\"")[1].split("\"")[0];
            String valueStr = match.split("\"value\"\\s*:\\s*\"")[1].split("\"")[0];

            int x = Integer.parseInt(xStr);
            int base = Integer.parseInt(baseStr);
            BigInteger y = new BigInteger(valueStr, base);

            xList.add(BigInteger.valueOf(x));
            yList.add(y);
        }

        BigInteger[][] A = new BigInteger[k][k];
        BigInteger[] B = new BigInteger[k];

        for (int i = 0; i < k; i++) {
            BigInteger x = xList.get(i);
            A[i][0] = x.pow(2);          // x^2
            A[i][1] = x;                 // x
            A[i][2] = BigInteger.ONE;    // constant term
            B[i] = yList.get(i);
        }

        BigInteger detA = determinant3x3(A);
        if (detA.equals(BigInteger.ZERO)) {
            System.out.println("No unique solution exists.");
            return;
        }

        BigInteger[][] A_a = replaceColumn(A, B, 0);
        BigInteger[][] A_b = replaceColumn(A, B, 1);
        BigInteger[][] A_c = replaceColumn(A, B, 2);

        BigInteger a = determinant3x3(A_a).divide(detA);
        BigInteger b = determinant3x3(A_b).divide(detA);
        BigInteger c = determinant3x3(A_c).divide(detA);

        //System.out.println("a = " + a);
        //System.out.println("b = " + b);
        System.out.println("c (the secret) = " + c);
    }

    private static BigInteger determinant3x3(BigInteger[][] m) {
        return m[0][0].multiply(m[1][1]).multiply(m[2][2])
             .add(m[0][1].multiply(m[1][2]).multiply(m[2][0]))
             .add(m[0][2].multiply(m[1][0]).multiply(m[2][1]))
             .subtract(m[0][2].multiply(m[1][1]).multiply(m[2][0]))
             .subtract(m[0][0].multiply(m[1][2]).multiply(m[2][1]))
             .subtract(m[0][1].multiply(m[1][0]).multiply(m[2][2]));
    }

    private static BigInteger[][] replaceColumn(BigInteger[][] A, BigInteger[] B, int col) {
        BigInteger[][] result = new BigInteger[3][3];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                result[i][j] = (j == col) ? B[i] : A[i][j];
            }
        }
        return result;
    }
}
