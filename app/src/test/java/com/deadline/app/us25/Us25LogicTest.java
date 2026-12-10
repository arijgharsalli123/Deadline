package com.deadline.app.us25;

import static org.junit.Assert.*;

import android.app.Application;
import android.content.Context;
import android.os.Looper;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;

import com.deadline.app.catalog.CatalogParser;
import com.deadline.app.catalog.GuideFreshness;
import com.deadline.app.data.local.AppDatabase;
import com.deadline.app.data.local.ChecklistProgress;
import com.deadline.app.data.local.ExpirationItem;
import com.deadline.app.data.local.UserSettings;
import com.deadline.app.data.repository.ItemRepositoryImpl;
import com.deadline.app.domain.DashboardCalculator;
import com.deadline.app.domain.DashboardSummary;
import com.deadline.app.domain.DefaultExpirationCalculator;
import com.deadline.app.domain.ItemStatus;
import com.deadline.app.domain.ItemType;
import com.deadline.app.domain.ItemValidator;
import com.deadline.app.ui.dashboard.DashboardState;
import com.deadline.app.ui.dashboard.DashboardViewModel;
import com.deadline.app.ui.guide.ChecklistViewModel;
import com.deadline.app.ui.items.ItemDetailViewModel;
import com.deadline.app.ui.items.ItemFormViewModel;
import com.deadline.app.ui.items.SaveState;
import com.deadline.app.ui.settings.LanguageViewModel;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TestWatcher;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import java.io.File;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.List;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicReference;

