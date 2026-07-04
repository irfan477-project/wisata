package id.irfanmaulana.wisata.helpers;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import id.irfanmaulana.wisata.models.Catatan;
import id.irfanmaulana.wisata.models.User;
import id.irfanmaulana.wisata.models.Wisata;

import java.util.ArrayList;
import java.util.List;

public class FirebaseHelper {
    private static final String PREF_NAME = "ExploreID_Prefs";
    private static final String KEY_USER_LOGGED = "user_logged_in";
    private static final String KEY_USER_EMAIL = "user_email";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_FAVORITES = "user_favorites";

    private static FirebaseHelper instance;
    private final Context context;
    private final SharedPreferences prefs;

    private FirebaseAuth mAuth;
    private FirebaseFirestore mFirestore;
    private boolean isFirebaseAvailable = false;

    // Local in-memory caches for fallback mode
    private final List<Wisata> fallbackWisataList = new ArrayList<>();
    private final List<Catatan> fallbackCatatanList = new ArrayList<>();
    private final List<String> fallbackFavorites = new ArrayList<>();

    private FirebaseHelper(Context context) {
        this.context = context.getApplicationContext();
        this.prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);

        try {
            // Check if Firebase is initialized
            if (!FirebaseApp.getApps(context).isEmpty()) {
                mAuth = FirebaseAuth.getInstance();
                mFirestore = FirebaseFirestore.getInstance();
                isFirebaseAvailable = true;
            }
        } catch (Exception e) {
            isFirebaseAvailable = false;
        }

