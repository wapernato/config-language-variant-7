package ru.mirea.config;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** JSON-сериализация вычисленных чисел и контейнеров без потери точности целых. */
public final class JsonWriter {
    private JsonWriter() { }

    /** Вывести валидный JSON с отступами и завершающим переводом строки. */
    public static String write(Object value) { return encode(value, 0) + "\n"; }

    private static String encode(Object value, int depth) {
        if (value instanceof BigDecimal number) { return number.stripTrailingZeros().toPlainString(); }
        if (value instanceof List<?> list) { return array(list, depth); }
        if (value instanceof Map<?, ?> map) { return dictionary(map, depth); }
        throw new IllegalArgumentException("Неизвестный тип JSON");
    }

    private static String array(List<?> list, int depth) {
        List<String> values = new ArrayList<>();
        for (Object element : list) { values.add(encode(element, depth + 1)); }
        return join("[", "]", values, depth);
    }

    private static String dictionary(Map<?, ?> map, int depth) {
        List<String> values = new ArrayList<>();
        for (var entry : map.entrySet()) {
            values.add("\"" + entry.getKey() + "\": " + encode(entry.getValue(), depth + 1));
        }
        return join("{", "}", values, depth);
    }

    private static String join(String left, String right, List<String> values, int depth) {
        if (values.isEmpty()) { return left + right; }
        String indent = "  ".repeat(depth + 1);
        return left + "\n" + indent + String.join(",\n" + indent, values)
                + "\n" + "  ".repeat(depth) + right;
    }
}
