package cl.ipvg.gestor_de_inventario;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.google.firebase.firestore.FirebaseFirestore;

import cl.ipvg.gestor_de_inventario.databinding.FragmentRegistrarProductoBinding;

public class RegistrarProductoFragment extends Fragment {

    private FirebaseFirestore db;
    private FragmentRegistrarProductoBinding binding;

    private final androidx.activity.result.ActivityResultLauncher<android.content.Intent> scanLauncher =
            registerForActivityResult(new androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == android.app.Activity.RESULT_OK && result.getData() != null) {
                    String barcode = result.getData().getStringExtra("SCAN_RESULT");
                    if (barcode != null && binding != null) {
                        binding.editCodigoProducto.setText(barcode);
                        Toast.makeText(getContext(), "Código escaneado: " + barcode, Toast.LENGTH_SHORT).show();
                    }
                }
            });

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

        Worker actual = UserSession.getInstancia().getWorkerActual();
        if (actual == null || actual.getRol() == null || actual.getRol().get_level() < 3) {
            Toast.makeText(getContext(), "Acceso denegado: Solo los Administradores pueden registrar productos", Toast.LENGTH_LONG).show();
            NavHostFragment.findNavController(this).popBackStack();
            return;
        }

        db = FirebaseFirestore.getInstance();

        binding.btnGuardarProducto.setOnClickListener(v -> {
            binding.editNombreProducto.setError(null);
            binding.editCodigoProducto.setError(null);
            binding.editStockProducto.setError(null);
            binding.editPrecioProducto.setError(null);

            String nombre = binding.editNombreProducto.getText().toString().trim();
            String codigo = binding.editCodigoProducto.getText().toString().trim().toUpperCase(java.util.Locale.ROOT);
            String stockStr = binding.editStockProducto.getText().toString().trim();
            String precioStr = binding.editPrecioProducto.getText().toString().trim();

            boolean hayError = false;

            if (nombre.isEmpty()) {
                binding.editNombreProducto.setError(getString(R.string.err_campo_requerido));
                hayError = true;
            }

            if (codigo.isEmpty()) {
                binding.editCodigoProducto.setError(getString(R.string.err_campo_requerido));
                hayError = true;
            } else if (InventarioRepositorio.getInstancia().obtenerPorCodigo(codigo) != null) {
                binding.editCodigoProducto.setError(getString(R.string.msg_codigo_duplicado));
                hayError = true;
            }

            int stock = 0;
            if (stockStr.isEmpty()) {
                binding.editStockProducto.setError(getString(R.string.err_campo_requerido));
                hayError = true;
            } else {
                try {
                    stock = Integer.parseInt(stockStr);
                    if (stock < 0) {
                        binding.editStockProducto.setError(getString(R.string.msg_stock_invalido));
                        hayError = true;
                    }
                } catch (NumberFormatException e) {
                    binding.editStockProducto.setError(getString(R.string.msg_stock_invalido));
                    hayError = true;
                }
            }

            long precioValor = 0;
            if (precioStr.isEmpty()) {
                binding.editPrecioProducto.setError(getString(R.string.err_campo_requerido));
                hayError = true;
            } else {
                String precioLimpio = precioStr.replace("$", "").trim();
                if (precioLimpio.isEmpty() || !precioLimpio.matches("^[0-9]+(?:\\.[0-9]+)*$")) {
                    binding.editPrecioProducto.setError(getString(R.string.msg_precio_invalido));
                    hayError = true;
                } else {
                    try {
                        precioValor = Long.parseLong(precioLimpio.replace(".", ""));
                        if (precioValor <= 0) {
                            binding.editPrecioProducto.setError(getString(R.string.msg_precio_invalido));
                            hayError = true;
                        }
                    } catch (NumberFormatException e) {
                        binding.editPrecioProducto.setError(getString(R.string.msg_precio_invalido));
                        hayError = true;
                    }
                }
            }

            if (hayError) {
                return;
            }

            String precioFormateado = String.format(java.util.Locale.GERMANY, "$ %,d", precioValor);

            Producto nuevoProducto = new Producto(nombre, codigo, stock, precioFormateado, stock > 0);

            createProducto(nuevoProducto);
        });

        binding.btnEscanearCodigo.setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(getContext(), ScanActivity.class);
            scanLauncher.launch(intent);
        });

        binding.btnCancelarRegistro.setOnClickListener(v ->
                NavHostFragment.findNavController(RegistrarProductoFragment.this)
                        .navigate(R.id.action_RegistrarProductoFragment_to_ResumenFragment)
        );
    }

    public void createProducto(Producto producto) {
        db.collection("productos")
                .add(producto)
                .addOnSuccessListener(documentReference -> {
                    if (getContext() != null) {
                        Toast.makeText(getContext(), R.string.msg_producto_guardado, Toast.LENGTH_SHORT).show();

                        NavHostFragment.findNavController(RegistrarProductoFragment.this)
                                .navigate(R.id.action_RegistrarProductoFragment_to_CatalogoFragment);
                    }
                })
                .addOnFailureListener(e -> {
                    if (getContext() != null) {
                        Toast.makeText(getContext(), "Error al guardar en Firebase: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
