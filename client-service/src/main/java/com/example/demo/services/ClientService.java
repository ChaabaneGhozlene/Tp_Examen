package com.example.demo.services;

import org.springframework.stereotype.Service;

import com.example.demo.entites.Client;
import com.example.demo.repository.ClientRepository;

import java.util.Optional;

@Service
public class ClientService {
    private final ClientRepository repo;
    public ClientService(ClientRepository repo){ this.repo = repo; }

    public Client save(Client c){ return repo.save(c); }
    public Optional<Client> findByCin(String cin){ return repo.findById(cin); }
}