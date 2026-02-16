package raphael.mallari.loginAndRegApp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import raphael.mallari.loginAndRegApp.entity.UserEntity;
import raphael.mallari.loginAndRegApp.service.UserService;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/")
    public String sayHello(){
        return "Hello World!";
    }

    @GetMapping("/users")
    public List<UserEntity> getUserList(){
        return userService.getUsers();
    }

    @GetMapping("/users/{id}")
    public UserEntity getUser(@PathVariable String id){
        return userService.getUserById(id);
    }

    @PostMapping("/register")
    public UserEntity register(@RequestBody UserEntity user){
        return userService.registerUser(user);
    }

    @PostMapping("/login")
    public Map<String, String> login(@RequestBody UserEntity user){
        return userService.validateUser(user);
    }
}
