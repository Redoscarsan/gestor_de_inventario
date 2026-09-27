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
    private int stockActual = 12;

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
                Toast.makeText(getContext(), "El stock no puede ser menor a 0", Toast.LENGTH_SHORT).show();
            }
        });

        // 3. Boton Guardar Cambios
        binding.btnGuardarCambios.setOnClickListener(v -> {
            Toast.makeText(getContext(), R.string.msg_stock_actualizado, Toast.LENGTH_SHORT).show();
            NavHostFragment.findNavController(DetalleProductoFragment.this)
                    .navigate(R.id.action_DetalleProductoFragment_to_SecondFragment);
        });

        // 4. Boton Eliminar Producto (Con dialogo de confirmacion)
        binding.btnEliminarProducto.setOnClickListener(v -> {
            if (getContext() != null) {
                new MaterialAlertDialogBuilder(getContext())
                        .setTitle(R.string.dialog_eliminar_titulo)
                        .setMessage(R.string.dialog_eliminar_mensaje)
                        .setPositiveButton(R.string.dialog_eliminar_confirmar, (dialog, which) -> {
                            Toast.makeText(getContext(), R.string.msg_producto_eliminado, Toast.LENGTH_SHORT).show();
                            NavHostFragment.findNavController(DetalleProductoFragment.this)
                                    .navigate(R.id.action_DetalleProductoFragment_to_SecondFragment);
                        })
                        .setNegativeButton(R.string.dialog_eliminar_cancelar, null)
                        .show();
            }
        });

        // 5. Boton Volver al Catalogo
        binding.btnVolverCatalogo.setOnClickListener(v ->
                NavHostFragment.findNavController(DetalleProductoFragment.this)
                        .navigate(R.id.action_DetalleProductoFragment_to_SecondFragment)
        );
    }

    private void actualizarVistasStock() {
        binding.txtDetalleStock.setText(String.valueOf(stockActual));
        if (stockActual == 0) {
            binding.txtDetalleEstado.setText("Estado: Producto Agotado");
        } else if (stockActual <= 3) {
            binding.txtDetalleEstado.setText("Estado: Stock Bajo (Crítico)");
        } else {
            binding.txtDetalleEstado.setText("Estado: Stock Disponible");
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
