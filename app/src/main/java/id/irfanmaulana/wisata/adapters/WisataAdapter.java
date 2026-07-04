package id.irfanmaulana.wisata.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import id.irfanmaulana.wisata.R;
import id.irfanmaulana.wisata.models.Wisata;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class WisataAdapter extends RecyclerView.Adapter<WisataAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(Wisata wisata);
    }

    private final List<Wisata> originalList;
    private List<Wisata> filteredList;
    private final OnItemClickListener listener;

    public WisataAdapter(List<Wisata> list, OnItemClickListener listener) {
        this.originalList = list != null ? list : new ArrayList<>();
        this.filteredList = new ArrayList<>(this.originalList);
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_wisata, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Wisata wisata = filteredList.get(position);
        holder.bind(wisata, listener);
    }

    @Override
    public int getItemCount() {
        return filteredList.size();
    }

    public void updateList(List<Wisata> newList) {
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
            for (Wisata w : originalList) {
                if (w.getNama().toLowerCase().contains(lowerQuery) || 
                    w.getLokasi().toLowerCase().contains(lowerQuery) ||
                    w.getKategori().toLowerCase().contains(lowerQuery)) {
                    filteredList.add(w);
                }
            }
        }
        notifyDataSetChanged();
    }

    public void filterByCategory(String category) {
        filteredList.clear();
        if (category == null || category.isEmpty() || category.equalsIgnoreCase("Semua")) {
            filteredList.addAll(originalList);
        } else {
            for (Wisata w : originalList) {
                if (w.getKategori().equalsIgnoreCase(category)) {
                    filteredList.add(w);
                }
            }
        }
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private final ImageView imgWisata;
        private final TextView tvKategori;
        private final TextView tvRating;
        private final TextView tvNama;
        private final TextView tvLokasi;
        private final TextView tvHarga;
        private final TextView tvJamBuka;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgWisata = itemView.findViewById(R.id.img_wisata);
            tvKategori = itemView.findViewById(R.id.tv_kategori);
            tvRating = itemView.findViewById(R.id.tv_rating);
            tvNama = itemView.findViewById(R.id.tv_nama);
            tvLokasi = itemView.findViewById(R.id.tv_lokasi);
            tvHarga = itemView.findViewById(R.id.tv_harga);
            tvJamBuka = itemView.findViewById(R.id.tv_jam_buka);
        }

        public void bind(final Wisata wisata, final OnItemClickListener listener) {
            tvKategori.setText(wisata.getKategori().toUpperCase());
            tvRating.setText(String.format(Locale.getDefault(), "★ %.1f", wisata.getRating()));
            tvNama.setText(wisata.getNama());
            tvLokasi.setText(wisata.getLokasi());

            // Format Harga Rupiah
            if (wisata.getHargaTiket() == 0) {
                tvHarga.setText("Gratis");
            } else {
                NumberFormat formatter = NumberFormat.getInstance(new Locale("id", "ID"));
                tvHarga.setText("Rp " + formatter.format(wisata.getHargaTiket()));
            }

            tvJamBuka.setText(wisata.getJamBuka());

            // Image loading via Glide
            Glide.with(itemView.getContext())
                    .load(wisata.getImageUrl())
                    .placeholder(R.drawable.ic_launcher_background)
                    .error(R.drawable.ic_launcher_background)
                    .into(imgWisata);

            // Accessibitly Content Description
            imgWisata.setContentDescription(wisata.getNama() + " - " + wisata.getDeskripsi());

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(wisata);
                }
            });
        }
    }
}
