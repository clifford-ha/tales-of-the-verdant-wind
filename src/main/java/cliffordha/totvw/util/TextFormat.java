package cliffordha.totvw.util;

import cliffordha.totvw.item.pages.FTextColor;
import cliffordha.totvw.item.pages.FTextStyle;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static cliffordha.totvw.item.pages.FTextColor.*;
import static cliffordha.totvw.item.pages.FTextStyle.*;

public class TextFormat {
    public static String nameWrap(LivingEntity entity) {
        return "[" + entity.getPlainTextName() + "]";
    }
    public static String wrap(String text) {
        return "[" + text + "] ";
    }
    public static String wrap(long val) {
        return "[" + val + "] ";
    }

    // TEXT FORMATTING UTIL
    public static String cooldownText(float value, float max) {
        return getComparedValueOf(value, max, false);
    }
    public static String percentText(float value, float max, boolean invert) {
        return cText(determineColor(value, max, invert), Mth.floor(toPercent(value, max)) + "%");
    }
    private static double toPercent(double value, double max) {
        return (value / max) * 100;
    }

    @NonNull
    private static String getComparedValueOf(float value, float max, boolean invert) {
        return cText(determineColor(value, max, invert), "" + Mth.floor(value));
    }
    private static FTextColor determineColor(double value, double max, boolean invert) {
        FTextColor color;
        if (value < max * 0.2f) {
            color = invert ? RED : DARK_AQUA;
        } else if (value < max * 0.4f) {
            color = invert ? GOLD : GREEN;
        } else if (value < max * 0.6f) {
            color = YELLOW;
        } else if (value < max * 0.8f) {
            color = invert ? GREEN : GOLD;
        } else if (value < max) {
            color = invert ? DARK_AQUA : RED;
        } else {
            color = invert ? AQUA : DARK_RED;
        }
        return color;
    }

    /** colors text **/
    public static String cText(FTextColor color, String text) {
        if (color == null) return text;
        return color.getColor() + text + "§r";
    }

    /** a test-dependent text value
     * note: be careful when using ServerLevel tests **/
    public static String tText(boolean test, String isTrue, String isFalse) {
        return test ? isTrue : isFalse;
    }
    private static String tText(boolean test, boolean test2, String isTrue, String isFalse) {
        return tText(test, tText(test2, isTrue, isFalse));
    }
    public static String tText(boolean test, boolean test2, String isTrue, String isFalse, boolean nextLine) {
        if (nextLine) {
            String finalText = tText(test, test2, isTrue, isFalse);
            return finalText.isEmpty() ? "": finalText + TextFormat.nextLine;
        } else {
            return tText(test, test2, isTrue, isFalse);
        }
    }
    public static String tText(boolean test, String isTrue) {
        return test ? isTrue : "";
    }
    public static String tText(boolean test, String isTrue, boolean nextLine) {
        if (nextLine) {
            String finalText = tText(test, isTrue);
            return finalText.isEmpty() ? "": finalText + TextFormat.nextLine;
        }
        return test ? isTrue : "";
    }

    public static String bold(String value) {
        return fText(BOLD, value);
    }
    public static String italic(String value) {
        return fText(ITALIC, value);
    }

    /** like a docx, format text **/
    public static String fText(FTextStyle formatter, String text) {
        return formatter.getMarker() + text + "§r";
    }

    /** date, what else **/
    public static String dText(int day, int month, int year) {
        String cDay = day < 10 ? "0" + day : String.valueOf(day);
        String cMonth = month < 10 ? "0" + month : String.valueOf(month);
        return cText(DARK_GRAY, fText(ITALIC, cDay + "/" + cMonth + "/" + year)) + nextLine;
    }

    /** convert and iterate every letter from the input text and turn it into a block **/
    public static String bText(String text) {
        return "▌".repeat(text.length());
    }

    /** a set of predefined text **/
    private static String pText(int p, boolean nextParagraph) {
        String predefinedText;
        switch (p) {
            case 1 -> predefinedText = "Some contents are intentionally omitted";
            case 2 -> predefinedText = "The text trails and ends here...";
            case 3 -> predefinedText = "Scribbled gibberish";
            case 4 -> predefinedText = "Some contents have faded";
            default -> predefinedText = "Error: Invalid Predefined Text or Null";
        }
        return pText(predefinedText, nextParagraph);
    }
    public static String pText(int p) {
        return pText(p, true);
    }
    private static String pText(String text) {
        return cText(GRAY, "[" + text + "]") + nextParagraph;
    }
    public static String pText(String text, boolean nextParagraph) {
        if (nextParagraph) return pText(text);
        return cText(GRAY, "[" + text + "]");
    }
    public static String nText(String text) {
        return cText(DARK_GRAY, fText(ITALIC, "[" + text + "]"));
    }

    public static final String nextLine = " §f§f§f§r\n";

    /** why... **/
    public static final String nextParagraph = " \n §f§f§f§r \n";

    public static final String addSeparator = nextParagraph + nextParagraph;

    public static String addTitle(String title) {
        return fText(BOLD, title);
    }

    /** purely made for separating *pages visually, rip brain **/
    public static String addPage(String text) {
        final int lengthBound = 700;
        int charCount = text.length();
        List<String> pages = new ArrayList<>();
        int start = 0;

        while (start < charCount) {
            while (start < charCount && Character.isWhitespace(text.charAt(start))) {
                start++;
            }

            if (start >= charCount) {
                break;
            }

            int end = Math.min(start + lengthBound, charCount);

            if (end < charCount) {
                int split = end;

                while (split > start && !Character.isWhitespace(text.charAt(split - 1))) {
                    split--;
                }

                if (split > start) {
                    end = split;
                }
            }

            pages.add(text.substring(start, end).trim());
            start = end;
        }

        return String.join("", pages);
    }
    public static String iterateList(List<String> list, boolean vertical) {
        if (list.isEmpty()) return "";

        List<String> sorted = list.stream().sorted().toList();
        String separator = vertical ? "\n" : ", ";

        return switch (sorted.size()) {
            case 1 -> sorted.getFirst();
            case 2 -> sorted.getFirst() + " and " + sorted.getLast();
            default -> String.join(separator, sorted.subList(0, sorted.size() - 1))
                    + separator + "and " + sorted.getLast();
        };
    }
    public static String iterateDecoratedList(List<String> list, boolean sort) {
        if (list.isEmpty()) return "  • None";
        if (!sort) {
            return list.stream().map(s -> "  • " + s)
                    .collect(Collectors.joining("\n"));
        }
        return iterateDecoratedList(list);
    }
    public static String iterateDecoratedList(List<String> list) {
        if (list.isEmpty()) return "  • None";
        return list.stream()
                .sorted()
                .map(s -> "  • " + s)
                .collect(Collectors.joining("\n"));
    }
    public static String intToRoman(int num) {
        int[] values = {1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1};
        String[] symbols = {"M", "CM", "D", "CD", "C", "XC", "L", "XL", "X", "IX", "V", "IV", "I"};

        StringBuilder roman = new StringBuilder();

        for (int i = 0; i < values.length; i++) {
            // Repeat the symbol while the number is greater than or equal to the value
            while (num >= values[i]) {
                roman.append(symbols[i]);
                num -= values[i];
            }
        }

        return roman.toString();
    }
}
