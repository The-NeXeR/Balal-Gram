package org.json;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

public class JSONObject {
    public static final Object NULL = new Object();
    final Map<String, Object> map = new LinkedHashMap<>();

    public JSONObject() {
    }

    public JSONObject(String json) throws JSONException {
        Object parsed = new JsonReader(json).readValue();
        if (!(parsed instanceof JSONObject)) {
            throw new JSONException("Expected JSON object");
        }
        this.map.putAll(((JSONObject) parsed).map);
    }

    public boolean has(String key) {
        return map.containsKey(key);
    }

    public boolean isNull(String key) {
        Object v = map.get(key);
        return v == null || v == NULL;
    }

    public int length() {
        return map.size();
    }

    public Iterator<String> keys() {
        return map.keySet().iterator();
    }

    public String optString(String key, String fallback) {
        Object v = map.get(key);
        if (v == null || v == NULL) {
            return fallback;
        }
        return String.valueOf(v);
    }

    public int optInt(String key, int fallback) {
        Object v = map.get(key);
        if (v instanceof Number) {
            return ((Number) v).intValue();
        }
        return fallback;
    }

    public long optLong(String key, long fallback) {
        Object v = map.get(key);
        if (v instanceof Number) {
            return ((Number) v).longValue();
        }
        return fallback;
    }

    public boolean optBoolean(String key, boolean fallback) {
        Object v = map.get(key);
        if (v instanceof Boolean) {
            return (Boolean) v;
        }
        return fallback;
    }

    public JSONArray optJSONArray(String key) {
        Object v = map.get(key);
        return v instanceof JSONArray ? (JSONArray) v : null;
    }

    public JSONObject optJSONObject(String key) {
        Object v = map.get(key);
        return v instanceof JSONObject ? (JSONObject) v : null;
    }

    static final class JsonReader {
        private final String s;
        private int pos;

        JsonReader(String s) {
            this.s = s != null ? s : "";
        }

        private void skipWs() {
            while (pos < s.length() && Character.isWhitespace(s.charAt(pos))) {
                pos++;
            }
        }

        Object readValue() throws JSONException {
            skipWs();
            if (pos >= s.length()) {
                throw new JSONException("Unexpected end of JSON");
            }
            char c = s.charAt(pos);
            if (c == '{') return readObject();
            if (c == '[') return readArray();
            if (c == '"') return readString();
            if (c == 't' && s.startsWith("true", pos)) { pos += 4; return Boolean.TRUE; }
            if (c == 'f' && s.startsWith("false", pos)) { pos += 5; return Boolean.FALSE; }
            if (c == 'n' && s.startsWith("null", pos)) { pos += 4; return NULL; }
            if (c == '-' || (c >= '0' && c <= '9')) return readNumber();
            throw new JSONException("Unexpected char at " + pos + ": " + c);
        }

        private JSONObject readObject() throws JSONException {
            JSONObject obj = new JSONObject();
            pos++;
            skipWs();
            if (pos < s.length() && s.charAt(pos) == '}') { pos++; return obj; }
            while (true) {
                skipWs();
                if (pos >= s.length() || s.charAt(pos) != '"') throw new JSONException("Expected key string");
                String key = readString();
                skipWs();
                if (pos >= s.length() || s.charAt(pos) != ':') throw new JSONException("Expected ':'");
                pos++;
                Object val = readValue();
                obj.map.put(key, val);
                skipWs();
                if (pos >= s.length()) throw new JSONException("Unterminated object");
                char ch = s.charAt(pos++);
                if (ch == '}') return obj;
                if (ch != ',') throw new JSONException("Expected ',' or '}'");
            }
        }

        private JSONArray readArray() throws JSONException {
            JSONArray arr = new JSONArray();
            pos++;
            skipWs();
            if (pos < s.length() && s.charAt(pos) == ']') { pos++; return arr; }
            while (true) {
                arr.list.add(readValue());
                skipWs();
                if (pos >= s.length()) throw new JSONException("Unterminated array");
                char ch = s.charAt(pos++);
                if (ch == ']') return arr;
                if (ch != ',') throw new JSONException("Expected ',' or ']'");
            }
        }

        private String readString() throws JSONException {
            pos++;
            StringBuilder sb = new StringBuilder();
            while (pos < s.length()) {
                char c = s.charAt(pos++);
                if (c == '"') return sb.toString();
                if (c == '\\') {
                    if (pos >= s.length()) throw new JSONException("Unterminated escape");
                    char e = s.charAt(pos++);
                    switch (e) {
                        case '"': sb.append('"'); break;
                        case '\\': sb.append('\\'); break;
                        case '/': sb.append('/'); break;
                        case 'b': sb.append('\b'); break;
                        case 'f': sb.append('\f'); break;
                        case 'n': sb.append('\n'); break;
                        case 'r': sb.append('\r'); break;
                        case 't': sb.append('\t'); break;
                        case 'u':
                            if (pos + 4 > s.length()) throw new JSONException("Bad unicode escape");
                            sb.append((char) Integer.parseInt(s.substring(pos, pos + 4), 16));
                            pos += 4;
                            break;
                        default:
                            throw new JSONException("Invalid escape \\" + e);
                    }
                } else {
                    sb.append(c);
                }
            }
            throw new JSONException("Unterminated string");
        }

        private Number readNumber() throws JSONException {
            int start = pos;
            if (s.charAt(pos) == '-') pos++;
            while (pos < s.length() && (Character.isDigit(s.charAt(pos)) || s.charAt(pos) == '.' || s.charAt(pos) == 'e' || s.charAt(pos) == 'E' || s.charAt(pos) == '+' || s.charAt(pos) == '-')) {
                if ((s.charAt(pos) == '+' || s.charAt(pos) == '-') && s.charAt(pos - 1) != 'e' && s.charAt(pos - 1) != 'E') break;
                pos++;
            }
            String num = s.substring(start, pos);
            try {
                if (num.contains(".") || num.contains("e") || num.contains("E")) {
                    return Double.parseDouble(num);
                }
                return Long.parseLong(num);
            } catch (NumberFormatException e) {
                throw new JSONException("Bad number: " + num);
            }
        }
    }
}
