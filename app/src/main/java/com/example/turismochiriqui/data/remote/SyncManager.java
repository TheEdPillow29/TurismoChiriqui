package com.example.turismochiriqui.data.remote;

import android.content.Context;
import android.util.Log;

import com.example.turismochiriqui.data.local.ActividadDAO;
import com.example.turismochiriqui.data.local.ClienteDAO;
import com.example.turismochiriqui.data.local.ProveedorDAO;
import com.example.turismochiriqui.data.local.PromocionDAO;
import com.example.turismochiriqui.data.local.ReservaDAO;
import com.example.turismochiriqui.data.local.RolDAO;
import com.example.turismochiriqui.data.local.ServicioActividadDAO;
import com.example.turismochiriqui.data.local.ServicioDAO;
import com.example.turismochiriqui.data.local.UsuarioDAO;
import com.example.turismochiriqui.data.model.Actividad;
import com.example.turismochiriqui.data.model.Cliente;
import com.example.turismochiriqui.data.model.Promocion;
import com.example.turismochiriqui.data.model.Proveedor;
import com.example.turismochiriqui.data.model.Reserva;
import com.example.turismochiriqui.data.model.Rol;
import com.example.turismochiriqui.data.model.Servicio;
import com.example.turismochiriqui.data.model.ServicioActividad;
import com.example.turismochiriqui.data.model.Usuario;
import com.google.firebase.firestore.DocumentChange;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

/**
 * SyncManager — el "traductor" bidireccional entre Firestore (no relacional / nube)
 * y SQLite (relacional / local en el teléfono).
 *
 * LECTURA (Firebase -> SQLite):
 *   Usa listeners en tiempo real (addSnapshotListener). Cada vez que algo cambia en
 *   Firestore -sin importar qué dispositivo lo originó-, este código lo refleja
 *   automáticamente en el SQLite local mediante los DAO ya existentes (todos con
 *   CONFLICT_REPLACE, por lo que es seguro llamarlos aunque el dato ya exista =
 *   resuelve el problema del "eco").
 *
 * ESCRITURA (SQLite -> Firebase):
 *   Método genérico subir(coleccion, id, modelo) que usa Firestore .set(objeto).
 *   Como todos nuestros modelos ya tienen constructor vacío + getters, Firestore
 *   los serializa automáticamente sin necesidad de mapear campo por campo.
 *
 * CONTROL POR ROL:
 *   - iniciarComoAdministrador(): sincroniza TODO (catálogo completo + todas las reservas).
 *   - iniciarComoCliente(clienteId): sincroniza solo el catálogo compartido
 *     (Servicios, Actividades, itinerarios, Promociones) y ÚNICAMENTE las reservas
 *     que pertenecen a ese cliente (filtro whereEqualTo). NO sincroniza Proveedores
 *     (información interna de la empresa) ni las reservas/datos de otros clientes.
 */
public class SyncManager {

    private static final String TAG = "SyncManager";

    private final Context context;
    private final FirebaseFirestore firestore;

    private final RolDAO rolDAO;
    private final UsuarioDAO usuarioDAO;
    private final ClienteDAO clienteDAO;
    private final ProveedorDAO proveedorDAO;
    private final ActividadDAO actividadDAO;
    private final ServicioDAO servicioDAO;
    private final ServicioActividadDAO servicioActividadDAO;
    private final PromocionDAO promocionDAO;
    private final ReservaDAO reservaDAO;

    private final List<ListenerRegistration> listenersActivos = new ArrayList<>();

    public SyncManager(Context context) {
        this.context = context.getApplicationContext();
        this.firestore = FirebaseFirestore.getInstance();

        this.rolDAO = new RolDAO(context);
        this.usuarioDAO = new UsuarioDAO(context);
        this.clienteDAO = new ClienteDAO(context);
        this.proveedorDAO = new ProveedorDAO(context);
        this.actividadDAO = new ActividadDAO(context);
        this.servicioDAO = new ServicioDAO(context);
        this.servicioActividadDAO = new ServicioActividadDAO(context);
        this.promocionDAO = new PromocionDAO(context);
        this.reservaDAO = new ReservaDAO(context);
    }

    // =====================================================================
    // INICIO DE SINCRONIZACIÓN SEGÚN EL ROL
    // =====================================================================

