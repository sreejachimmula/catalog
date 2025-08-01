import java.io.*;
import java.math.BigInteger;
import java.util.*;
import org.json.JSONObject;

public class PolynomialSecretFinder {

    static class Point {
        BigInteger x, y;
        Point(BigInteger x, BigInteger y) {
            this.x = x;
            this.y = y;
        }
    }

    static class Fraction {
        BigInteger num;
        BigInteger den;

        Fraction(BigInteger n, BigInteger d) {
            if (d.equals(BigInteger.ZERO)) {
                throw new ArithmeticException("Denominator cannot be zero");
            }
            if (d.signum() < 0) {
                n = n.negate();
                d = d.negate();
            }
            BigInteger gcd = n.gcd(d);
            num = n.divide(gcd);
            den = d.divide(gcd);
        }

        Fraction multiply(Fraction f) {
            return new Fraction(num.multiply(f.num), den.multiply(f.den));
        }

        Fraction divide(Fraction f) {
            if (f.num.equals(BigInteger.ZERO)) {
                throw new ArithmeticException("Division by zero fraction");
            }
            return new Fraction(num.multiply(f.den), den.multiply(f.num));
        }

        Fraction add(Fraction f) {
            BigInteger newNum = num.multiply(f.den).add(f.num.multiply(den));
            BigInteger newDen = den.multiply(f.den);
            return new Fraction(newNum, newDen);
        }

        BigInteger toBigInteger() {
            if (!den.equals(BigInteger.ONE)) {
                throw new ArithmeticException("Fraction is not an integer: " + num + "/" + den);
            }
            return num;
        }

        @Override
        public String toString() {
            return num + "/" + den;
        }
    }

    public static Fraction lagrangeInterpolation(List<Point> points) {
        Fraction result = new Fraction(BigInteger.ZERO, BigInteger.ONE);

        for (int i = 0; i < points.size(); i++) {
            BigInteger xi = points.get(i).x;
            BigInteger yi = points.get(i).y;

            Fraction term = new Fraction(yi, BigInteger.ONE);

            for (int j = 0; j < points.size(); j++) {
                if (i != j) {
                    BigInteger xj = points.get(j).x;
                    Fraction num = new Fraction(xj.negate(), BigInteger.ONE); // (0 - xj)
                    Fraction den = new Fraction(xi.subtract(xj), BigInteger.ONE);
                    term = term.multiply(num).divide(den);
                }
            }
            result = result.add(term);
        }

        return result;
    }

    public static void main(String[] args) {
        String filePath = "input.json";
        List<Point> points = new ArrayList<>();

        try {
            StringBuilder jsonText = new StringBuilder();
            BufferedReader br = new BufferedReader(new FileReader(filePath));
            String line;
            while ((line = br.readLine()) != null) {
                jsonText.append(line);
            }
            br.close();

            JSONObject json = new JSONObject(jsonText.toString());
            JSONObject keys = json.getJSONObject("keys");
            int n = keys.getInt("n");
            int k = keys.getInt("k");

            for (String key : json.keySet()) {
                if (key.equals("keys")) continue;

                int x = Integer.parseInt(key);
                JSONObject pair = json.getJSONObject(key);
                int base = Integer.parseInt(pair.getString("base"));
                String valueStr = pair.getString("value");

                BigInteger y = new BigInteger(valueStr, base);
                points.add(new Point(BigInteger.valueOf(x), y));
            }

            // Sort points by x and pick first k
            points.sort(Comparator.comparing(p -> p.x));
            points = points.subList(0, k);

            Fraction secretFraction = lagrangeInterpolation(points);
            BigInteger secret = secretFraction.toBigInteger();

            System.out.println("Secret (P(0)) = " + secret);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
