package com.aydsii.demo.util;

import com.aydsii.demo.model.Usuario;

public final class ReglasUsuario {

    private static ReglasUsuario instance;

    private ReglasUsuario() { }

    public static synchronized ReglasUsuario getInstance() {
        if (instance == null) {
            instance = new ReglasUsuario();
        }
        return instance;
    }

    public boolean esAdministradorHabilitado(Usuario u) {
        return "ADMINISTRADOR".equals(u.getRol()) && u.isActivo();
    }

    public boolean esRecolectorHabilitado(Usuario u) {
        return "RECOLECTOR".equals(u.getRol()) && u.isActivo();
    }
}