    /** Llamar una sola vez cuando el Administrador entra a AdminActivity. */
    public void iniciarComoAdministrador() {
        detener();

        // 1. PRIMERO descargamos los Roles
        firestore.collection("rol").get().addOnSuccessListener(rolSnapshots -> {
            for (com.google.firebase.firestore.DocumentSnapshot doc : rolSnapshots.getDocuments()) {
                Rol rol = doc.toObject(Rol.class);
                if (rol != null) {
                    rol.setId(doc.getId());
                    rolDAO.insertarOActualizarRol(rol);
                }
            }
            Log.d(TAG, "Roles base sincronizados localmente.");

            // 2. SEGUNDO: Descargamos los Usuarios de manera síncrona para evitar el error de Llave Foránea en Clientes
            firestore.collection("usuario").get().addOnSuccessListener(userSnapshots -> {
                for (com.google.firebase.firestore.DocumentSnapshot doc : userSnapshots.getDocuments()) {
                    Usuario u = doc.toObject(Usuario.class);
                    if (u != null) {
                        u.setId(doc.getId());
                        usuarioDAO.insertarOActualizarUsuario(u);
                    }
                }
                Log.d(TAG, "Usuarios base sincronizados localmente.");

                // 3. TERCERO: Una vez que Roles y Usuarios existen en SQLite, activamos los listeners en tiempo real
                escucharRoles();
                escucharUsuarios();
                escucharProveedores();
                escucharActividades();
                escucharServicios();
                escucharServicioActividades();
                escucharPromociones();
                escucharClientes(null); // Ahora es 100% seguro guardar clientes
                escucharReservas(null);

                Log.d(TAG, "Sincronización iniciada como ADMINISTRADOR (acceso completo)");

            }).addOnFailureListener(e -> {
                Log.e(TAG, "Error crítico al precargar usuarios para las foreign keys", e);
            });

        }).addOnFailureListener(e -> {
            Log.e(TAG, "Error crítico al precargar roles para las foreign keys", e);
        });
    }

    /** Llamar una sola vez cuando el Cliente entra a HomeActivity, pasando su clienteId real. */
    /** Llamar una sola vez cuando el Cliente entra a HomeActivity, pasando su clienteId real. */
    public void iniciarComoCliente(String clienteId) {
        detener();

        // Agregamos escucharProveedores() para que existan localmente
        // y las actividades puedan enlazar su FK (proveedorId) sin romper SQLite.
        escucharProveedores();

        escucharActividades();
        escucharServicios();
        escucharServicioActividades();
        escucharPromociones();
        escucharReservas(clienteId);

        Log.d(TAG, "Sincronización iniciada como CLIENTE (clienteId=" + clienteId + ")");
    }

    /** Llamar en onStop()/onDestroy() de la Activity para apagar todos los listeners. */
    public void detener() {
        for (ListenerRegistration registro : listenersActivos) {
            registro.remove();
        }
        listenersActivos.clear();
    }

    // =====================================================================
    // LECTURA EN TIEMPO REAL — Firebase -> SQLite
    // =====================================================================

