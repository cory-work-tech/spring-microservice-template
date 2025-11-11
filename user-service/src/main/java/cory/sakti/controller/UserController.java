package cory.sakti.controller;

import cory.sakti.common.dto.ApiResponse;
import cory.sakti.common.dto.Response;
import cory.sakti.common.exception.ResourceNotFoundException;
import cory.sakti.common.service.GetDataService;
import cory.sakti.common.service.RepositoryService;
import cory.sakti.dto.UserDto;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final RepositoryService<UserDto, UserDto> repositoryUserService;

    @GetMapping
    public ResponseEntity<Response> getAllUsers() {
        return ResponseEntity.ok(ApiResponse.success(repositoryUserService.getListData()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Response> getUserById(@PathVariable Long id) throws Throwable {
        var user = repositoryUserService.getDataByInput(new UserDto(id, null, null))
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        return ResponseEntity.ok(ApiResponse.success(user));
    }

    @PostMapping
    public ResponseEntity<Response> createUser(@RequestBody UserDto user) {
        UserDto createdUser = repositoryUserService.save(user);
        return new ResponseEntity<>(ApiResponse.success(createdUser), HttpStatus.CREATED);
    }


}
