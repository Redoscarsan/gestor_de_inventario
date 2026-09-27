package cl.ipvg.gestor_de_inventario;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import cl.ipvg.gestor_de_inventario.databinding.ItemProductoBinding;

public class ProductoAdapter extends RecyclerView.Adapter<ProductoAdapter.ProductoViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(Producto producto);
    }

    private final List<Producto> listaProductos;
    private final OnItemClickListener listener;

    public ProductoAdapter(List<Producto> listaProductos, OnItemClickListener listener) {
        this.listaProductos = listaProductos;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ProductoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemProductoBinding binding = ItemProductoBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new ProductoViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductoViewHolder holder, int position) {
        Producto p = listaProductos.get(position);
        holder.binding.txtItemNombre.setText(p.getNombre());
        holder.binding.txtItemSku.setText(p.getCodigo());
        
        android.content.Context ctx = holder.itemView.getContext();
        if (p.getStock() == 0) {
            holder.binding.txtItemStock.setText("Agotado (0 u.)");
            holder.binding.cardStockBadge.setCardBackgroundColor(androidx.core.content.ContextCompat.getColor(ctx, R.color.badge_danger_bg));
            holder.binding.cardStockBadge.setStrokeColor(androidx.core.content.ContextCompat.getColor(ctx, R.color.badge_danger_stroke));
            holder.binding.txtItemStock.setTextColor(androidx.core.content.ContextCompat.getColor(ctx, R.color.badge_danger_text));
        } else if (p.getStock() <= 3) {
            holder.binding.txtItemStock.setText("Bajo (" + p.getStock() + " u.)");
            holder.binding.cardStockBadge.setCardBackgroundColor(androidx.core.content.ContextCompat.getColor(ctx, R.color.badge_warning_bg));
            holder.binding.cardStockBadge.setStrokeColor(androidx.core.content.ContextCompat.getColor(ctx, R.color.badge_warning_stroke));
            holder.binding.txtItemStock.setTextColor(androidx.core.content.ContextCompat.getColor(ctx, R.color.badge_warning_text));
        } else {
            holder.binding.txtItemStock.setText("Stock: " + p.getStock() + " u.");
            holder.binding.cardStockBadge.setCardBackgroundColor(androidx.core.content.ContextCompat.getColor(ctx, R.color.badge_success_bg));
            holder.binding.cardStockBadge.setStrokeColor(androidx.core.content.ContextCompat.getColor(ctx, R.color.badge_success_stroke));
            holder.binding.txtItemStock.setTextColor(androidx.core.content.ContextCompat.getColor(ctx, R.color.badge_success_text));
        }
        
        holder.binding.txtItemPrecio.setText(p.getPrecio());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(p);
            }
        });
    }

    public void actualizarLista(List<Producto> nuevaLista) {
        this.listaProductos.clear();
        this.listaProductos.addAll(nuevaLista);
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return listaProductos != null ? listaProductos.size() : 0;
    }

    public static class ProductoViewHolder extends RecyclerView.ViewHolder {
        final ItemProductoBinding binding;

        public ProductoViewHolder(ItemProductoBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
