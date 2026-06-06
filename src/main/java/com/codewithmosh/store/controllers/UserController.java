package com.codewithmosh.store.controllers;

import com.codewithmosh.store.Dtos.ChangePasswordRequset;
import com.codewithmosh.store.Dtos.RegisterUserDto;
import com.codewithmosh.store.Dtos.UpdateUserDto;
import com.codewithmosh.store.Dtos.UserDto;
import com.codewithmosh.store.entities.Role;
import com.codewithmosh.store.entities.User;
import com.codewithmosh.store.mappers.UserMapper;
import com.codewithmosh.store.repositories.UserRepository;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/users")
@AllArgsConstructor
class UserController {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    @GetMapping
    public List<UserDto> getAllUsers(@RequestParam(required = false,defaultValue = "",name = "sort") String sortBy){
        if(!Set.of("name","email").contains(sortBy))
            sortBy="name";
     return  userRepository.findAll(Sort.by(sortBy))
             .stream().map( userMapper::toDto)
             .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getUser(@PathVariable Long id)
    {
      var user =  userRepository.findById(id).orElse(null);
      if (user == null) {
          return ResponseEntity.notFound().build();
      }
      return ResponseEntity.ok(userMapper.toDto(user));
    }


    @PostMapping
    public ResponseEntity<?> createUser(@Valid @RequestBody RegisterUserDto userDto, UriComponentsBuilder uriBuilder){
     if (userRepository.existsByEmail(userDto.getEmail()))
     {
         return ResponseEntity.badRequest().body(
                 Map.of("email" ,"Email is already registered."));
     }
     var user = userMapper.toEntity(userDto);
     user.setPassword(passwordEncoder.encode(userDto.getPassword()));
     user.setRole(Role.USER);
      var userdto = userMapper.toDto(userRepository.save(user)) ;
      var uri= uriBuilder.path("/users/{id}").buildAndExpand(user.getId()).toUri();
         return ResponseEntity.created(uri).body(userdto);
    }


    @PutMapping("/{id}")
    public ResponseEntity<UserDto> updateUser(@RequestBody UpdateUserDto userDto, @PathVariable Long id){
        var user = userRepository.findById(id).orElse(null);
        if( user == null)
            return ResponseEntity.notFound().build();

        userMapper.update(userDto,user);
        userRepository.save(user);
        return ResponseEntity.ok(userMapper.toDto(user));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id){
        var user = userRepository.findById(id).orElse(null);
        if( user == null)
            return ResponseEntity.notFound().build();
        userRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/change-password")
    public ResponseEntity<Void> changePassword(@PathVariable Long id, @RequestBody ChangePasswordRequset requset){
        var user = userRepository.findById(id).orElse(null);
        if( user == null)
            return ResponseEntity.notFound().build();
        if(!user.getPassword().equals(requset.getOldPassword())) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED) ;
        }
        user.setPassword(requset.getNewPassword());
        userRepository.save(user);
        return ResponseEntity.noContent().build();
    }


}
