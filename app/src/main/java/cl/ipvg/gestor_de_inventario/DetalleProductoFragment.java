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

        if (getArguments() != null) {
            codigoProducto = getArguments().getString("codigo_producto");
        }

        if (codigoProducto != null) {
            productoActual = InventarioRepositorio.getInstancia().obtenerPorCodigo(codigoProducto);
        }

        Worker workerSesion = UserSession.getInstancia().getWorkerActual();
        boolean esAdmin = (workerSesion != null && workerSesion.getRol() != null && workerSesion.getRol().get_level() == 3);

        if (productoActual != null) {
            binding.txtDetalleNombre.setText(productoActual.getName());
            binding.txtDetalleCodigo.setText(productoActual.getCode());
            binding.editDetallePrecio.setText(productoActual.getPrice());
            stockActual = productoActual.getStock();
        } else {
            binding.txtDetalleNombre.setText(R.string.detalle_no_encontrado);
            binding.txtDetalleCodigo.setText(R.string.placeholder_guiones);
            binding.editDetallePrecio.setText(R.string.ejemplo_prod_precio);
            stockActual = 0;
            binding.btnSumarStock.setEnabled(false);
            binding.btnRestarStock.setEnabled(false);
            binding.btnGuardarCambios.setEnabled(false);
            binding.btnEliminarProducto.setEnabled(false);
            binding.editDetallePrecio.setEnabled(false);
        }

        actualizarVistasStock();

        if (!esAdmin) {
            binding.btnEliminarProducto.setVisibility(View.GONE);
            binding.editDetallePrecio.setEnabled(false);
            binding.editDetallePrecio.setFocusable(false);
        } else {
            binding.editDetallePrecio.setEnabled(true);
        }

        binding.btnSumarStock.setOnClickListener(v -> {
            stockActual++;
            actualizarVistasStock();
        });

        binding.btnRestarStock.setOnClickListener(v -> {
            if (stockActual > 0) {
                stockActual--;
                actualizarVistasStock();
            } else {
                Toast.makeText(getContext(), R.string.msg_stock_minimo_cero, Toast.LENGTH_SHORT).show();
            }
        });

        binding.btnGuardarCambios.setOnClickListener(v -> {
            if (codigoProducto == null) return;

            String nuevoPrecio = null;
            if (esAdmin) {
                String precioStr = binding.editDetallePrecio.getText().toString().trim();
                String precioLimpio = precioStr.replace("$", "").trim();
                if (precioLimpio.isEmpty() || !precioLimpio.matches("^[0-9]+(?:\\.[0-9]+)*$")) {
                    binding.editDetallePrecio.setError(getString(R.string.msg_precio_invalido));
                    return;
                }
                try {
                    long precioValor = Long.parseLong(precioLimpio.replace(".", ""));
                    if (precioValor <= 0) {
                        binding.editDetallePrecio.setError(getString(R.string.msg_precio_invalido));
                        return;
                    }
                    nuevoPrecio = String.format(java.util.Locale.GERMANY, "$ %,d", precioValor);
                } catch (NumberFormatException e) {
                    binding.editDetallePrecio.setError(getString(R.string.msg_precio_invalido));
                    return;
                }
            }

            setBotonesAccionHabilitados(false);

            InventarioRepositorio.getInstancia().actualizarProducto(
                    codigoProducto,
                    stockActual,
                    nuevoPrecio,
                    new InventarioRepositorio.OnOperacionListener() {
                        @Override
                        public void onCompletado() {
                            if (!isAdded() || getContext() == null) return;
                            Toast.makeText(getContext(), R.string.msg_stock_actualizado, Toast.LENGTH_SHORT).show();
                            NavHostFragment.findNavController(DetalleProductoFragment.this).popBackStack();
                        }

                        @Override
                        public void onError(Exception e) {
                            if (!isAdded() || getContext() == null) return;
                            setBotonesAccionHabilitados(true);
                            Toast.makeText(getContext(), "Error al actualizar: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    }
            );
        });

        binding.btnEliminarProducto.setOnClickListener(v -> {
            if (getContext() == null || codigoProducto == null) return;

            new MaterialAlertDialogBuilder(getContext())
                    .setTitle(R.string.dialog_eliminar_titulo)
                    .setMessage(R.string.dialog_eliminar_mensaje)
                    .setPositiveButton(R.string.dialog_eliminar_confirmar, (dialog, which) -> {
                        setBotonesAccionHabilitados(false);

                        InventarioRepositorio.getInstancia().eliminarProducto(
                                codigoProducto,
                                new InventarioRepositorio.OnOperacionListener() {
                                    @Override
                                    public void onCompletado() {
                                        if (!isAdded() || getContext() == null) return;
                                        Toast.makeText(getContext(), R.string.msg_producto_eliminado, Toast.LENGTH_SHORT).show();
                                        NavHostFragment.findNavController(DetalleProductoFragment.this).popBackStack();
                                    }

                                    @Override
                                    public void onError(Exception e) {
                                        if (!isAdded() || getContext() == null) return;
                                        setBotonesAccionHabilitados(true);
                                        Toast.makeText(getContext(), "Error al eliminar: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                    }
                                }
                        );
                    })
                    .setNegativeButton(R.string.dialog_eliminar_cancelar, null)
                    .show();
        });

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

    private void setBotonesAccionHabilitados(boolean habilitado) {
        if (binding == null) return;
        binding.btnGuardarCambios.setEnabled(habilitado);
        binding.btnEliminarProducto.setEnabled(habilitado);
        binding.btnSumarStock.setEnabled(habilitado);
        binding.btnRestarStock.setEnabled(habilitado);
    }
}
