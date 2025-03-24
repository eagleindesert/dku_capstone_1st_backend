package com.apps.dku_capstone_1st.controller;

import com.apps.dku_capstone_1st.entity.VTApiReport;
import com.apps.dku_capstone_1st.service.JsonService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/json")
public class JsonController {
    
    private final JsonService jsonservice;
    
    public JsonController(JsonService jsonservice) {
        this.jsonservice = jsonservice;
    }
    
    // 모든 사용자 조회
    @GetMapping
    public ResponseEntity<List<VTApiReport>> getAllUsers() {
        List<VTApiReport> users = jsonservice.findAllUsers();
        return new ResponseEntity<>(users, HttpStatus.OK);
    }
    
    // ID로 사용자 조회
    @GetMapping("/{id}")
    public ResponseEntity<VTApiReport> getUserById(@PathVariable("id") String id) {
        Optional<VTApiReport> user = jsonservice.findUserById(id);
        return user.map(value -> new ResponseEntity<>(value, HttpStatus.OK))
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }
    
    // 이름으로 사용자 조회
    @GetMapping("/byName/{name}")
    public ResponseEntity<List<VTApiReport>> getUsersByName(@PathVariable("name") String name) {
        List<VTApiReport> users = jsonservice.findUsersByName(name);
        return new ResponseEntity<>(users, HttpStatus.OK);
    }
    
    // 사용자 저장
    @PostMapping
    public ResponseEntity<VTApiReport> createUser(@RequestBody VTApiReport vtApiReport) {
        VTApiReport savedUser = jsonservice.saveUser(vtApiReport);
        return new ResponseEntity<>(savedUser, HttpStatus.CREATED);
    }
    
    // 사용자 정보 갱신
    @PutMapping("/{id}")
    public ResponseEntity<VTApiReport> updateUser(@PathVariable("id") String id, @RequestBody VTApiReport vtApiReport) {
        Optional<VTApiReport> existingUser = jsonservice.findUserById(id);
        if (existingUser.isPresent()) {
            vtApiReport.setId(id);
            VTApiReport updatedUser = jsonservice.saveUser(vtApiReport);
            return new ResponseEntity<>(updatedUser, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
    
    // 사용자 삭제
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable("id") String id) {
        Optional<VTApiReport> existingUser = jsonservice.findUserById(id);
        if (existingUser.isPresent()) {
            jsonservice.deleteUser(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
}