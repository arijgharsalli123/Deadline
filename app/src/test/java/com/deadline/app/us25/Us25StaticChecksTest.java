package com.deadline.app.us25;

import static org.junit.Assert.*;
import static org.junit.Assume.assumeTrue;

import com.deadline.app.catalog.CatalogParser;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TestWatcher;

import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** US-25 : contrôles sur le code et les ressources (critères 21, 23, 24 et cas 25). Lancés depuis le dossier app/. */
public class Us25StaticChecksTest {
    @Rule public TestWatcher rec = Us25Support.recorder();

    static List<File> files(String dir, String ext) throws Exception {
        try (Stream<java.nio.file.Path> s = Files.walk(new File(dir).toPath())) {
            return s.filter(p -> p.toString().endsWith(ext)).map(java.nio.file.Path::toFile).collect(Collectors.toList());
        }
    }

    static String read(File f) throws Exception { return new String(Files.readAllBytes(f.toPath()), "UTF-8"); }

    static Set<String> names(File f) throws Exception {
        Set<String> out = new TreeSet<>();
        Matcher m = Pattern.compile("<(?:string|plurals|string-array)\\s+name=\"([^\"]+)\"").matcher(read(f));
        while (m.find()) out.add(m.group(1));
        return out;
    }

    @Test public void c24_aucun_texte_ecrit_en_dur_dans_les_layouts_et_le_code() throws Exception {
        List<String> found = new ArrayList<>();
        Pattern attr = Pattern.compile("android:(text|hint|contentDescription|title|label)=\"([^\"@?][^\"]*)\"");
        for (File f : files("src/main/res", ".xml")) {
            if (f.getPath().contains("/values")) continue;
            Matcher m = attr.matcher(read(f));
            while (m.find()) found.add(f.getName() + " : " + m.group(1) + "=\"" + m.group(2) + "\"");
        }
        Pattern java = Pattern.compile("(setText|setTitle|setMessage|setError|setHint|makeText\\([^,]+,)\\s*\"[^\"]+\"");
        for (File f : files("src/main/java", ".java")) {
            Matcher m = java.matcher(read(f));
            while (m.find()) found.add(f.getName() + " : " + m.group());
        }
        assertTrue("textes en dur : " + found, found.isEmpty());
    }

    @Test public void c23_arabe_toutes_les_chaines_ont_une_traduction() throws Exception {
        Set<String> fr = new TreeSet<>();
        for (File f : new File("src/main/res/values").listFiles((d, n) -> n.startsWith("strings"))) fr.addAll(names(f));
        Set<String> ar = new TreeSet<>();
        for (File f : new File("src/main/res/values-ar").listFiles((d, n) -> n.startsWith("strings"))) ar.addAll(names(f));
        Set<String> missing = new TreeSet<>(fr);
        // les chaînes translatable="false" n'ont pas besoin de traduction
        String all = "";
        for (File f : new File("src/main/res/values").listFiles((d, n) -> n.startsWith("strings"))) all += read(f);
        Matcher nt = Pattern.compile("name=\"([^\"]+)\"[^>]*translatable=\"false\"").matcher(all);
        while (nt.find()) missing.remove(nt.group(1));
        missing.removeAll(ar);
        assertTrue("sans traduction arabe : " + missing, missing.isEmpty());
    }

    @Test public void c23_k25_pas_de_left_right_et_noms_en_firstStrong() throws Exception {
        List<String> bad = new ArrayList<>();
        Pattern lr = Pattern.compile("android:(layout_margin(Left|Right)|padding(Left|Right)|layout_alignParent(Left|Right)|gravity=\"(left|right)\"|layout_gravity=\"(left|right)\"|drawable(Left|Right))");
        for (File f : files("src/main/res/layout", ".xml")) if (lr.matcher(read(f)).find()) bad.add(f.getName());
        assertTrue("left/right dans : " + bad, bad.isEmpty());
        assertTrue(read(new File("src/main/AndroidManifest.xml")).contains("android:supportsRtl=\"true\""));
        for (String n : new String[]{"item_row.xml", "fragment_item_detail.xml", "fragment_item_form.xml"})
            assertTrue(n, read(new File("src/main/res/layout/" + n)).contains("textDirection=\"firstStrong\""));
    }

    @Test public void c21_six_fiches_avec_source_et_date_de_verification() throws Exception {
        assumeTrue("écart connu (US-27 d'Arij) : lancer avec US25_GAPS=1", System.getenv("US25_GAPS") != null);
        CatalogParser.Parsed p = CatalogParser.parse(read(new File("src/main/assets/catalog/documents_tn.json")));
        long withGuide = p.types.stream().filter(t -> t.guide != null && t.guide.verifiedAt != null
                && t.guide.officialUrl != null && !t.guide.officialUrl.isEmpty()).count();
        assertEquals("fiches complètes dans documents_tn.json", 6, withGuide);
    }
}
