package id.irfanmaulana.wisata.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import id.irfanmaulana.wisata.R;
import id.irfanmaulana.wisata.models.Catatan;

import java.util.ArrayList;
import java.util.List;

public class CatatanAdapter extends RecyclerView.Adapter<CatatanAdapter.ViewHolder> {

    public interface OnCatatanActionListener {
        void onEdit(Catatan catatan);
        void onDelete(Catatan catatan);
    }

    private final List<Catatan> originalList;
    private final List<Catatan> filteredList;
    private final OnCatatanActionListener listener;

    public CatatanAdapter(List<Catatan> list, OnCatatanActionListener listener) {
        this.originalList = list != null ? list : new ArrayList<>();
        this.filteredList = new ArrayList<>(this.originalList);
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_catatan, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Catatan catatan = filteredList.get(position);
        holder.bind(catatan, listener);
    }

    @Override
    public int getItemCount() {
        return filteredList.size();
    }

    public void updateList(List<Catatan> newList) {
        originalList.clear();
        if (newList != null) {
            originalList.addAll(newList);
        }
        filter("");
    }

    public void filter(String query) {
        filteredList.clear();
        if (query == null || query.trim().isEmpty()) {
            filteredList.addAll(originalList);
        } else {
            String lowerQuery = query.toLowerCase().trim();
            for (Catatan c : originalList) {
                if (c.getJudul().toLowerCase().contains(lowerQuery) || 
                    c.getIsi().toLowerCase().contains(lowerQuery) ||
                    c.getLokasi().toLowerCase().contains(lowerQuery)) {
                    filteredList.add(c);
                }
            }
        }
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvJudul;
        private final TextView tvTanggal;
        private final TextView tvLokasi;
        private final TextView tvIsi;
        private final MaterialButton btnEdit;
        private final MaterialButton btnHapus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvJudul = itemView.findViewById(R.id.tv_judul_catatan);
            tvTanggal = itemView.findViewById(R.id.tv_tanggal_catatan);
            tvLokasi = itemView.findViewById(R.id.tv_lokasi_catatan);
            tvIsi = itemView.findViewById(R.id.tv_isi_catatan);
            btnEdit = itemView.findViewById(R.id.btn_edit_catatan);
            btnHapus = itemView.findViewById(R.id.btn_hapus_catatan);
        }

        public void bind(final Catatan catatan, final OnCatatanActionListener listener) {
            tvJudul.setText(catatan.getJudul());
            tvTanggal.setText(catatan.getTanggal());
            tvLokasi.setText("📍 " + catatan.getLokasi());
            tvIsi.setText(catatan.getIsi());

            btnEdit.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEdit(catatan);
                }
            });

            btnHapus.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDelete(catatan);
                }
            });
        }
    }
}
