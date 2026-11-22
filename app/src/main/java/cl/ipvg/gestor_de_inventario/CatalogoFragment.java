package cl.ipvg.gestor_de_inventario;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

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

        adapter = new ProductoAdapter(listaFiltrada, producto -> {
            Bundle bundle = new Bundle();
            bundle.putString("codigo_producto", producto.getCode());

            NavHostFragment.findNavController(CatalogoFragment.this)
                    .navigate(R.id.action_CatalogoFragment_to_DetalleProductoFragment, bundle);
        });

        binding.rvProductos.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvProductos.setAdapter(adapter);

        binding.btnToggleBuscar.setOnClickListener(v -> {
            if (binding.cardBuscador.getVisibility() == View.VISIBLE) {
                binding.cardBuscador.setVisibility(View.GONE);
                binding.editBuscarProducto.setText("");
            } else {
                binding.cardBuscador.setVisibility(View.VISIBLE);
                binding.editBuscarProducto.requestFocus();
            }
        });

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

        binding.btnVolverMenu.setOnClickListener(v ->
                NavHostFragment.findNavController(CatalogoFragment.this)
                        .navigate(R.id.action_CatalogoFragment_to_ResumenFragment)
        );
    }

    @Override
    public void onResume() {
        super.onResume();
        cargarDatosDesdeRepositorio();
    }

    private void cargarDatosDesdeRepositorio() {
        InventarioRepositorio.getInstancia().obtenerTodos(new InventarioRepositorio.OnProductosCargadosListener() {
            @Override
            public void onExito(List<Producto> listaProductos) {
                if (!isAdded() || binding == null) return;

                listaCompleta.clear();
                listaCompleta.addAll(listaProductos);

                String filtroActual = binding.editBuscarProducto.getText() != null
                        ? binding.editBuscarProducto.getText().toString()
                        : "";
                filtrarProductos(filtroActual);
            }

            @Override
            public void onError(Exception e) {
                if (!isAdded() || getContext() == null) return;
                Toast.makeText(getContext(), "Error al cargar catálogo: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void filtrarProductos(String query) {
        if (binding == null) return;

        String texto = query.trim().toLowerCase();
        List<Producto> resultado = new ArrayList<>();

        if (texto.isEmpty()) {
            resultado.addAll(listaCompleta);
        } else {
            for (Producto p : listaCompleta) {
                boolean coincideNombre = p.getName() != null && p.getName().toLowerCase().contains(texto);
                boolean coincideCodigo = p.getCode() != null && p.getCode().toLowerCase().contains(texto);
                if (coincideNombre || coincideCodigo) {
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