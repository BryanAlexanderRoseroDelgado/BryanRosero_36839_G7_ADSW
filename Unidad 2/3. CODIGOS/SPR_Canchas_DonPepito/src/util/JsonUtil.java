package util;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Utilidad ligera de serialización y parsing JSON sin dependencias externas.
 */
public final class JsonUtil {
    private JsonUtil() {}

    public static String escape(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder(s.length() + 8);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        return sb.toString();
    }

    public static String toJson(Object value) {
        if (value == null) return "null";
        if (value instanceof String s) return "\"" + escape(s) + "\"";
        if (value instanceof Number || value instanceof Boolean) return value.toString();
        if (value instanceof Map<?, ?> map) {
            StringBuilder sb = new StringBuilder("{");
            boolean first = true;
            for (Map.Entry<?, ?> e : map.entrySet()) {
                if (!first) sb.append(",");
                first = false;
                sb.append("\"").append(escape(String.valueOf(e.getKey()))).append("\":");
                sb.append(toJson(e.getValue()));
            }
            sb.append("}");
            return sb.toString();
        }
        if (value instanceof List<?> list) {
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) sb.append(",");
                sb.append(toJson(list.get(i)));
            }
            sb.append("]");
            return sb.toString();
        }
        return "\"" + escape(value.toString()) + "\"";
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Object> parseObject(String json) {
        if (json == null || json.isBlank()) return new LinkedHashMap<>();
        Parser p = new Parser(json);
        Object val = p.parseValue();
        if (val instanceof Map<?, ?> m) {
            return (Map<String, Object>) m;
        }
        throw new IllegalArgumentException("Se esperaba un objeto JSON.");
    }

    public static String str(Map<String, Object> map, String key) {
        Object v = map.get(key);
        return v == null ? "" : String.valueOf(v).trim();
    }

    public static double num(Map<String, Object> map, String key, double def) {
        Object v = map.get(key);
        if (v instanceof Number n) return n.doubleValue();
        if (v instanceof String s && !s.isBlank()) {
            try { return Double.parseDouble(s.trim()); } catch (NumberFormatException ignored) {}
        }
        return def;
    }

    public static int integer(Map<String, Object> map, String key, int def) {
        Object v = map.get(key);
        if (v instanceof Number n) return n.intValue();
        if (v instanceof String s && !s.isBlank()) {
            try { return Integer.parseInt(s.trim()); } catch (NumberFormatException ignored) {}
        }
        return def;
    }

    private static final class Parser {
        private final String s;
        private int idx;

        Parser(String s) { this.s = s; }

        void skipWs() {
            while (idx < s.length() && Character.isWhitespace(s.charAt(idx))) idx++;
        }

        Object parseValue() {
            skipWs();
            if (idx >= s.length()) throw new IllegalArgumentException("JSON incompleto.");
            char c = s.charAt(idx);
            return switch (c) {
                case '{' -> parseObj();
                case '[' -> parseArr();
                case '"' -> parseString();
                case 't', 'f' -> parseBool();
                case 'n' -> parseNull();
                default -> parseNumber();
            };
        }

        Map<String, Object> parseObj() {
            Map<String, Object> m = new LinkedHashMap<>();
            idx++; // {
            skipWs();
            if (idx < s.length() && s.charAt(idx) == '}') { idx++; return m; }
            while (idx < s.length()) {
                skipWs();
                String key = parseString();
                skipWs();
                if (idx >= s.length() || s.charAt(idx) != ':') {
                    throw new IllegalArgumentException("Falta ':' en JSON.");
                }
                idx++;
                Object val = parseValue();
                m.put(key, val);
                skipWs();
                if (idx < s.length() && s.charAt(idx) == ',') { idx++; continue; }
                if (idx < s.length() && s.charAt(idx) == '}') { idx++; break; }
                throw new IllegalArgumentException("Objeto JSON mal formado.");
            }
            return m;
        }

        List<Object> parseArr() {
            List<Object> list = new ArrayList<>();
            idx++; // [
            skipWs();
            if (idx < s.length() && s.charAt(idx) == ']') { idx++; return list; }
            while (idx < s.length()) {
                list.add(parseValue());
                skipWs();
                if (idx < s.length() && s.charAt(idx) == ',') { idx++; continue; }
                if (idx < s.length() && s.charAt(idx) == ']') { idx++; break; }
                throw new IllegalArgumentException("Arreglo JSON mal formado.");
            }
            return list;
        }

        String parseString() {
            if (s.charAt(idx) != '"') throw new IllegalArgumentException("Se esperaba '\"'.");
            idx++;
            StringBuilder sb = new StringBuilder();
            while (idx < s.length()) {
                char c = s.charAt(idx++);
                if (c == '"') return sb.toString();
                if (c == '\\' && idx < s.length()) {
                    char esc = s.charAt(idx++);
                    switch (esc) {
                        case '"' -> sb.append('"');
                        case '\\' -> sb.append('\\');
                        case '/' -> sb.append('/');
                        case 'n' -> sb.append('\n');
                        case 'r' -> sb.append('\r');
                        case 't' -> sb.append('\t');
                        case 'u' -> {
                            String hex = s.substring(idx, idx + 4);
                            sb.append((char) Integer.parseInt(hex, 16));
                            idx += 4;
                        }
                        default -> sb.append(esc);
                    }
                } else {
                    sb.append(c);
                }
            }
            throw new IllegalArgumentException("Cadena sin cierre.");
        }

        Boolean parseBool() {
            if (s.startsWith("true", idx)) { idx += 4; return Boolean.TRUE; }
            if (s.startsWith("false", idx)) { idx += 5; return Boolean.FALSE; }
            throw new IllegalArgumentException("Booleano inválido.");
        }

        Object parseNull() {
            if (s.startsWith("null", idx)) { idx += 4; return null; }
            throw new IllegalArgumentException("Null inválido.");
        }

        Number parseNumber() {
            int start = idx;
            while (idx < s.length()) {
                char c = s.charAt(idx);
                if (Character.isDigit(c) || c == '-' || c == '+' || c == '.' || c == 'e' || c == 'E') {
                    idx++;
                } else {
                    break;
                }
            }
            String num = s.substring(start, idx);
            if (num.contains(".") || num.contains("e") || num.contains("E")) {
                return Double.parseDouble(num);
            }
            long l = Long.parseLong(num);
            return (l >= Integer.MIN_VALUE && l <= Integer.MAX_VALUE) ? (int) l : l;
        }
    }
}