/**
 * US-25 : critères Done (annexe A) et cas particuliers (annexe B) vérifiables sans téléphone.
 * Base Room en mémoire, planificateur espion, exécuteur synchrone. Les noms c.. = critère, k.. = cas particulier.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, application = Application.class)
public class Us25LogicTest {
    @Rule public TestWatcher rec = Us25Support.recorder();

    private Context ctx;
    private AppDatabase db;
    private final String[] uid = {"u1"};
    private ItemRepositoryImpl repo;
    private Us25Support.RecordingPlanner planner;
    private final DefaultExpirationCalculator calc = new DefaultExpirationCalculator();

    @Before public void setUp() {
        ctx = ApplicationProvider.getApplicationContext();
        db = Room.inMemoryDatabaseBuilder(ctx, AppDatabase.class).allowMainThreadQueries().build();
        repo = new ItemRepositoryImpl(db.itemDao(), () -> uid[0], Runnable::run);
        planner = new Us25Support.RecordingPlanner();
    }

    @After public void tearDown() { if (db.isOpen()) db.close(); }

    static void settle() throws Exception {
        for (int i = 0; i < 12; i++) { Shadows.shadowOf(Looper.getMainLooper()).idle(); Thread.sleep(60); }
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }

    private ExpirationItem insert(String user, String title, int daysFromToday) {
        uid[0] = user;
        ExpirationItem i = Us25Support.item(user, title, "Identité", LocalDate.now().plusDays(daysFromToday));
        AtomicReference<Boolean> ok = new AtomicReference<>();
        repo.insert(i, r -> ok.set(r.isSuccess()));
        assertTrue("insertion", ok.get());
        return i;
    }

    static final String CAT = "Identité";
    static ItemValidator.Result validate(String name, String date) {
        return ItemValidator.validate(ItemType.DOCUMENT, name, CAT, date, 7, null, LocalDate.of(2026, 12, 8));
    }

    // ---------- Critères Done ----------

    @Test public void c04_ajouter_consulter_modifier_supprimer() {
        ExpirationItem i = insert("u1", "Passeport", 100);
        assertEquals("Passeport", db.itemDao().getByIdSync("u1", i.id).title);
        i.title = "Passeport modifié";
        AtomicReference<Boolean> ok = new AtomicReference<>();
        repo.update(i, r -> ok.set(r.isSuccess()));
        assertTrue(ok.get());
        assertEquals("Passeport modifié", db.itemDao().getByIdSync("u1", i.id).title);
        repo.delete(i.id, r -> ok.set(r.isSuccess()));
        assertTrue(ok.get());
        assertNull(db.itemDao().getByIdSync("u1", i.id));
    }

    @Test public void c05_champs_obligatoires_et_dates() {
        assertFalse(validate("", "2027-01-01").isValid());
        assertEquals(ItemValidator.Error.INVALID_DATE, validate("A", "2027-13-40").errorOf(ItemValidator.Field.DATE));
        assertTrue(validate("A", "2027-01-01").isValid());
        assertTrue(validate("x".repeat(100), "2027-01-01").isValid());
        assertFalse(validate("x".repeat(101), "2027-01-01").isValid());
    }

    @Test public void c06_donnees_apres_fermeture_et_reouverture() {
        AppDatabase f = Room.databaseBuilder(ctx, AppDatabase.class, "us25-persist.db").allowMainThreadQueries().build();
        ExpirationItem i = Us25Support.item("u1", "Persistant", CAT, LocalDate.of(2027, 5, 5));
        f.itemDao().insert(i);
        f.close();
        AppDatabase g = Room.databaseBuilder(ctx, AppDatabase.class, "us25-persist.db").allowMainThreadQueries().build();
        ExpirationItem back = g.itemDao().getByIdSync("u1", i.id);
        assertNotNull(back);
        assertEquals(LocalDate.of(2027, 5, 5), back.expirationDate);
        g.close();
        ctx.deleteDatabase("us25-persist.db");
    }

    @Test public void c07_jours_restants_corrects() {
        LocalDate t = LocalDate.of(2026, 12, 8);
        int[] offsets = {-5, -1, 0, 1, 7, 30, 31, 365};
        for (int o : offsets) assertEquals(o, calc.daysLeft(t.plusDays(o), t));
        assertEquals(1, calc.daysLeft(LocalDate.of(2028, 2, 29), LocalDate.of(2028, 2, 28)));   // année bissextile
        assertEquals(1, calc.daysLeft(LocalDate.of(2027, 3, 1), LocalDate.of(2027, 2, 28)));    // fin de février
        assertEquals(1, calc.daysLeft(LocalDate.of(2027, 1, 1), LocalDate.of(2026, 12, 31)));   // fin d'année
    }

    @Test public void c08_statuts_distingues() {
        LocalDate t = LocalDate.of(2026, 12, 8);
        assertEquals(ItemStatus.EXPIRED, calc.statusOf(t.minusDays(1), t));
        assertEquals(ItemStatus.TODAY, calc.statusOf(t, t));
        assertEquals(ItemStatus.SOON, calc.statusOf(t.plusDays(1), t));
        assertEquals(ItemStatus.SOON, calc.statusOf(t.plusDays(30), t));
        assertEquals(ItemStatus.ACTIVE, calc.statusOf(t.plusDays(31), t));
    }

    @Test public void c09_tableau_de_bord_actualise_apres_chaque_modification() throws Exception {
        DashboardViewModel vm = new DashboardViewModel(repo, calc);
        AtomicReference<DashboardState> last = new AtomicReference<>();
        Observer<DashboardState> obs = last::set;
        vm.getState().observeForever(obs);
        uid[0] = "u1";
        settle();
        assertEquals(0, last.get().total);
        ExpirationItem i = insert("u1", "Assurance", 5);
        settle();
        assertEquals(1, last.get().total);
        assertEquals(1, last.get().soonCount);
        i.expirationDate = LocalDate.now().minusDays(3);
        repo.update(i, r -> { });
        settle();
        assertEquals(1, last.get().expiredCount);
        assertEquals(0, last.get().soonCount);
        repo.delete(i.id, r -> { });
        settle();
        assertEquals(0, last.get().total);
        vm.getState().removeObserver(obs);
    }

    @Test public void c13_k07_erreur_de_stockage_sans_faux_succes() throws Exception {
        // DAO qui échoue comme le ferait SQLite (disque plein, base corrompue...)
        com.deadline.app.data.local.ItemDao broken = (com.deadline.app.data.local.ItemDao) java.lang.reflect.Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[]{com.deadline.app.data.local.ItemDao.class},
                (p, m, a) -> { throw new android.database.sqlite.SQLiteException("disque plein (simulé)"); });
        ItemFormViewModel vm = new ItemFormViewModel(new ItemRepositoryImpl(broken, () -> "u1", Runnable::run), planner);
        vm.save(ItemType.DOCUMENT, "Test", CAT, LocalDate.now().plusDays(10).toString(), 7, null);
        settle();
        assertEquals(SaveState.Kind.STORAGE_ERROR, vm.state().getValue().kind);
        assertTrue("aucun rappel programmé après un échec", planner.calls.isEmpty());
        assertTrue("rien n'est enregistré", db.itemDao().getAllSync("u1").isEmpty());
    }

    @Test public void c14_k17_aucune_donnee_croisee_entre_utilisateurs() {
        ExpirationItem a = insert("u1", "Document de u1", 40);
        uid[0] = "u2";
        assertTrue(db.itemDao().getAllSync("u2").isEmpty());
        assertNull(db.itemDao().getByIdSync("u2", a.id));
        AtomicReference<Boolean> ok = new AtomicReference<>();
        repo.delete(a.id, r -> ok.set(r.isSuccess()));
        assertFalse("u2 ne peut pas supprimer l'élément de u1", ok.get());
        a.title = "piraté";
        repo.update(a, r -> ok.set(r.isSuccess()));
        assertFalse("u2 ne peut pas modifier l'élément de u1", ok.get());
        assertEquals("Document de u1", db.itemDao().getByIdSync("u1", a.id).title);
    }

    @Test public void c19_catalogue_types_tunisiens() throws Exception {
        CatalogParser.Parsed p = CatalogParser.parse(new String(Files.readAllBytes(
                new File("src/main/assets/catalog/documents_tn.json").toPath()), "UTF-8"));
        StringBuilder names = new StringBuilder();
        p.types.forEach(t -> names.append(t.nameFr).append("; "));
        assertTrue("types du catalogue : " + p.types.size() + " [" + names + "]", p.types.size() >= 6);
        assertEquals("aucune entrée ignorée", 0, p.skipped);
    }

    @Test public void c22_checklist_cochable_et_demarche_entamee() throws Exception {
        ExpirationItem i = insert("u1", "Passeport", 60);
        ChecklistViewModel vm = new ChecklistViewModel(db.checklistDao(), repo, planner, "u1", Runnable::run);
        vm.setDone(i.id, "step-0", true);
        vm.setDone(i.id, "step-1", true);
        vm.setDone(i.id, "step-1", false);
        LiveData<List<ChecklistProgress>> ld = vm.progress(i.id);
        AtomicReference<List<ChecklistProgress>> got = new AtomicReference<>();
        Observer<List<ChecklistProgress>> o = got::set;
        ld.observeForever(o); settle();
        long done = got.get().stream().filter(c -> c.done).count();
        assertEquals(1, done);
        ld.removeObserver(o);
        AtomicReference<String> res = new AtomicReference<>();
        vm.markRenewalStarted(i, () -> res.set("ok"), () -> res.set("erreur"));
        assertEquals("ok", res.get());
        assertTrue(db.itemDao().getByIdSync("u1", i.id).renewalStarted);
        assertTrue(planner.calls.contains("onRenewalStarted:" + i.id));
    }

    // ---------- Cas particuliers ----------

    @Test public void k02_champ_obligatoire_vide() {
        ItemValidator.Result r = validate("   ", "2027-01-01");
        assertFalse(r.isValid());
        assertNotNull(r.errorOf(ItemValidator.Field.NAME));
        ItemValidator.Result r2 = ItemValidator.validate(null, "A", CAT, "2027-01-01", 7, null, LocalDate.of(2026, 12, 8));
        assertNotNull(r2.errorOf(ItemValidator.Field.TYPE));
    }

    @Test public void k03_date_invalide() {
        assertEquals(ItemValidator.Error.INVALID_DATE, validate("A", "2027-02-29").errorOf(ItemValidator.Field.DATE));
        assertNotNull(validate("A", "pas une date").errorOf(ItemValidator.Field.DATE));
        assertTrue(validate("A", "2028-02-29").isValid());   // 29 février d'une année bissextile
    }

    @Test public void k04_date_depassee_autorisee_et_expiree() {
        ItemValidator.Result r = validate("A", "2020-01-01");
        assertTrue(r.isValid());
        assertEquals(ItemStatus.EXPIRED, calc.statusOf(r.expirationDate(), LocalDate.of(2026, 12, 8)));
    }

    @Test public void k05_date_aujourdhui_avertissement() {
        ItemValidator.Result r = validate("A", "2026-12-08");
        assertTrue(r.isValid());
        assertTrue(r.hasWarning(ItemValidator.Warning.EXPIRES_TODAY));
    }

    @Test public void k12_k19_statuts_recalcules_quand_la_date_change() throws Exception {
        ExpirationItem i = insert("u1", "Vignette", 20);
        List<ExpirationItem> all = db.itemDao().getAllSync("u1");
        assertEquals(1, DashboardCalculator.compute(all, LocalDate.now(), calc).soonCount);
        DashboardSummary later = DashboardCalculator.compute(all, LocalDate.now().plusDays(25), calc);
        assertEquals(1, later.expiredCount);
        assertEquals(0, later.soonCount);
        assertEquals(ItemStatus.ACTIVE, calc.statusOf(i.expirationDate, LocalDate.now().minusDays(40)));
    }

    @Test public void k14_modification_de_date_reprogramme_les_rappels() throws Exception {
        ExpirationItem i = insert("u1", "Assurance", 50);
        ItemFormViewModel vm = new ItemFormViewModel(repo, planner);
        LocalDate nd = LocalDate.now().plusDays(90);
        vm.saveEdit(i, ItemType.DOCUMENT, "Assurance", CAT, nd.toString(), 7, null);
        settle();
        assertEquals(SaveState.Kind.SUCCESS, vm.state().getValue().kind);
        assertTrue(planner.calls.contains("schedule:" + i.id + ":reset=true"));
        assertEquals(nd, planner.lastScheduled.expirationDate);
    }

    @Test public void title_change_preserves_reminder_reset_policy() throws Exception {
        ExpirationItem i = insert("u1", "Ancien titre", 50);
        ItemFormViewModel vm = new ItemFormViewModel(repo, planner);
        vm.saveEdit(i, ItemType.DOCUMENT, "Nouveau titre", CAT,
                i.expirationDate.toString(), 7, i.notes);
        settle();
        assertTrue(planner.calls.contains("schedule:" + i.id + ":reset=false"));
        assertEquals("Nouveau titre", planner.lastScheduled.title);
    }

    @Test public void notes_change_preserves_reminder_reset_policy() throws Exception {
        ExpirationItem i = insert("u1", "Assurance", 50);
        ItemFormViewModel vm = new ItemFormViewModel(repo, planner);
        vm.saveEdit(i, ItemType.DOCUMENT, "Assurance", CAT,
                i.expirationDate.toString(), 7, "nouvelles notes");
        settle();
        assertTrue(planner.calls.contains("schedule:" + i.id + ":reset=false"));
        assertEquals("nouvelles notes", planner.lastScheduled.notes);
    }

    @Test public void k15_suppression_annule_les_rappels() throws Exception {
        ExpirationItem i = insert("u1", "A supprimer", 50);
        ItemDetailViewModel vm = new ItemDetailViewModel(repo, planner);
        vm.delete(i.id);
        settle();
        assertEquals(ItemDetailViewModel.DeleteState.DELETED, vm.deleteState().getValue());
        assertTrue(planner.calls.contains("cancel:" + i.id));
        assertNull(db.itemDao().getByIdSync("u1", i.id));
    }

    @Test public void k18_changement_de_fuseau_pas_de_decalage_d_un_jour() {
        TimeZone old = TimeZone.getDefault();
        try {
            for (String z : new String[]{"UTC", "Africa/Tunis", "Pacific/Kiritimati", "Pacific/Pago_Pago", "America/Los_Angeles"}) {
                TimeZone.setDefault(TimeZone.getTimeZone(z));
                ExpirationItem i = Us25Support.item("u1", "tz-" + z, CAT, LocalDate.of(2027, 2, 28));
                db.itemDao().insert(i);
                ExpirationItem back = db.itemDao().getByIdSync("u1", i.id);
                assertEquals(z, LocalDate.of(2027, 2, 28), back.expirationDate);
                assertEquals(z, 1, calc.daysLeft(LocalDate.of(2027, 3, 1), back.expirationDate));
            }
        } finally { TimeZone.setDefault(old); }
    }

    @Test public void k20_document_absent_du_catalogue_autre() throws Exception {
        ItemFormViewModel vm = new ItemFormViewModel(repo, planner);
        vm.setCatalogChoice(null);   // « Autre »
        vm.save(ItemType.DOCUMENT, "Mon carnet", "Autre", LocalDate.now().plusDays(90).toString(), 7, "notes");
        settle();
        assertEquals(SaveState.Kind.SUCCESS, vm.state().getValue().kind);
        ExpirationItem saved = db.itemDao().getAllSync("u1").get(0);
        assertNull(saved.documentTypeId);
        assertNull(saved.startLeadDays);
    }

    @Test public void k21_delai_de_demarrage_depasse_dans_a_demarrer_maintenant() {
        ExpirationItem i = Us25Support.item("u1", "Passeport", CAT, LocalDate.now().plusDays(10));
        i.startLeadDays = 30;
        DashboardSummary s = DashboardCalculator.compute(List.of(i), LocalDate.now(), calc);
        assertEquals(1, s.startNow.size());
        i.renewalStarted = true;
        assertTrue(DashboardCalculator.compute(List.of(i), LocalDate.now(), calc).startNow.isEmpty());
    }

    @Test public void k22_fiche_non_verifiee_depuis_12_mois() {
        LocalDate t = LocalDate.of(2026, 12, 8);
        assertEquals(GuideFreshness.State.VERIFIED_RECENT, GuideFreshness.of("2026-06-01", t));
        assertEquals(GuideFreshness.State.VERIFIED_OLD, GuideFreshness.of("2025-11-01", t));
        assertEquals(GuideFreshness.State.NOT_VERIFIED, GuideFreshness.of(null, t));
    }

    @Test public void k23_date_modifiee_remet_demarche_entamee_a_zero() throws Exception {
        ExpirationItem i = insert("u1", "Permis", 60);
        i.renewalStarted = true;
        repo.update(i, r -> { });
        ItemFormViewModel vm = new ItemFormViewModel(repo, planner);
        vm.saveEdit(i, ItemType.DOCUMENT, "Permis", CAT, LocalDate.now().plusDays(200).toString(), 7, null);
        settle();
        assertFalse(db.itemDao().getByIdSync("u1", i.id).renewalStarted);
    }

    @Test public void k24_changement_de_langue_enregistre_et_recree_les_rappels() {
        LanguageViewModel vm = new LanguageViewModel(db.settingsDao(), planner, "u1", Runnable::run);
        AtomicReference<Boolean> ok = new AtomicReference<>();
        vm.select("ar", ok::set);
        assertTrue(ok.get());
        assertEquals("ar", db.settingsDao().getSync("u1").language);
        assertTrue(planner.calls.contains("rescheduleAll:u1"));
        vm.select("fr", ok::set);
        assertEquals("fr", db.settingsDao().getSync("u1").language);
    }
}
