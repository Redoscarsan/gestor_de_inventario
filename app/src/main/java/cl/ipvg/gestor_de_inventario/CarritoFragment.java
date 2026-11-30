package cl.ipvg.gestor_de_inventario;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import cl.ipvg.gestor_de_inventario.databinding.FragmentCarritoBinding;

public class CarritoFragment extends Fragment {

    private FragmentCarritoBinding binding;
    private final List<ItemCarrito> listaItemsCarrito = new ArrayList<>();
    private CarritoAdapter adapter;

    private final androidx.activity.result.ActivityResultLauncher<android.content.Intent> scanLauncher =
            registerForActivityResult(new androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == android.app.Activity.RESULT_OK && result.getData() != null) {
                    String barcode = result.getData().getStringExtra("SCAN_RESULT");
                    if (barcode != null && !barcode.trim().isEmpty()) {
                        agregarProductoPorCodigo(barcode.trim());
                    }
                }
            });

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ) {
        binding = FragmentCarritoBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Solo los cajeros o administradores pueden acceder al carrito de compras
        Worker actual = UserSession.getInstancia().getWorkerActual();
        if (actual == null || actual.getRol() == null || actual.getRol().get_level() < 2) {
            Toast.makeText(getContext(), "Acceso denegado: Se requieren permisos de Cajero o Administrador", Toast.LENGTH_LONG).show();
            NavHostFragment.findNavController(this).popBackStack();
            return;
        }

        adapter = new CarritoAdapter(listaItemsCarrito, this::actualizarUIContenedores);
        binding.rvCarritoItems.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvCarritoItems.setAdapter(adapter);

        binding.btnAgregarCodigoCarrito.setOnClickListener(v -> {
            String codigo = binding.editCodigoCarrito.getText() != null ?
                    binding.editCodigoCarrito.getText().toString().trim() : "";
            if (TextUtils.isEmpty(codigo)) {
                binding.editCodigoCarrito.setError(getString(R.string.err_campo_requerido));
                return;
            }
            agregarProductoPorCodigo(codigo);
            binding.editCodigoCarrito.setText("");
        });

        binding.btnEscanearCarrito.setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(getContext(), ScanActivity.class);
            scanLauncher.launch(intent);
        });

        binding.btnPagarCarrito.setOnClickListener(v -> procesarPagoVenta());

        actualizarUIContenedores();
    }

    private void agregarProductoPorCodigo(String codigo) {
        if (getContext() == null || codigo == null) return;

        Producto p = InventarioRepositorio.getInstancia().obtenerPorCodigo(codigo);

        if (p == null) {
            Toast.makeText(getContext(), R.string.msg_producto_no_encontrado, Toast.LENGTH_SHORT).show();
            return;
        }

        if (p.getStock() <= 0) {
            Toast.makeText(getContext(), R.string.msg_stock_insuficiente, Toast.LENGTH_SHORT).show();
            return;
        }

        // Buscar si ya está en el carrito
        ItemCarrito existente = null;
        for (ItemCarrito item : listaItemsCarrito) {
            if (item.getProducto() != null && item.getProducto().getCode() != null &&
                    item.getProducto().getCode().equalsIgnoreCase(p.getCode())) {
                existente = item;
                break;
            }
        }

        if (existente != null) {
            if (existente.getCantidad() < p.getStock()) {
                existente.setCantidad(existente.getCantidad() + 1);
                Toast.makeText(getContext(), "Cantidad incrementada (+1): " + p.getName(), Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(getContext(), "Stock máximo disponible alcanzado en bodega (" + p.getStock() + " un.)", Toast.LENGTH_SHORT).show();
            }
        } else {
            listaItemsCarrito.add(new ItemCarrito(p, 1));
            Toast.makeText(getContext(), "Producto agregado al carrito: " + p.getName(), Toast.LENGTH_SHORT).show();
        }

        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }

        actualizarUIContenedores();
    }

    private void actualizarUIContenedores() {
        if (binding == null) return;

        long totalSumado = 0;
        for (ItemCarrito item : listaItemsCarrito) {
            totalSumado += item.getSubtotalCalculado();
        }

        binding.txtTotalCarrito.setText(String.format(Locale.GERMANY, "$ %,d", totalSumado));

        if (listaItemsCarrito.isEmpty()) {
            binding.txtCarritoVacio.setVisibility(View.VISIBLE);
            binding.rvCarritoItems.setVisibility(View.GONE);
            binding.btnPagarCarrito.setEnabled(false);
        } else {
            binding.txtCarritoVacio.setVisibility(View.GONE);
            binding.rvCarritoItems.setVisibility(View.VISIBLE);
            binding.btnPagarCarrito.setEnabled(true);
        }
    }

    private void procesarPagoVenta() {
        if (getContext() == null || listaItemsCarrito.isEmpty()) return;

        long totalSumado = 0;
        for (ItemCarrito item : listaItemsCarrito) {
            totalSumado += item.getSubtotalCalculado();
        }

        String totalStr = String.format(Locale.GERMANY, "$ %,d", totalSumado);

        new MaterialAlertDialogBuilder(getContext())
                .setTitle("Confirmar Pago de Venta")
                .setMessage("Monto Total a Cobrar: " + totalStr + "\n¿Deseas procesar el pago y descontar las unidades del inventario?")
                .setPositiveButton("Confirmar y Pagar", (dialog, which) -> {
                    binding.btnPagarCarrito.setEnabled(false);

                    final int[] procesados = {0};
                    final int totalItems = listaItemsCarrito.size();

                    for (ItemCarrito item : listaItemsCarrito) {
                        int nuevoStock = item.getProducto().getStock() - item.getCantidad();
                        if (nuevoStock < 0) nuevoStock = 0;

                        InventarioRepositorio.getInstancia().actualizarStock(
                                item.getProducto().getCode(),
                                nuevoStock,
                                new InventarioRepositorio.OnOperacionListener() {
                                    @Override
                                    public void onCompletado() {
                                        procesados[0]++;
                                        if (procesados[0] >= totalItems) {
                                            if (!isAdded() || getContext() == null) return;
                                            listaItemsCarrito.clear();
                                            if (adapter != null) adapter.notifyDataSetChanged();
                                            actualizarUIContenedores();
                                            Toast.makeText(getContext(), R.string.msg_venta_exitosa, Toast.LENGTH_LONG).show();
                                        }
                                    }

                                    @Override
                                    public void onError(Exception e) {
                                        procesados[0]++;
                                        if (procesados[0] >= totalItems) {
                                            if (!isAdded() || getContext() == null) return;
                                            listaItemsCarrito.clear();
                                            if (adapter != null) adapter.notifyDataSetChanged();
                                            actualizarUIContenedores();
                                            Toast.makeText(getContext(), "Venta procesada con algunas advertencias.", Toast.LENGTH_SHORT).show();
                                        }
                                    }
                                }
                        );
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
