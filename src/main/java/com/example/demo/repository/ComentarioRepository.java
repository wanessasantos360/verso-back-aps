package com.example.demo.repository;

import com.example.demo.model.ComentarioModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ComentarioRepository extends JpaRepository<ComentarioModel, Long> {

	List<ComentarioModel> findByLivroId(Long livroId);

}
