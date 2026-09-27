package cl.ipvg.gestor_de_inventario;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import cl.ipvg.gestor_de_inventario.databinding.FragmentRegistrarProductoBinding;

public class RegistrarProductoFragment extends Fragment {

    private FragmentRegistrarProductoBinding binding;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ) {
        binding = FragmentRegistrarProductoBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Boton Guardar Producto
        binding.btnGuardarProducto.setOnClickListener(v -> {
            String nombre = binding.editNombreProducto.getText().toString().trim();
            String codigo = binding.editCodigoProducto.getText().toString().trim();
            String stock = binding.editStockProducto.getText().toString().trim();
            String precio = binding.editPrecioProducto.getText().toString().trim();

            if (nombre.isEmpty() || codigo.isEmpty() || stock.isEmpty() || precio.isEmpty()) {
                Toast.makeText(getContext(), R.string.msg_campos_obligatorios, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(getContext(), R.string.msg_producto_guardado, Toast.LENGTH_SHORT).show();
                // Regresar al menu principal tras guardar
                NavHostFragment.findNavController(RegistrarProductoFragment.this)
                        .navigate(R.id.action_RegistrarProductoFragment_to_FirstFragment);
            }
        });

        // Boton Cancelar (Regresar al menu principal)
        binding.btnCancelarRegistro.setOnClickListener(v ->
                NavHostFragment.findNavController(RegistrarProductoFragment.this)
                        .navigate(R.id.action_RegistrarProductoFragment_to_FirstFragment)
        );
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
