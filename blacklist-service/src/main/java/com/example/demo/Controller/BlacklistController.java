package com.example.demo.Controller;

import org.springframework.web.bind.annotation.RestController;

import com.example.demo.entites.Blacklisted;
import com.example.demo.repository.BlacklistRepository;

import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;
@RestController
@RequestMapping("/blacklist")
public class BlacklistController {
    private final BlacklistRepository repo;
    public BlacklistController(BlacklistRepository repo){ this.repo = repo; }

    @GetMapping("/{cin}")
    public Map<String, Boolean> check(@PathVariable String cin){
        Optional<Blacklisted> b = repo.findById(cin);
        return Map.of("blocked", b.isPresent());
    }

    @PostMapping
    public Blacklisted add(@RequestBody Blacklisted b){ return repo.save(b); }
}
