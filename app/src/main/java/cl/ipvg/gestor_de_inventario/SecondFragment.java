package cl.ipvg.gestor_de_inventario;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import java.util.ArrayList;
import java.util.List;

import cl.ipvg.gestor_de_inventario.databinding.FragmentSecondBinding;

public class SecondFragment extends Fragment {

    private FragmentSecondBinding binding;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ) {
        binding = FragmentSecondBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Configurar lista con productos de muestra
        List<Producto> lista = new ArrayList<>();
        lista.add(new Producto("Producto 1", "Código 001", 12, "$12.990"));
        lista.add(new Producto("Producto 2", "Código 002", 5, "$8.500"));
        lista.add(new Producto("Producto 3", "Código 003", 20, "$15.000"));
        lista.add(new Producto("Producto 4", "Código 004", 0, "$3.990"));

        ProductoAdapter adapter = new ProductoAdapter(lista, producto -> {
            // Al tocar un producto, abrir la pantalla de Detalle
            NavHostFragment.findNavController(SecondFragment.this)
                    .navigate(R.id.action_SecondFragment_to_DetalleProductoFragment);
        });

        binding.rvProductos.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvProductos.setAdapter(adapter);

        // Boton Volver
        binding.buttonSecond.setOnClickListener(v ->
                NavHostFragment.findNavController(SecondFragment.this)
                        .navigate(R.id.action_SecondFragment_to_FirstFragment)
        );
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}