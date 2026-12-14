package com.spring.finalproject.repositiory;

import org.springframework.data.jpa.repository.JpaRepository;

import com.spring.finalproject.entity.Image;

public interface ImageRepositiory extends JpaRepository<Image, Integer> {

}
