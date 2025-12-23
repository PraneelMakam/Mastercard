package MasterCard.Mastercard.controller;

import MasterCard.Mastercard.model.UserEntity;
import MasterCard.Mastercard.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository; // no UserService now

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Simple read = repository is fine

    @GetMapping("/active")
    public ResponseEntity<List<UserEntity>> getActiveUsers() {
        List<UserEntity> users = userRepository.findByIsActiveTrue();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserEntity> getUserById(@PathVariable Long id) {
        Optional<UserEntity> opt = userRepository.findById(id);
        return opt.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // If you want, you can add POST/PUT with direct repo access too,
    // or introduce a service later if logic gets more complex.
}
