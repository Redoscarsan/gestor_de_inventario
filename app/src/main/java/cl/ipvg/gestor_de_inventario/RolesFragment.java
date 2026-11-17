package cl.ipvg.gestor_de_inventario;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

import cl.ipvg.gestor_de_inventario.databinding.FragmentRolesBinding;

public class RolesFragment extends Fragment {

    private FragmentRolesBinding binding;
    private FirebaseFirestore db;
    private final List<WorkerItem> listaWorkers = new ArrayList<>();
    private WorkerAdapter adapter;

    public static class WorkerItem {
        public String docId;
        public Worker worker;

        public WorkerItem(String docId, Worker worker) {
            this.docId = docId;
            this.worker = worker;
        }
    }

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ) {
        binding = FragmentRolesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = FirebaseFirestore.getInstance();

        // Validar seguridad: Solo el nivel 3 (Administrador) puede ver este fragmento
        Worker actual = UserSession.getInstancia().getWorkerActual();
        if (actual == null || actual.getRol() == null || actual.getRol().get_level() < 3) {
            Toast.makeText(getContext(), "Acceso restringido: Requiere permisos de Administrador", Toast.LENGTH_LONG).show();
            NavHostFragment.findNavController(this).popBackStack();
            return;
        }

        adapter = new WorkerAdapter(listaWorkers);
        binding.rvWorkers.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvWorkers.setAdapter(adapter);

        cargarTrabajadoresDesdeFirestore();
    }

    private void cargarTrabajadoresDesdeFirestore() {
        db.collection("Worker")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    listaWorkers.clear();
                    for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                        Worker w = doc.toObject(Worker.class);
                        if (w != null) {
                            listaWorkers.add(new WorkerItem(doc.getId(), w));
                        }
                    }

                    if (adapter != null) {
                        adapter.notifyDataSetChanged();
                    }

                    if (binding != null) {
                        if (listaWorkers.isEmpty()) {
                            binding.txtSinWorkers.setVisibility(View.VISIBLE);
                            binding.rvWorkers.setVisibility(View.GONE);
                        } else {
                            binding.txtSinWorkers.setVisibility(View.GONE);
                            binding.rvWorkers.setVisibility(View.VISIBLE);
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    if (getContext() != null) {
                        Toast.makeText(getContext(), "Error al cargar trabajadores: " + e.getLocalizedMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private class WorkerAdapter extends RecyclerView.Adapter<WorkerAdapter.WorkerViewHolder> {
        private final List<WorkerItem> items;

        public WorkerAdapter(List<WorkerItem> items) {
            this.items = items;
        }

        @NonNull
        @Override
        public WorkerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_worker, parent, false);
            return new WorkerViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull WorkerViewHolder holder, int position) {
            WorkerItem item = items.get(position);
            Worker w = item.worker;

            String nombreCompleto = (w.get_first_name() != null ? w.get_first_name() : "") + " " +
                    (w.get_second_name() != null ? w.get_second_name() : "");
            holder.txtNombre.setText(nombreCompleto.trim());
            holder.txtRun.setText("RUN: " + (w.get_run() != null ? w.get_run() : "---"));
            holder.txtCiudad.setText(w.get_city() != null ? w.get_city() : "");

            Role rol = w.getRol();
            String nombreRol = rol != null && rol.get_role_name() != null ? rol.get_role_name().toUpperCase() : "SIN ROL";
            holder.txtRol.setText(nombreRol);

            holder.btnEditarRol.setOnClickListener(v -> mostrarDialogoCambiarRol(item));
            holder.btnEliminarWorker.setOnClickListener(v -> mostrarDialogoEliminar(item));
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        class WorkerViewHolder extends RecyclerView.ViewHolder {
            TextView txtNombre, txtRun, txtCiudad, txtRol;
            View btnEditarRol, btnEliminarWorker;

            public WorkerViewHolder(@NonNull View itemView) {
                super(itemView);
                txtNombre = itemView.findViewById(R.id.txtWorkerNombre);
                txtRun = itemView.findViewById(R.id.txtWorkerRun);
                txtCiudad = itemView.findViewById(R.id.txtWorkerCiudad);
                txtRol = itemView.findViewById(R.id.txtWorkerRol);
                btnEditarRol = itemView.findViewById(R.id.btnEditarRol);
                btnEliminarWorker = itemView.findViewById(R.id.btnEliminarWorker);
            }
        }
    }

    private boolean esMismaCuenta(String docId) {
        // Un administrador no puede borrar ni modificar su propia cuenta
        FirebaseUser current = FirebaseAuth.getInstance().getCurrentUser();
        return current != null && current.getUid().equals(docId);
    }

    private void mostrarDialogoCambiarRol(WorkerItem item) {
        if (getContext() == null) return;

        if (esMismaCuenta(item.docId)) {
            Toast.makeText(getContext(), "No puedes modificar tu propia cuenta de Administrador.", Toast.LENGTH_SHORT).show();
            return;
        }

        String[] opcionesRoles = {"Reponedor (Nivel 1)", "Cajero (Nivel 2)", "Administrador (Nivel 3)"};
        final int[] seleccion = {0};

        Role rolActual = item.worker.getRol();
        if (rolActual != null) {
            if (rolActual.get_level() == 2) seleccion[0] = 1;
            else if (rolActual.get_level() == 3) seleccion[0] = 2;
        }

        new MaterialAlertDialogBuilder(getContext())
                .setTitle("Asignar Rol a " + item.worker.get_first_name())
                .setSingleChoiceItems(opcionesRoles, seleccion[0], (dialog, which) -> seleccion[0] = which)
                .setPositiveButton("Guardar", (dialog, which) -> {
                    Role nuevoRol;
                    if (seleccion[0] == 0) {
                        nuevoRol = new Role("Reponedor", "Acceso a consulta de inventario", 1, "REPONEDOR");
                    } else if (seleccion[0] == 1) {
                        nuevoRol = new Role("Cajero", "Acceso a consulta y ajuste de stock", 2, "CAJERO");
                    } else {
                        nuevoRol = new Role("Administrador", "Acceso total a la aplicación y personal", 3, "ADMINISTRADOR");
                    }

                    db.collection("Worker")
                            .document(item.docId)
                            .update("rol", nuevoRol)
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(getContext(), "Rol actualizado correctamente", Toast.LENGTH_SHORT).show();
                                cargarTrabajadoresDesdeFirestore();
                            })
                            .addOnFailureListener(e -> Toast.makeText(getContext(), "Error al actualizar rol: " + e.getLocalizedMessage(), Toast.LENGTH_LONG).show());
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void mostrarDialogoEliminar(WorkerItem item) {
        if (getContext() == null) return;

        if (esMismaCuenta(item.docId)) {
            Toast.makeText(getContext(), "No puedes eliminar tu propia cuenta de Administrador.", Toast.LENGTH_SHORT).show();
            return;
        }

        new MaterialAlertDialogBuilder(getContext())
                .setTitle("¿Eliminar Trabajador?")
                .setMessage("¿Estás seguro de que deseas eliminar a " + item.worker.get_first_name() + " del sistema?")
                .setPositiveButton("Sí, Eliminar", (dialog, which) -> {
                    db.collection("Worker")
                            .document(item.docId)
                            .delete()
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(getContext(), "Trabajador eliminado del sistema", Toast.LENGTH_SHORT).show();
                                cargarTrabajadoresDesdeFirestore();
                            })
                            .addOnFailureListener(e -> Toast.makeText(getContext(), "Error al eliminar: " + e.getLocalizedMessage(), Toast.LENGTH_LONG).show());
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
