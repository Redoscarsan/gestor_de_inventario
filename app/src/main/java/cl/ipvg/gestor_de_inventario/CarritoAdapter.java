package cl.ipvg.gestor_de_inventario;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.List;
import java.util.Locale;

public class CarritoAdapter extends RecyclerView.Adapter<CarritoAdapter.CarritoViewHolder> {

    public interface OnCarritoChangeListener {
        void onCarritoCambiado();
    }

    private final List<ItemCarrito> items;
    private final OnCarritoChangeListener listener;

    public CarritoAdapter(List<ItemCarrito> items, OnCarritoChangeListener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CarritoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_carrito, parent, false);
        return new CarritoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CarritoViewHolder holder, int position) {
        ItemCarrito item = items.get(position);
        Producto producto = item.getProducto();

        holder.txtNombre.setText(producto != null && producto.getName() != null ? producto.getName() : "Producto");
        holder.txtCodigo.setText("CÓDIGO: " + (producto != null && producto.getCode() != null ? producto.getCode() : "---"));
        holder.txtPrecioUnitario.setText((producto != null && producto.getPrice() != null ? producto.getPrice() : "$ 0") + " c/u");
        holder.txtCantidad.setText(String.valueOf(item.getCantidad()));

        long subtotal = item.getSubtotalCalculado();
        holder.txtSubtotal.setText(String.format(Locale.GERMANY, "$ %,d", subtotal));

        holder.btnSumar.setOnClickListener(v -> {
            if (producto != null && item.getCantidad() < producto.getStock()) {
                item.setCantidad(item.getCantidad() + 1);
                notifyItemChanged(holder.getAdapterPosition());
                if (listener != null) listener.onCarritoCambiado();
            } else {
                Toast.makeText(v.getContext(), "Stock máximo disponible alcanzado (" + (producto != null ? producto.getStock() : 0) + " un.)", Toast.LENGTH_SHORT).show();
            }
        });

        holder.btnRestar.setOnClickListener(v -> {
            if (item.getCantidad() > 1) {
                item.setCantidad(item.getCantidad() - 1);
                notifyItemChanged(holder.getAdapterPosition());
                if (listener != null) listener.onCarritoCambiado();
            }
        });

        holder.btnEliminar.setOnClickListener(v -> {
            int currentPos = holder.getAdapterPosition();
            if (currentPos != RecyclerView.NO_POSITION && currentPos < items.size()) {
                items.remove(currentPos);
                notifyItemRemoved(currentPos);
                notifyItemRangeChanged(currentPos, items.size());
                if (listener != null) listener.onCarritoCambiado();
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class CarritoViewHolder extends RecyclerView.ViewHolder {
        TextView txtNombre, txtCodigo, txtPrecioUnitario, txtCantidad, txtSubtotal;
        MaterialButton btnSumar, btnRestar;
        ImageButton btnEliminar;

        public CarritoViewHolder(@NonNull View itemView) {
            super(itemView);
            txtNombre = itemView.findViewById(R.id.txtCarritoNombre);
            txtCodigo = itemView.findViewById(R.id.txtCarritoCodigo);
            txtPrecioUnitario = itemView.findViewById(R.id.txtCarritoPrecioUnitario);
            txtCantidad = itemView.findViewById(R.id.txtCantidadCarrito);
            txtSubtotal = itemView.findViewById(R.id.txtSubtotalCarrito);
            btnSumar = itemView.findViewById(R.id.btnSumarCantidadCarrito);
            btnRestar = itemView.findViewById(R.id.btnRestarCantidadCarrito);
            btnEliminar = itemView.findViewById(R.id.btnEliminarItemCarrito);
        }
    }
}
