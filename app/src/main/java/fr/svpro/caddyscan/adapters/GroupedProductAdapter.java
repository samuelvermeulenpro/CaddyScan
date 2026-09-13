package fr.svpro.caddyscan.adapters;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import fr.svpro.caddyscan.R;
import fr.svpro.caddyscan.models.Product;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * RecyclerView adapter with sticky-style group headers.
 * Items are either a String (header) or a Product (row).
 */
public class GroupedProductAdapter
        extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_ITEM   = 1;

    /** Flat list mixing String headers and Product items */
    private List<Object> items = new ArrayList<>();

    private final ProductAdapter.OnProductClickListener listener;

    public GroupedProductAdapter(ProductAdapter.OnProductClickListener listener) {
        this.listener = listener;
    }

    /** Rebuild the flat list from an ordered list of products (already sorted by group). */
    public void setProducts(List<Product> products) {
        items = buildFlatList(products);
        notifyDataSetChanged();
    }

    /** Returns the number of actual products (excludes headers). */
    public int getProductCount() {
        int count = 0;
        for (Object o : items) if (o instanceof Product) count++;
        return count;
    }

    // ── Flat list builder ──────────────────────────────────────────────────

    private List<Object> buildFlatList(List<Product> products) {
        // Group products preserving sort order
        LinkedHashMap<String, List<Product>> groups = new LinkedHashMap<>();
        for (Product p : products) {
            String key = p.getGroupOrDefault();
            groups.computeIfAbsent(key, k -> new ArrayList<>()).add(p);
        }
        List<Object> flat = new ArrayList<>();
        for (Map.Entry<String, List<Product>> entry : groups.entrySet()) {
            flat.add(entry.getKey()); // header
            flat.addAll(entry.getValue());
        }
        return flat;
    }

    // ── RecyclerView ───────────────────────────────────────────────────────

    @Override public int getItemViewType(int position) {
        return items.get(position) instanceof String ? TYPE_HEADER : TYPE_ITEM;
    }

    @Override public int getItemCount() { return items.size(); }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inf = LayoutInflater.from(parent.getContext());
        if (viewType == TYPE_HEADER) {
            return new HeaderViewHolder(inf.inflate(R.layout.item_group_header, parent, false));
        }
        return new ProductViewHolder(inf.inflate(R.layout.item_product, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof HeaderViewHolder) {
            ((HeaderViewHolder) holder).bind((String) items.get(position));
        } else {
            ((ProductViewHolder) holder).bind((Product) items.get(position));
        }
    }

    // ── Header ViewHolder ──────────────────────────────────────────────────

    static class HeaderViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvGroupName;
        private final TextView tvCount;

        HeaderViewHolder(View v) {
            super(v);
            tvGroupName = v.findViewById(R.id.tvGroupName);
            tvCount     = v.findViewById(R.id.tvCount);
        }

        void bind(String groupName) {
            tvGroupName.setText(groupName);
        }
    }

    // ── Product ViewHolder ─────────────────────────────────────────────────

    class ProductViewHolder extends RecyclerView.ViewHolder {
        private final ImageView   ivProductImage;
        private final TextView    tvProductName, tvBrand, tvBarcode, tvDate;
        private final ImageButton btnEdit, btnDelete;
        private final View        nutriscoreDot;

        ProductViewHolder(View v) {
            super(v);
            ivProductImage = v.findViewById(R.id.ivProductImage);
            tvProductName  = v.findViewById(R.id.tvProductName);
            tvBrand        = v.findViewById(R.id.tvBrand);
            tvBarcode      = v.findViewById(R.id.tvBarcode);
            tvDate         = v.findViewById(R.id.tvDate);
            btnEdit        = v.findViewById(R.id.btnEdit);
            btnDelete      = v.findViewById(R.id.btnDelete);
            nutriscoreDot  = v.findViewById(R.id.nutriscoreDot);
        }

        void bind(Product product) {
            tvProductName.setText(product.getDisplayName());
            tvBarcode.setText(product.getBarcode());

            boolean isUnknown = product.getName() == null || product.getName().isEmpty();
            tvProductName.setTextColor(itemView.getContext().getResources().getColor(
                    isUnknown ? R.color.warning : R.color.text_primary, null));

            if (product.getBrand() != null && !product.getBrand().isEmpty()) {
                tvBrand.setText(product.getBrand());
                tvBrand.setVisibility(View.VISIBLE);
            } else {
                tvBrand.setVisibility(View.GONE);
            }

            tvDate.setText(new SimpleDateFormat("dd/MM/yy HH:mm", Locale.FRANCE)
                    .format(new Date(product.getScannedAt())));

            if (product.getNutriscore() != null && !product.getNutriscore().isEmpty()) {
                nutriscoreDot.setVisibility(View.VISIBLE);
                nutriscoreDot.setBackgroundTintList(
                        ColorStateList.valueOf(getNutriscoreColor(product.getNutriscore())));
            } else {
                nutriscoreDot.setVisibility(View.GONE);
            }

            if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
                Glide.with(itemView.getContext())
                        .load(product.getImageUrl())
                        .placeholder(R.drawable.ic_product_placeholder)
                        .error(R.drawable.ic_product_placeholder)
                        .centerCrop().into(ivProductImage);
            } else {
                ivProductImage.setImageResource(R.drawable.ic_product_placeholder);
            }

            itemView.setOnClickListener(v -> listener.onProductClick(product));
            btnEdit.setOnClickListener(v  -> listener.onProductEdit(product));
            btnDelete.setOnClickListener(v-> listener.onProductDelete(product));
        }

        private int getNutriscoreColor(String g) {
            switch (g.toUpperCase()) {
                case "A": return 0xFF038141;
                case "B": return 0xFF85BB2F;
                case "C": return 0xFFFECB02;
                case "D": return 0xFFEE8100;
                case "E": return 0xFFE63E11;
                default:  return 0xFF9E9E9E;
            }
        }
    }
}
