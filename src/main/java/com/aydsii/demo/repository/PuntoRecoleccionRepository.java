package com.aydsii.demo.repository;

import com.aydsii.demo.model.PuntoRecoleccion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PuntoRecoleccionRepository extends JpaRepository<PuntoRecoleccion, Integer> {
    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByDireccionIgnoreCase(String direccion);
}