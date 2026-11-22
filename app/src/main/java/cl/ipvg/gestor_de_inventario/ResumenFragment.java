package cl.ipvg.gestor_de_inventario;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import java.util.List;

import cl.ipvg.gestor_de_inventario.databinding.FragmentResumenBinding;

public class ResumenFragment extends Fragment {

    private FragmentResumenBinding binding;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ) {
        binding = FragmentResumenBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        actualizarResumenKPIs();

        binding.btnVerCatalogo.setOnClickListener(v ->
                NavHostFragment.findNavController(ResumenFragment.this)
                        .navigate(R.id.action_ResumenFragment_to_CatalogoFragment)
        );

        binding.btnNuevoProducto.setOnClickListener(v ->
                NavHostFragment.findNavController(ResumenFragment.this)
                        .navigate(R.id.action_ResumenFragment_to_RegistrarProductoFragment)
        );
    }

    @Override
    public void onResume() {
        super.onResume();
        actualizarResumenKPIs();
    }

    private void actualizarResumenKPIs() {
        if (binding == null) return;

        InventarioRepositorio.getInstancia().obtenerTodos(new InventarioRepositorio.OnProductosCargadosListener() {
            @Override
            public void onExito(List<Producto> listaProductos) {
                if (!isAdded() || binding == null) return;

                InventarioRepositorio repo = InventarioRepositorio.getInstancia();
                binding.txtTotalProductos.setText(String.valueOf(repo.contarTotal()));
                binding.txtStockCritico.setText(String.valueOf(repo.contarStockCritico()));
            }

            @Override
            public void onError(Exception e) {
                if (!isAdded() || binding == null) return;
                InventarioRepositorio repo = InventarioRepositorio.getInstancia();
                binding.txtTotalProductos.setText(String.valueOf(repo.contarTotal()));
                binding.txtStockCritico.setText(String.valueOf(repo.contarStockCritico()));
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
