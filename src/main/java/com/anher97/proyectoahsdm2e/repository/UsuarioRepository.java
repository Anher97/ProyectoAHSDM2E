package com.anher97.proyectoahsdm2e.repository;

import com.anher97.proyectoahsdm2e.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    Optional<Usuario> findByEmail(String email);

    Optional<Usuario> findByApodo(String apodo);

    List<Usuario> findAllByEmailAndBorradoFalse(String email);
    List<Usuario> findAllByApodoAndBorradoFalse(String apodo);

    boolean existsByApodo(String apodo);

    boolean existsByEmail(String email);
}
