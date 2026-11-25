package com.example.demo.repository;

import com.example.demo.model.TagModel;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TagRepository extends JpaRepository<TagModel, Long> {

}