    private void escucharRoles() {
        ListenerRegistration reg = firestore.collection("rol")
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null || snapshots == null) return;
                    for (DocumentChange dc : snapshots.getDocumentChanges()) {
                        Rol rol = dc.getDocument().toObject(Rol.class);
                        if (rol == null) continue;
                        rol.setId(dc.getDocument().getId());
                        if (dc.getType() != DocumentChange.Type.REMOVED) {
                            rolDAO.insertarOActualizarRol(rol);
                        }
                    }
                });
        listenersActivos.add(reg);
    }

    private void escucharUsuarios() {
        ListenerRegistration reg = firestore.collection("usuario")
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null || snapshots == null) return;
                    for (DocumentChange dc : snapshots.getDocumentChanges()) {
                        Usuario u = dc.getDocument().toObject(Usuario.class);
                        if (u == null) continue;
                        u.setId(dc.getDocument().getId());
                        if (dc.getType() != DocumentChange.Type.REMOVED) {
                            usuarioDAO.insertarOActualizarUsuario(u);
                        }
                    }
                });
        listenersActivos.add(reg);
    }

    private void escucharClientes(String soloClienteId) {
        Query query = firestore.collection("clientes");
        if (soloClienteId != null) {
            query = query.whereEqualTo("id", soloClienteId);
        }
        ListenerRegistration reg = query.addSnapshotListener((snapshots, error) -> {
            if (error != null || snapshots == null) return;
            for (DocumentChange dc : snapshots.getDocumentChanges()) {
                Cliente c = dc.getDocument().toObject(Cliente.class);
                if (c == null) continue;
                c.setId(dc.getDocument().getId());
                if (dc.getType() != DocumentChange.Type.REMOVED) {
                    try {
                        // Blindamos la inserción para que un error de FK no crashee la app
                        clienteDAO.insertarCliente(c);
                    } catch (Exception e) {
                        Log.w(TAG, "Advertencia: No se pudo insertar el cliente " + c.getId()
                                + " porque su usuario asociado aún no está listo localmente: " + e.getMessage());
                    }
                }
            }
        });
        listenersActivos.add(reg);
    }

    private void escucharProveedores() {
        ListenerRegistration reg = firestore.collection("proveedores")
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null || snapshots == null) return;
                    for (DocumentChange dc : snapshots.getDocumentChanges()) {
                        Proveedor p = dc.getDocument().toObject(Proveedor.class);
                        if (p == null) continue;
                        p.setId(dc.getDocument().getId());
                        if (dc.getType() == DocumentChange.Type.REMOVED) {
                            proveedorDAO.eliminarProveedor(p.getId());
                        } else {
                            proveedorDAO.insertarProveedor(p);
                        }
                    }
                });
        listenersActivos.add(reg);
    }

    private void escucharActividades() {
        ListenerRegistration reg = firestore.collection("actividades")
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null || snapshots == null) return;
                    for (DocumentChange dc : snapshots.getDocumentChanges()) {
                        Actividad a = dc.getDocument().toObject(Actividad.class);
                        if (a == null) continue;
                        a.setId(dc.getDocument().getId());
                        if (dc.getType() == DocumentChange.Type.REMOVED) {
                            actividadDAO.eliminarActividad(a.getId());
                        } else {
                            actividadDAO.insertarActividad(a);
                        }
                    }
                });
        listenersActivos.add(reg);
    }

    private void escucharServicios() {
        ListenerRegistration reg = firestore.collection("servicios")
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null || snapshots == null) return;
                    for (DocumentChange dc : snapshots.getDocumentChanges()) {
                        Servicio s = dc.getDocument().toObject(Servicio.class);
                        if (s == null) continue;
                        s.setId(dc.getDocument().getId());
                        if (dc.getType() == DocumentChange.Type.REMOVED) {
                            servicioDAO.eliminarServicio(s.getId());
                        } else {
                            servicioDAO.insertarServicio(s);
                        }
                    }
                });
        listenersActivos.add(reg);
    }

    private void escucharServicioActividades() {
        ListenerRegistration reg = firestore.collection("servicio_actividades")
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null || snapshots == null) return;
                    for (DocumentChange dc : snapshots.getDocumentChanges()) {
                        ServicioActividad sa = dc.getDocument().toObject(ServicioActividad.class);
                        if (sa == null) continue;
                        sa.setId(dc.getDocument().getId());
                        if (dc.getType() == DocumentChange.Type.REMOVED) {
                            servicioActividadDAO.eliminarActividadDelItinerario(sa.getId());
                        } else {
                            servicioActividadDAO.insertarServicioActividad(sa);
                        }
                    }
                });
        listenersActivos.add(reg);
    }

    private void escucharPromociones() {
        ListenerRegistration reg = firestore.collection("promociones")
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null || snapshots == null) return;
                    for (DocumentChange dc : snapshots.getDocumentChanges()) {
                        Promocion p = dc.getDocument().toObject(Promocion.class);
                        if (p == null) continue;
                        p.setId(dc.getDocument().getId());
                        if (dc.getType() == DocumentChange.Type.REMOVED) {
                            promocionDAO.eliminarPromocion(p.getId());
                        } else {
                            promocionDAO.insertarPromocion(p);
                        }
                    }
                });
        listenersActivos.add(reg);
    }

    private void escucharReservas(String soloClienteId) {
        Query query = firestore.collection("reservas");
        if (soloClienteId != null) {
            query = query.whereEqualTo("clienteId", soloClienteId);
        }
        ListenerRegistration reg = query.addSnapshotListener((snapshots, error) -> {
            if (error != null || snapshots == null) return;
            for (DocumentChange dc : snapshots.getDocumentChanges()) {
                Reserva r = dc.getDocument().toObject(Reserva.class);
                if (r == null) continue;
                r.setId(dc.getDocument().getId());
                if (dc.getType() != DocumentChange.Type.REMOVED) {
                    reservaDAO.upsertReserva(r);
                }
            }
        });
        listenersActivos.add(reg);
    }

    // =====================================================================
    // ESCRITURA — SQLite -> Firebase (genérico, reutilizable para cualquier entidad)
    // =====================================================================

    /**
     * Sube (crea o actualiza) un documento en Firestore.
     * Llamar DESPUÉS de haber guardado el mismo dato en SQLite localmente.
     *
     * Ejemplo, justo después de proveedorDAO.insertarProveedor(nuevo):
     *   new SyncManager(requireContext()).subir("proveedores", nuevo.getId(), nuevo);
     */
    public void subir(String coleccion, String id, Object modelo) {
        firestore.collection(coleccion)
                .document(id)
                .set(modelo)
                .addOnSuccessListener(aVoid -> Log.d(TAG, "Subido a Firebase: " + coleccion + "/" + id))
                .addOnFailureListener(e -> Log.e(TAG, "Error subiendo " + coleccion + "/" + id, e));
    }

    /**
     * Elimina un documento en Firestore.
     * Llamar DESPUÉS de haber eliminado el mismo dato en SQLite localmente.
     *
     * Ejemplo, justo después de proveedorDAO.eliminarProveedor(id):
     *   new SyncManager(requireContext()).eliminar("proveedores", id);
     */
    public void eliminar(String coleccion, String id) {
        firestore.collection(coleccion)
                .document(id)
                .delete()
                .addOnSuccessListener(aVoid -> Log.d(TAG, "Eliminado en Firebase: " + coleccion + "/" + id))
                .addOnFailureListener(e -> Log.e(TAG, "Error eliminando " + coleccion + "/" + id, e));
    }


    // =====================================================================
    // MÉTODOS PUNTUALES DE DESCARGA (Para el Login / MainActivity)
    // =====================================================================

    /** Descarga los usuarios una sola vez para permitir el login offline */
    /** Descarga los roles primero y luego los usuarios para permitir el login offline de forma segura */
    public void descargarUsuariosASqlite() {
        // 1. Primero aseguramos los roles en SQLite
        firestore.collection("rol")
                .get()
                .addOnSuccessListener(rolSnapshots -> {
                    for (com.google.firebase.firestore.DocumentSnapshot rolDoc : rolSnapshots.getDocuments()) {
                        Rol rol = rolDoc.toObject(Rol.class);
                        if (rol != null) {
                            if (rol.getId() == null || rol.getId().isEmpty()) {
                                rol.setId(rolDoc.getId());
                            }
                            rolDAO.insertarOActualizarRol(rol);
                        }
                    }
                    Log.d(TAG, "Roles precargados para login.");

                    // 2. Una vez guardados los roles, descargamos e insertamos los usuarios
                    firestore.collection("usuario")
                            .get()
                            .addOnSuccessListener(queryDocumentSnapshots -> {
                                for (com.google.firebase.firestore.DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                                    Usuario u = doc.toObject(Usuario.class);
                                    if (u != null) {
                                        if (u.getId() == null || u.getId().isEmpty()) {
                                            u.setId(doc.getId());
                                        }
                                        usuarioDAO.insertarOActualizarUsuario(u);
                                    }
                                }
                                Log.d(TAG, "Usuarios descargados exitosamente a SQLite");
                            })
                            .addOnFailureListener(e -> Log.e(TAG, "Error descargando usuarios", e));

                })
                .addOnFailureListener(e -> Log.e(TAG, "Error descargando roles previos al login", e));
    }

    /** Descarga los roles una sola vez para la app */
    public void descargarRolesASqlite() {
        firestore.collection("rol")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    for (com.google.firebase.firestore.DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                        Rol rol = doc.toObject(Rol.class);
                        if (rol != null) {
                            if (rol.getId() == null || rol.getId().isEmpty()) {
                                rol.setId(doc.getId());
                            }
                            rolDAO.insertarOActualizarRol(rol);
                        }
                    }
                    Log.d(TAG, "Roles descargados exitosamente a SQLite");
                })
                .addOnFailureListener(e -> Log.e(TAG, "Error descargando roles", e));
    }

}
