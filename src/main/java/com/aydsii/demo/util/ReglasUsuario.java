package com.aydsii.demo.util;

import com.aydsii.demo.model.Roles;
import com.aydsii.demo.model.Usuario;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

public final class ReglasUsuario {

    public enum Accion {
        REGISTRAR_PUNTO,
        GESTIONAR_ASIGNACION,
        REGISTRAR_RECOLECCION
    }

    private static ReglasUsuario instance;

    private final Map<Accion, Set<String>> permisos;

    private ReglasUsuario() {
        Map<Accion, Set<String>> tabla = new EnumMap<>(Accion.class);
        tabla.put(Accion.REGISTRAR_PUNTO,       Set.of(Roles.ADMINISTRADOR));
        tabla.put(Accion.GESTIONAR_ASIGNACION,  Set.of(Roles.ADMINISTRADOR));
        tabla.put(Accion.REGISTRAR_RECOLECCION, Set.of(Roles.RECOLECTOR));
        this.permisos = Collections.unmodifiableMap(tabla);
    }

    public static synchronized ReglasUsuario getInstance() {
        if (instance == null) {
            instance = new ReglasUsuario();
        }
        return instance;
    }

    public boolean puedeRealizar(Usuario u, Accion accion) {
        return u.isActivo()
                && u.getRol() != null
                && permisos.getOrDefault(accion, Set.of()).contains(u.getRol());
    }
}