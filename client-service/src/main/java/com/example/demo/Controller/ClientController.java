package com.example.demo.Controller;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.demo.entites.Client;
import com.example.demo.services.ClientService;
@RestController
@RequestMapping("/clients")
public class ClientController {
    private final ClientService svc;
    public ClientController(ClientService svc){ this.svc = svc; }

    @GetMapping("/{cin}")
    public ResponseEntity<Client> get(@PathVariable String cin){
        return svc.findByCin(cin).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Client> create(@RequestBody Client client){
        return ResponseEntity.ok(svc.save(client));
    }

    @PutMapping("/{cin}")
    public ResponseEntity<Client> update(@PathVariable String cin, @RequestBody Client client){
        client.setCin(cin);
        return ResponseEntity.ok(svc.save(client));
    }
}