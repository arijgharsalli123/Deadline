package com.deadline.app.catalog;

import android.content.Context;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Executor;

/**
 * Catalogue en lecture seule (RM-11, F-60). Lu une fois depuis assets/catalog/documents_tn.json,
 * hors du thread principal, puis gardé en mémoire. Si la lecture échoue, la liste est vide et
 * l'option « Autre » reste utilisable (le formulaire ne dépend jamais du catalogue).
 */
public class CatalogRepository {

    public interface Callback { void onLoaded(List<DocumentType> types, boolean ok); }

    static final String ASSET_PATH = "catalog/documents_tn.json";
    private static volatile CatalogRepository instance;

    private final Context appContext;
    private volatile List<DocumentType> cache;
    private volatile boolean ok;

    CatalogRepository(Context context) { this.appContext = context.getApplicationContext(); }

    public static CatalogRepository get(Context context) {
        if (instance == null) {
            synchronized (CatalogRepository.class) {
                if (instance == null) instance = new CatalogRepository(context);
            }
        }
        return instance;
    }

    /** Appelle le callback sur le thread de l'executor (à repasser sur le thread principal par l'appelant). */
    public void load(Executor io, Callback callback) {
        List<DocumentType> c = cache;
        if (c != null) { callback.onLoaded(c, ok); return; }
        io.execute(() -> {
            List<DocumentType> types;
            boolean good;
            try {
                types = CatalogParser.parse(read()).types;
                good = true;
            } catch (IOException | CatalogFormatException e) {
                types = Collections.emptyList();
                good = false;
            }
            ok = good;
            cache = types;
            callback.onLoaded(types, good);
        });
    }

    /** Null si le catalogue n'est pas encore chargé ou si le code est inconnu. */
    public DocumentType findByCode(String code) {
        List<DocumentType> c = cache;
        if (c == null || code == null) return null;
        for (DocumentType t : c) if (t.code.equals(code)) return t;
        return null;
    }

    private String read() throws IOException {
        try (InputStream in = appContext.getAssets().open(ASSET_PATH)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        }
    }
}
