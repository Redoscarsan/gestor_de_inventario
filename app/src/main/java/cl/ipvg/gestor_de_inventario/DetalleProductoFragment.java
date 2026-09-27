package cl.ipvg.gestor_de_inventario;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import cl.ipvg.gestor_de_inventario.databinding.FragmentDetalleProductoBinding;

public class DetalleProductoFragment extends Fragment {

    private FragmentDetalleProductoBinding binding;
    private String codigoProducto;
    private int stockActual = 0;
    private Producto productoActual;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ) {
        binding = FragmentDetalleProductoBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Obtener código de producto recibido por argumento
        if (getArguments() != null) {
            codigoProducto = getArguments().getString("codigo_producto");
        }

        if (codigoProducto != null) {
            productoActual = InventarioRepositorio.getInstancia().obtenerPorCodigo(codigoProducto);
        }

        if (productoActual != null) {
            binding.txtDetalleNombre.setText(productoActual.getNombre());
            binding.txtDetalleCodigo.setText(productoActual.getCodigo());
            binding.txtDetallePrecio.setText(productoActual.getPrecio());
            stockActual = productoActual.getStock();
        } else {
            // Estado protegido si no se encuentra el producto
            binding.txtDetalleNombre.setText(R.string.detalle_no_encontrado);
            binding.txtDetalleCodigo.setText(R.string.placeholder_guiones);
            binding.txtDetallePrecio.setText(R.string.ejemplo_prod_precio);
            stockActual = 0;
            binding.btnSumarStock.setEnabled(false);
            binding.btnRestarStock.setEnabled(false);
            binding.btnGuardarCambios.setEnabled(false);
            binding.btnEliminarProducto.setEnabled(false);
        }

        actualizarVistasStock();

        // 1. Boton Sumar Stock (+)
        binding.btnSumarStock.setOnClickListener(v -> {
            stockActual++;
            actualizarVistasStock();
        });

        // 2. Boton Restar Stock (-)
        binding.btnRestarStock.setOnClickListener(v -> {
            if (stockActual > 0) {
                stockActual--;
                actualizarVistasStock();
            } else {
                Toast.makeText(getContext(), R.string.msg_stock_minimo_cero, Toast.LENGTH_SHORT).show();
            }
        });

        // 3. Boton Guardar Cambios (Actualiza el stock en memoria y vuelve limpio)
        binding.btnGuardarCambios.setOnClickListener(v -> {
            if (codigoProducto != null) {
                InventarioRepositorio.getInstancia().actualizarStock(codigoProducto, stockActual);
            }
            Toast.makeText(getContext(), R.string.msg_stock_actualizado, Toast.LENGTH_SHORT).show();
            NavHostFragment.findNavController(DetalleProductoFragment.this).popBackStack();
        });

        // 4. Boton Eliminar Producto (Con dialogo de confirmacion y borrado en memoria)
        binding.btnEliminarProducto.setOnClickListener(v -> {
            if (getContext() != null) {
                new MaterialAlertDialogBuilder(getContext())
                        .setTitle(R.string.dialog_eliminar_titulo)
                        .setMessage(R.string.dialog_eliminar_mensaje)
                        .setPositiveButton(R.string.dialog_eliminar_confirmar, (dialog, which) -> {
                            if (codigoProducto != null) {
                                InventarioRepositorio.getInstancia().eliminarProducto(codigoProducto);
                            }
                            Toast.makeText(getContext(), R.string.msg_producto_eliminado, Toast.LENGTH_SHORT).show();
                            NavHostFragment.findNavController(DetalleProductoFragment.this).popBackStack();
                        })
                        .setNegativeButton(R.string.dialog_eliminar_cancelar, null)
                        .show();
            }
        });

        // 5. Boton Volver al Catalogo
        binding.btnVolverCatalogo.setOnClickListener(v ->
                NavHostFragment.findNavController(DetalleProductoFragment.this).popBackStack()
        );
    }

    private void actualizarVistasStock() {
        binding.txtDetalleStock.setText(String.valueOf(stockActual));
        android.content.Context ctx = getContext();
        if (ctx == null) return;

        if (stockActual == 0) {
            binding.txtDetalleEstado.setText(R.string.estado_agotado);
            binding.cardBadgeEstado.setCardBackgroundColor(androidx.core.content.ContextCompat.getColor(ctx, R.color.badge_danger_bg));
            binding.cardBadgeEstado.setStrokeColor(androidx.core.content.ContextCompat.getColor(ctx, R.color.badge_danger_stroke));
            binding.txtDetalleEstado.setTextColor(androidx.core.content.ContextCompat.getColor(ctx, R.color.badge_danger_text));
        } else if (stockActual <= 3) {
            binding.txtDetalleEstado.setText(R.string.estado_critico);
            binding.cardBadgeEstado.setCardBackgroundColor(androidx.core.content.ContextCompat.getColor(ctx, R.color.badge_warning_bg));
            binding.cardBadgeEstado.setStrokeColor(androidx.core.content.ContextCompat.getColor(ctx, R.color.badge_warning_stroke));
            binding.txtDetalleEstado.setTextColor(androidx.core.content.ContextCompat.getColor(ctx, R.color.badge_warning_text));
        } else {
            binding.txtDetalleEstado.setText(R.string.estado_disponible);
            binding.cardBadgeEstado.setCardBackgroundColor(androidx.core.content.ContextCompat.getColor(ctx, R.color.badge_success_bg));
            binding.cardBadgeEstado.setStrokeColor(androidx.core.content.ContextCompat.getColor(ctx, R.color.badge_success_stroke));
            binding.txtDetalleEstado.setTextColor(androidx.core.content.ContextCompat.getColor(ctx, R.color.badge_success_text));
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