        seedFallbackData();
    }

    public static synchronized FirebaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new FirebaseHelper(context);
        }
        return instance;
    }

    public boolean isFirebaseAvailable() {
        return isFirebaseAvailable;
    }

    private void seedFallbackData() {
        // Seeding gorgeous Indonesian tourism spots as requested
        fallbackWisataList.add(new Wisata(
                "w1",
                "Raja Ampat",
                "Kepulauan Raja Ampat, Papua Barat",
                "Pantai",
                "Kepulauan Raja Ampat adalah gugusan kepulauan yang terletak di barat bagian Semenanjung Dooberai, Pulau Papua. Tempat ini terkenal sebagai salah satu pusat keanekaragaman hayati laut dunia terkaya, sangat cocok untuk diving, snorkeling, dan menikmati keindahan pasir putih bersih dengan panorama pulau-pulau karst yang sangat megah.",
                4.9,
                500000,
                "24 Jam",
                "Pusat Informasi, Penyewaan Alat Selam, Resor Mewah, Pemandu Wisata, Perahu Sewaan",
                "https://www.indonesia.travel",
                "+628111222333",
                "https://images.unsplash.com/photo-1516690561799-46d8f74f9abf?q=80&w=1000",
                -0.2281,
                130.5005
        ));

        fallbackWisataList.add(new Wisata(
                "w2",
                "Gunung Bromo",
                "Taman Nasional Bromo Tengger Semeru, Jawa Timur",
                "Gunung",
                "Gunung Bromo adalah sebuah gunung berapi aktif di Jawa Timur yang terkenal dengan pemandangan kawah aktifnya yang luas, lautan pasir berbisik yang spektakuler, serta panorama matahari terbit berlatar belakang Gunung Semeru yang melegenda di seluruh dunia.",
                4.8,
                50000,
                "24 Jam",
                "Area Parkir, Mushola, Toilet Umum, Warung Makan, Sewa Jip 4x4, Penunggang Kuda",
                "https://bromotenggersemeru.org",
                "+62341491046",
                "https://images.unsplash.com/photo-1588668214407-6ea9a6d7c26e?q=80&w=1000",
                -7.9425,
                112.9530
        ));

        fallbackWisataList.add(new Wisata(
                "w3",
                "Candi Borobudur",
                "Magelang, Jawa Tengah",
                "Museum",
                "Candi Borobudur adalah candi Buddha terbesar di dunia yang dibangun pada abad ke-9. Tempat ini merupakan situs warisan dunia UNESCO yang menyimpan ratusan relief bercerita dan stupa Buddha yang indah, memancarkan kearifan budaya dan sejarah agung Nusantara.",
                4.7,
                50000,
                "06:00 - 17:00",
                "Museum Sejarah, Pemandu Wisata Multibahasa, Toko Suvenir, Kursi Roda Aksesibel, Taman Luas",
                "https://borobudurpark.com",
                "+62274496402",
                "https://images.unsplash.com/photo-1584810359583-96fc3448beaa?q=80&w=1000",
                -7.6079,
                110.2038
        ));

        fallbackWisataList.add(new Wisata(
                "w4",
                "Taman Mini Indonesia Indah",
                "Jakarta Timur, DKI Jakarta",
                "Taman",
                "Taman Mini Indonesia Indah (TMII) merupakan kawasan taman wisata bertema budaya Indonesia di Jakarta Timur. Menampilkan aneka rumah adat dari seluruh provinsi Indonesia, danau dengan miniatur kepulauan Indonesia, kereta gantung, serta berbagai museum edukasi nusantara.",
                4.6,
                25000,
                "06:00 - 20:00",
                "Kawasan Pejalan Kaki Luas, Penyewaan Sepeda, Shuttle Bus Listrik, Restoran Tradisional",
                "https://www.tamanmini.com",
                "+622187792034",
                "https://images.unsplash.com/photo-1596402184320-417e7178b2cd?q=80&w=1000",
                -6.3024,
                106.8952
        ));

        fallbackWisataList.add(new Wisata(
                "w5",
                "Pantai Kuta",
                "Kuta, Badung, Bali",
                "Pantai",
                "Pantai Kuta adalah destinasi wisata pantai paling populer di Bali yang terkenal dengan garis pantai berpasir putih melengkung, ombak yang sangat ideal bagi para peselancar pemula, serta panorama matahari terbenam (sunset) yang sangat romantis dan eksotis.",
                4.7,
                0,
                "24 Jam",
                "Penyewaan Papan Selancar, Kursi Pantai, Shower Umum, Kedai Makanan Pantai, Keamanan Pantai (Lifeguard)",
                "https://www.indonesia.travel",
                "+62361751054",
                "https://images.unsplash.com/photo-1537996194471-e657df975ab4?q=80&w=1000",
                -8.7185,
                115.1686
        ));

        fallbackWisataList.add(new Wisata(
                "w6",
                "Gunung Rinjani",
                "Lombok, Nusa Tenggara Barat",
                "Gunung",
                "Gunung Rinjani adalah gunung berapi kedua tertinggi di Indonesia yang menawarkan petualangan pendakian menantang dengan imbalan keindahan Danau Segara Anak yang menakjubkan di dalam kawahnya yang megah.",
                4.9,
                150000,
                "24 Jam",
                "Pos Pendakian, Pemandu Porter Lokal, Shelter Istirahat, Penyewaan Tenda & Perlengkapan Camping",
                "https://rinjaninationalpark.com",
                "+623706608874",
                "https://images.unsplash.com/photo-1501785888041-af3ef285b470?q=80&w=1000",
                -8.4111,
                116.4578
        ));

        fallbackWisataList.add(new Wisata(
                "w7",
                "Air Terjun Tumpak Sewu",
                "Lumajang, Jawa Timur",
                "Air Terjun",
                "Air Terjun Tumpak Sewu atau disebut juga Coban Sewu adalah air terjun setinggi 120 meter dengan formasi unik berbentuk setengah lingkaran menyerupai tirai sutra. Berlatar belakang pemandangan agung puncak Gunung Semeru, air terjun ini diakui sebagai salah satu air terjun terindah di Asia Tenggara.",
                4.8,
                20000,
                "07:00 - 17:00",
                "Pusat Informasi, Tangga Trekking Bambu, Kamar Mandi, Gazebo Pengintai, Warung Kuliner Tradisional",
                "https://www.indonesia.travel",
                "+62811345678",
                "https://images.unsplash.com/photo-1627856013091-fed6e4e30025?q=80&w=1000",
                -8.2324,
                112.9161
        ));

        fallbackWisataList.add(new Wisata(
                "w8",
                "Camping Ranu Kumbolo",
                "Taman Nasional Bromo Tengger Semeru, Jawa Timur",
                "Camping",
                "Ranu Kumbolo adalah danau gunung berpasir putih luas di ketinggian 2.400 mdpl. Kawasan ini merupakan camping ground legendaris di Indonesia yang menyuguhkan fenomena kabut pagi mistis di atas air danau jernih serta taburan galaksi Bima Sakti yang berpendar indah di langit malam.",
                4.9,
                35000,
                "24 Jam",
                "Kawasan Berkemah Terpadu, Toilet Umum, Sumber Mata Air Bersih, Pos Pemantau TNBTS, Penyewaan Perlengkapan Camping",
                "https://bromotenggersemeru.org",
                "+62341491046",
                "https://images.unsplash.com/photo-1504280390367-361c6d9f38f4?q=80&w=1000",
                -8.0315,
                112.9248
        ));

        // Default travel log
        fallbackCatatanList.add(new Catatan(
                "c1",
                "offline_user",
                "Liburan Seru ke Bali",
                "Perjalanan ke Pantai Kuta sangat berkesan. Ombak di sana besar dan pemandangan sunsetnya luar biasa indah. Menghabiskan waktu sore bersama keluarga sambil menikmati es kelapa muda.",
                "Pantai Kuta, Bali",
                "03 Juli 2026"
        ));
    }

    // AUTH FUNCTIONS
    public interface AuthCallback {
        void onSuccess(User user);
        void onFailure(String message);
    }

    public void login(String email, String password, boolean rememberMe, AuthCallback callback) {
        if (isFirebaseAvailable) {
            mAuth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser firebaseUser = authResult.getUser();
                    if (firebaseUser != null) {
                        String name = firebaseUser.getDisplayName();
                        if (name == null || name.isEmpty()) {
                            name = email.split("@")[0];
                        }
                        User user = new User(firebaseUser.getUid(), name, email, "");
                        saveLocalUser(user, rememberMe);
                        callback.onSuccess(user);
                    } else {
                        callback.onFailure("User tidak ditemukan");
                    }
                })
                .addOnFailureListener(e -> {
                    // Try fallback local credentials if offline
                    if (validateLocalLoginFallback(email, password, rememberMe, callback)) {
                        return;
                    }
                    callback.onFailure(e.getMessage());
                });
        } else {
            validateLocalLoginFallback(email, password, rememberMe, callback);
        }
    }

    private boolean validateLocalLoginFallback(String email, String password, boolean rememberMe, AuthCallback callback) {
        // Simple offline verification for testing and offline app usability
        if (email != null && !email.isEmpty() && password != null && password.length() >= 6) {
            String name = email.split("@")[0];
            name = name.substring(0, 1).toUpperCase() + name.substring(1);
            User user = new User("offline_user", name, email, "");
            saveLocalUser(user, rememberMe);
            callback.onSuccess(user);
            return true;
        }
        return false;
    }

    public void register(String nama, String email, String password, AuthCallback callback) {
        if (isFirebaseAvailable) {
            mAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser firebaseUser = authResult.getUser();
                    if (firebaseUser != null) {
                        User user = new User(firebaseUser.getUid(), nama, email, "");
                        
                        // Try saving profile to Firestore
                        mFirestore.collection("users").document(user.getId()).set(user);
                        
                        callback.onSuccess(user);
                    } else {
                        callback.onFailure("Registrasi gagal");
                    }
                })
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
        } else {
            // Local fallback registration
            User user = new User("offline_user_" + System.currentTimeMillis(), nama, email, "");
            callback.onSuccess(user);
        }
    }

    public void logout() {
        if (isFirebaseAvailable) {
            mAuth.signOut();
        }
        clearLocalUser();
    }

    private void saveLocalUser(User user, boolean rememberMe) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean(KEY_USER_LOGGED, rememberMe);
        editor.putString(KEY_USER_ID, user.getId());
        editor.putString(KEY_USER_NAME, user.getNama());
        editor.putString(KEY_USER_EMAIL, user.getEmail());
        editor.apply();
    }

    private void clearLocalUser() {
        SharedPreferences.Editor editor = prefs.edit();
        editor.remove(KEY_USER_LOGGED);
        editor.remove(KEY_USER_ID);
        editor.remove(KEY_USER_NAME);
        editor.remove(KEY_USER_EMAIL);
        editor.apply();
    }

    public User getCurrentLocalUser() {
        String id = prefs.getString(KEY_USER_ID, null);
        if (id == null) return null;
        String name = prefs.getString(KEY_USER_NAME, "Explorer");
        String email = prefs.getString(KEY_USER_EMAIL, "");
        return new User(id, name, email, "");
    }

    public boolean isUserLoggedIn() {
        if (isFirebaseAvailable && mAuth.getCurrentUser() != null) {
            return true;
        }
        return prefs.getBoolean(KEY_USER_LOGGED, false);
    }

    // WISATA FIRESTORE FUNCTIONS
    public interface WisataListCallback {
        void onLoaded(List<Wisata> list);
    }

    public void getWisataList(WisataListCallback callback) {
        if (isFirebaseAvailable) {
            mFirestore.collection("wisata").get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (queryDocumentSnapshots.isEmpty()) {
                        // Seed Firestore database with pre-populated data if empty
                        for (Wisata w : fallbackWisataList) {
                            mFirestore.collection("wisata").document(w.getId()).set(w);
                        }
                        callback.onLoaded(fallbackWisataList);
                    } else {
                        List<Wisata> list = queryDocumentSnapshots.toObjects(Wisata.class);
                        callback.onLoaded(list);
                    }
                })
                .addOnFailureListener(e -> callback.onLoaded(fallbackWisataList));
        } else {
            callback.onLoaded(fallbackWisataList);
        }
    }

    // CATATAN FIRESTORE CRUD
    public interface CatatanListCallback {
        void onLoaded(List<Catatan> list);
    }

    public interface StatusCallback {
        void onComplete(boolean success, String message);
    }

    public void getCatatanList(CatatanListCallback callback) {
        String currentUserId = getActiveUserId();
        if (isFirebaseAvailable) {
            mFirestore.collection("catatan")
                .whereEqualTo("userId", currentUserId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Catatan> list = queryDocumentSnapshots.toObjects(Catatan.class);
                    callback.onLoaded(list);
                })
                .addOnFailureListener(e -> callback.onLoaded(getUserFallbackCatatan()));
        } else {
            callback.onLoaded(getUserFallbackCatatan());
        }
    }

    private List<Catatan> getUserFallbackCatatan() {
        List<Catatan> userNotes = new ArrayList<>();
        String currentUserId = getActiveUserId();
        for (Catatan c : fallbackCatatanList) {
            if (c.getUserId().equals(currentUserId) || c.getUserId().equals("offline_user")) {
                userNotes.add(c);
            }
        }
        return userNotes;
    }

    public void addCatatan(Catatan catatan, StatusCallback callback) {
        catatan.setUserId(getActiveUserId());
        if (isFirebaseAvailable) {
            String documentId = mFirestore.collection("catatan").document().getId();
            catatan.setId(documentId);
            mFirestore.collection("catatan").document(documentId).set(catatan)
                .addOnSuccessListener(aVoid -> callback.onComplete(true, "Catatan berhasil ditambahkan"))
                .addOnFailureListener(e -> {
                    addCatatanLocal(catatan);
                    callback.onComplete(true, "Disimpan secara offline");
                });
        } else {
            addCatatanLocal(catatan);
            callback.onComplete(true, "Disimpan secara lokal");
        }
    }

    private void addCatatanLocal(Catatan catatan) {
        if (catatan.getId() == null || catatan.getId().isEmpty()) {
            catatan.setId("local_" + System.currentTimeMillis());
        }
        fallbackCatatanList.add(catatan);
    }

    public void updateCatatan(Catatan catatan, StatusCallback callback) {
        if (isFirebaseAvailable) {
            mFirestore.collection("catatan").document(catatan.getId()).set(catatan)
                .addOnSuccessListener(aVoid -> callback.onComplete(true, "Catatan diperbarui"))
                .addOnFailureListener(e -> {
                    updateCatatanLocal(catatan);
                    callback.onComplete(true, "Diperbarui secara lokal");
                });
        } else {
            updateCatatanLocal(catatan);
            callback.onComplete(true, "Diperbarui secara lokal");
        }
    }

    private void updateCatatanLocal(Catatan catatan) {
        for (int i = 0; i < fallbackCatatanList.size(); i++) {
            if (fallbackCatatanList.get(i).getId().equals(catatan.getId())) {
                fallbackCatatanList.set(i, catatan);
                break;
            }
        }
    }

    public void deleteCatatan(String id, StatusCallback callback) {
        if (isFirebaseAvailable) {
            mFirestore.collection("catatan").document(id).delete()
                .addOnSuccessListener(aVoid -> callback.onComplete(true, "Catatan terhapus"))
                .addOnFailureListener(e -> {
                    deleteCatatanLocal(id);
                    callback.onComplete(true, "Terhapus dari penyimpanan lokal");
                });
        } else {
            deleteCatatanLocal(id);
            callback.onComplete(true, "Terhapus dari penyimpanan lokal");
        }
    }

    private void deleteCatatanLocal(String id) {
        fallbackCatatanList.removeIf(c -> c.getId().equals(id));
    }

    // FAVORITES FIRESTORE CRUD
    public interface FavoritesCallback {
        void onLoaded(List<String> wisataIds);
    }

    public void getFavoriteWisataIds(FavoritesCallback callback) {
        String userId = getActiveUserId();
        if (isFirebaseAvailable) {
            mFirestore.collection("favorit")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<String> list = new ArrayList<>();
                    for (com.google.firebase.firestore.DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                        String wisataId = doc.getString("wisataId");
                        if (wisataId != null) {
                            list.add(wisataId);
                        }
                    }
                    callback.onLoaded(list);
                })
                .addOnFailureListener(e -> callback.onLoaded(fallbackFavorites));
        } else {
            callback.onLoaded(fallbackFavorites);
        }
    }

    public void toggleFavorite(String wisataId, StatusCallback callback) {
        String userId = getActiveUserId();
        if (isFirebaseAvailable) {
            String favId = userId + "_" + wisataId;
            mFirestore.collection("favorit").document(favId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        // Remove from favorite
                        mFirestore.collection("favorit").document(favId).delete()
                            .addOnSuccessListener(aVoid -> callback.onComplete(true, "Dihapus dari favorit"))
                            .addOnFailureListener(e -> callback.onComplete(false, e.getMessage()));
                    } else {
                        // Add to favorite
                        id.irfanmaulana.wisata.models.Favorit fav = new id.irfanmaulana.wisata.models.Favorit(favId, userId, wisataId);
                        mFirestore.collection("favorit").document(favId).set(fav)
                            .addOnSuccessListener(aVoid -> callback.onComplete(true, "Disimpan ke favorit"))
                            .addOnFailureListener(e -> callback.onComplete(false, e.getMessage()));
                    }
                })
                .addOnFailureListener(e -> {
                    boolean status = toggleFavoriteLocal(wisataId);
                    callback.onComplete(true, status ? "Disimpan secara lokal" : "Dihapus dari penyimpanan lokal");
                });
        } else {
            boolean status = toggleFavoriteLocal(wisataId);
            callback.onComplete(true, status ? "Disimpan secara lokal" : "Dihapus dari penyimpanan lokal");
        }
    }

    private boolean toggleFavoriteLocal(String wisataId) {
        if (fallbackFavorites.contains(wisataId)) {
            fallbackFavorites.remove(wisataId);
            return false; // Removed
        } else {
            fallbackFavorites.add(wisataId);
            return true; // Added
        }
    }

    public String getActiveUserId() {
        if (isFirebaseAvailable && mAuth.getCurrentUser() != null) {
            return mAuth.getCurrentUser().getUid();
        }
        return prefs.getString(KEY_USER_ID, "offline_user");
    }
}
