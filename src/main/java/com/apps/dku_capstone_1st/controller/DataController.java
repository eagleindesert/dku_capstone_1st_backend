package com.apps.dku_capstone_1st.controller;

import com.apps.dku_capstone_1st.entity.Data;
import com.apps.dku_capstone_1st.service.DataService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
public class DataController {
    private final DataService dataService;

    public DataController(DataService userService) {
        this.dataService = userService;
    }

    @GetMapping
    public List<Data> getAllUsers() {
        return dataService.getAllUsers();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Data> getUserById(@PathVariable Long id) {
        Optional<Data> user = dataService.getUserById(id);
        return user.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Data createUser(@RequestBody Data user) {
        return dataService.saveUser(user);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Data> updateUser(@PathVariable Long id, @RequestBody Data userDetails) {
        Optional<Data> optionalUser = dataService.getUserById(id);
        if (optionalUser.isPresent()) {
            Data existingUser = optionalUser.get();
            existingUser.setName(userDetails.getName());
            existingUser.setEmail(userDetails.getEmail());
            return ResponseEntity.ok(dataService.saveUser(existingUser));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        Optional<Data> user = dataService.getUserById(id);
        if (user.isPresent()) {
            dataService.deleteUser(id);
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
