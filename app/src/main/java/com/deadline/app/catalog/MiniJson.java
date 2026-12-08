package com.deadline.app.catalog;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Lecteur JSON minimal sans dépendance (le org.json d'Android n'est pas disponible dans les tests JUnit locaux).
 * Retourne Map, List, String, Double, Boolean ou null. Lève CatalogFormatException si le JSON est invalide.
 */
final class MiniJson {
    private final String s;
    private int p;

    private MiniJson(String s) { this.s = s; }

    static Object parse(String text) throws CatalogFormatException {
        if (text == null) throw new CatalogFormatException("JSON vide");
        MiniJson j = new MiniJson(text);
        j.ws();
        Object v = j.value();
        j.ws();
        if (j.p != j.s.length()) throw j.err("texte après la fin du JSON");
        return v;
    }

    private CatalogFormatException err(String m) { return new CatalogFormatException(m + " (position " + p + ")"); }

    private void ws() { while (p < s.length() && Character.isWhitespace(s.charAt(p))) p++; }

    private Object value() throws CatalogFormatException {
        if (p >= s.length()) throw err("fin inattendue");
        char c = s.charAt(p);
        if (c == '{') return object();
        if (c == '[') return array();
        if (c == '"') return string();
        if (s.startsWith("true", p)) { p += 4; return Boolean.TRUE; }
        if (s.startsWith("false", p)) { p += 5; return Boolean.FALSE; }
        if (s.startsWith("null", p)) { p += 4; return null; }
        return number();
    }

    private Map<String, Object> object() throws CatalogFormatException {
        Map<String, Object> m = new LinkedHashMap<>();
        p++; ws();
        if (p < s.length() && s.charAt(p) == '}') { p++; return m; }
        while (true) {
            ws();
            if (p >= s.length() || s.charAt(p) != '"') throw err("clé attendue");
            String k = string(); ws();
            if (p >= s.length() || s.charAt(p) != ':') throw err("':' attendu");
            p++; ws();
            m.put(k, value()); ws();
            if (p >= s.length()) throw err("fin inattendue");
            char c = s.charAt(p++);
            if (c == '}') return m;
            if (c != ',') throw err("',' ou '}' attendu");
        }
    }

    private List<Object> array() throws CatalogFormatException {
        List<Object> l = new ArrayList<>();
        p++; ws();
        if (p < s.length() && s.charAt(p) == ']') { p++; return l; }
        while (true) {
            ws(); l.add(value()); ws();
            if (p >= s.length()) throw err("fin inattendue");
            char c = s.charAt(p++);
            if (c == ']') return l;
            if (c != ',') throw err("',' ou ']' attendu");
        }
    }

    private String string() throws CatalogFormatException {
        StringBuilder b = new StringBuilder();
        p++;
        while (p < s.length()) {
            char c = s.charAt(p++);
            if (c == '"') return b.toString();
            if (c == '\\') {
                if (p >= s.length()) break;
                char e = s.charAt(p++);
                switch (e) {
                    case 'n': b.append('\n'); break;
                    case 't': b.append('\t'); break;
                    case 'r': b.append('\r'); break;
                    case 'b': b.append('\b'); break;
                    case 'f': b.append('\f'); break;
                    case 'u':
                        if (p + 4 > s.length()) throw err("échappement \\u incomplet");
                        try { b.append((char) Integer.parseInt(s.substring(p, p + 4), 16)); }
                        catch (NumberFormatException x) { throw err("échappement \\u invalide"); }
                        p += 4; break;
                    case '"': case '\\': case '/': b.append(e); break;
                    default: throw err("échappement inconnu");
                }
            } else {
                b.append(c);
            }
        }
        throw err("chaîne non terminée");
    }

    private Double number() throws CatalogFormatException {
        int st = p;
        while (p < s.length() && "+-0123456789.eE".indexOf(s.charAt(p)) >= 0) p++;
        if (st == p) throw err("valeur inattendue");
        try { return Double.valueOf(s.substring(st, p)); }
        catch (NumberFormatException x) { throw err("nombre invalide"); }
    }
}
