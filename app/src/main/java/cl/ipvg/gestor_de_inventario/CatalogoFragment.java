package cl.ipvg.gestor_de_inventario;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import java.util.ArrayList;
import java.util.List;

import cl.ipvg.gestor_de_inventario.databinding.FragmentCatalogoBinding;

public class CatalogoFragment extends Fragment {

    private FragmentCatalogoBinding binding;
    private final List<Producto> listaCompleta = new ArrayList<>();
    private final List<Producto> listaFiltrada = new ArrayList<>();
    private ProductoAdapter adapter;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ) {
        binding = FragmentCatalogoBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        cargarDatosDesdeRepositorio();

        listaFiltrada.clear();
        listaFiltrada.addAll(listaCompleta);

        adapter = new ProductoAdapter(listaFiltrada, producto -> {
            // Al tocar un producto, pasar su código para mostrar su información real
            Bundle bundle = new Bundle();
            bundle.putString("codigo_producto", producto.getCodigo());

            NavHostFragment.findNavController(CatalogoFragment.this)
                    .navigate(R.id.action_CatalogoFragment_to_DetalleProductoFragment, bundle);
        });

        binding.rvProductos.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvProductos.setAdapter(adapter);

        // Botón para desplegar u ocultar el buscador
        binding.btnToggleBuscar.setOnClickListener(v -> {
            if (binding.cardBuscador.getVisibility() == View.VISIBLE) {
                binding.cardBuscador.setVisibility(View.GONE);
                binding.editBuscarProducto.setText("");
            } else {
                binding.cardBuscador.setVisibility(View.VISIBLE);
                binding.editBuscarProducto.requestFocus();
            }
        });

        // Buscador interactivo en tiempo real por nombre o código
        binding.editBuscarProducto.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filtrarProductos(s != null ? s.toString() : "");
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        // Botón Volver al Menú Principal
        binding.btnVolverMenu.setOnClickListener(v ->
                NavHostFragment.findNavController(CatalogoFragment.this)
                        .navigate(R.id.action_CatalogoFragment_to_ResumenFragment)
        );
    }

    @Override
    public void onResume() {
        super.onResume();
        // Recargar datos por si se agregó, editó o eliminó un producto
        cargarDatosDesdeRepositorio();
        String filtroActual = binding.editBuscarProducto.getText() != null ?
                binding.editBuscarProducto.getText().toString() : "";
        filtrarProductos(filtroActual);
    }

    private void cargarDatosDesdeRepositorio() {
        listaCompleta.clear();
        listaCompleta.addAll(InventarioRepositorio.getInstancia().obtenerTodos());
    }

    private void filtrarProductos(String query) {
        String texto = query.trim().toLowerCase();
        List<Producto> resultado = new ArrayList<>();

        if (texto.isEmpty()) {
            resultado.addAll(listaCompleta);
        } else {
            for (Producto p : listaCompleta) {
                if (p.getNombre().toLowerCase().contains(texto) ||
                    p.getCodigo().toLowerCase().contains(texto)) {
                    resultado.add(p);
                }
            }
        }

        if (adapter != null) {
            adapter.actualizarLista(resultado);
        }

        if (resultado.isEmpty()) {
            binding.txtSinResultados.setVisibility(View.VISIBLE);
            binding.rvProductos.setVisibility(View.GONE);
        } else {
            binding.txtSinResultados.setVisibility(View.GONE);
            binding.rvProductos.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
