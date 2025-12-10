package com.example.demo.repository;

import com.example.demo.entites.Blacklisted;
import org.springframework.data.jpa.repository.JpaRepository;
public interface BlacklistRepository extends JpaRepository<Blacklisted, String> {}
