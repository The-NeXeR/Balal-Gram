package org.json;

import java.util.ArrayList;
import java.util.List;

public class JSONArray {
    final List<Object> list = new ArrayList<>();

    public JSONArray() {
    }

    public JSONArray(String json) throws JSONException {
        Object parsed = new JSONObject.JsonReader(json).readValue();
        if (!(parsed instanceof JSONArray)) {
            throw new JSONException("Expected JSON array");
        }
        this.list.addAll(((JSONArray) parsed).list);
    }

    public int length() {
        return list.size();
    }

    public JSONObject optJSONObject(int idx) {
        if (idx < 0 || idx >= list.size()) return null;
        Object v = list.get(idx);
        return v instanceof JSONObject ? (JSONObject) v : null;
    }
}
