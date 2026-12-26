package cliffordha.totvw.util;

// Yes, you can clearly see how much I despise the way I live :)
public class NumberValidator {
    public static double getDouble(double value) {
        String values = value + "";
        String[] split = values.contains(".") ? values.split("\\.") : new String[]{values};
        StringBuilder builder = new StringBuilder();

        for (char c : split[0].toCharArray()) {
            if (Character.isDigit(c)) {
                builder.append(c);
            }
        }

        if (split.length > 1) {
            builder.append(".");
            int limit = 0;
            for (char c : split[1].toCharArray()) {
                if (limit >= 2) break;
                if (Character.isDigit(c)) {
                    builder.append(c);
                    limit++;
                }
            }

        }
        try {
            return Double.valueOf(builder.toString()).doubleValue();
        } catch (NumberFormatException e) {
            return value;
        }
    }
}
