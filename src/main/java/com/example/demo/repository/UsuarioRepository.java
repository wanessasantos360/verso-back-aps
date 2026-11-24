package com.example.demo.repository;

import com.example.demo.model.UsuarioModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<UsuarioModel, Long> {
	Optional<UsuarioModel> findByEmail(String email);
	boolean existsByEmail(String email);
}