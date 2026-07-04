package id.irfanmaulana.wisata.fragments;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import id.irfanmaulana.wisata.R;
import id.irfanmaulana.wisata.adapters.CatatanAdapter;
import id.irfanmaulana.wisata.helpers.FirebaseHelper;
import id.irfanmaulana.wisata.models.Catatan;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CatatanFragment extends Fragment implements CatatanAdapter.OnCatatanActionListener {

    private TextInputEditText etSearch;
    private TextView tvEmptyState;
    private RecyclerView rvCatatan;
    private FloatingActionButton fabAdd;

    private CatatanAdapter catatanAdapter;
    private FirebaseHelper firebaseHelper;
    private final List<Catatan> catatanList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_catatan, container, false);

        firebaseHelper = FirebaseHelper.getInstance(requireContext());

        // Bind views
        etSearch = view.findViewById(R.id.et_search_catatan);
        tvEmptyState = view.findViewById(R.id.tv_empty_catatan);
        rvCatatan = view.findViewById(R.id.rv_catatan_list);
        fabAdd = view.findViewById(R.id.fab_add_catatan);

        // Setup Recycler
        rvCatatan.setLayoutManager(new LinearLayoutManager(getContext()));
        catatanAdapter = new CatatanAdapter(catatanList, this);
        rvCatatan.setAdapter(catatanAdapter);

        // Fetch data
        loadNotes();

        // Search text watcher
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                catatanAdapter.filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // FAB Add click
        fabAdd.setOnClickListener(v -> showAddEditDialog(null));

        return view;
    }

    private void loadNotes() {
        firebaseHelper.getCatatanList(list -> {
            catatanList.clear();
            catatanList.addAll(list);
            catatanAdapter.updateList(list);
            
            toggleEmptyState();
        });
    }

    private void toggleEmptyState() {
        if (catatanList.isEmpty()) {
            tvEmptyState.setVisibility(View.VISIBLE);
            rvCatatan.setVisibility(View.GONE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
            rvCatatan.setVisibility(View.VISIBLE);
        }
    }

    private void showAddEditDialog(@Nullable Catatan editCatatan) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_edit_catatan, null);
        builder.setView(dialogView);

        TextView tvTitle = dialogView.findViewById(R.id.tv_dialog_title);
        TextInputEditText etJudul = dialogView.findViewById(R.id.et_dialog_judul);
        TextInputEditText etLokasi = dialogView.findViewById(R.id.et_dialog_lokasi);
        TextInputEditText etIsi = dialogView.findViewById(R.id.et_dialog_isi);
        MaterialButton btnCancel = dialogView.findViewById(R.id.btn_dialog_cancel);
        MaterialButton btnSave = dialogView.findViewById(R.id.btn_dialog_save);

        AlertDialog dialog = builder.create();

        // Prepopulate if editing
        if (editCatatan != null) {
            tvTitle.setText("Ubah Catatan Perjalanan");
            etJudul.setText(editCatatan.getJudul());
            etLokasi.setText(editCatatan.getLokasi());
            etIsi.setText(editCatatan.getIsi());
        }

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnSave.setOnClickListener(v -> {
            String judul = etJudul.getText().toString().trim();
            String lokasi = etLokasi.getText().toString().trim();
            String isi = etIsi.getText().toString().trim();

            if (judul.isEmpty()) {
                etJudul.setError(getString(R.string.err_empty_title));
                return;
            }
            if (lokasi.isEmpty()) {
                etLokasi.setError("Lokasi tidak boleh kosong");
                return;
            }
            if (isi.isEmpty()) {
                etIsi.setError(getString(R.string.err_empty_content));
                return;
            }

            if (editCatatan == null) {
                // ADD ACTION
                String dateStamp = new SimpleDateFormat("dd MMMM yyyy", new Locale("id", "ID")).format(new Date());
                Catatan newCatatan = new Catatan("", "", judul, isi, lokasi, dateStamp);
                firebaseHelper.addCatatan(newCatatan, (success, message) -> {
                    Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
                    loadNotes();
                });
            } else {
                // EDIT ACTION
                editCatatan.setJudul(judul);
                editCatatan.setLokasi(lokasi);
                editCatatan.setIsi(isi);
                firebaseHelper.updateCatatan(editCatatan, (success, message) -> {
                    Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
                    loadNotes();
                });
            }
            dialog.dismiss();
        });

        dialog.show();
    }

    @Override
    public void onEdit(Catatan catatan) {
        showAddEditDialog(catatan);
    }

    @Override
    public void onDelete(Catatan catatan) {
        new AlertDialog.Builder(getContext())
                .setTitle("Hapus Catatan")
                .setMessage("Apakah Anda yakin ingin menghapus catatan '" + catatan.getJudul() + "'?")
                .setPositiveButton("Ya", (dialog, which) -> {
                    firebaseHelper.deleteCatatan(catatan.getId(), (success, message) -> {
                        Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
                        loadNotes();
                    });
                })
                .setNegativeButton("Tidak", null)
                .show();
    }
}
