package lk.ijse.cmjd.ResearchTracker.auth;

import lk.ijse.cmjd.ResearchTracker.user.User;
import lk.ijse.cmjd.ResearchTracker.user.UserRepository;
import lk.ijse.cmjd.ResearchTracker.user.UserService;
import lk.ijse.cmjd.ResearchTracker.common.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired AuthenticationManager authenticationManager;
    @Autowired UserService userService;
    @Autowired UserRepository userRepository;
    @Autowired JwtTokenProvider tokenProvider;

    @PostMapping("/signup")
    public ResponseEntity<?> registerUser(@Valid @RequestBody User user) {
        if (userRepository.existsByUsername(user.getUsername())) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, "Username already taken"));
        }
        user.setRole(user.getRole() == null ? lk.ijse.cmjd.ResearchTracker.user.UserRole.MEMBER : user.getRole());
        User saved = userService.createUser(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword())
        );
        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        String token = tokenProvider.generateToken(principal);
        return ResponseEntity.ok(new JwtAuthenticationResponse(token));
    }

    // DTOs
    static class LoginRequest {
        public String username;
        public String password;
        public Object getUsername() {
            // TODO Auto-generated method stub
            throw new UnsupportedOperationException("Unimplemented method 'getUsername'");
        }
        public Object getPassword() {
            // TODO Auto-generated method stub
            throw new UnsupportedOperationException("Unimplemented method 'getPassword'");
        }
    }
    static class JwtAuthenticationResponse {
        public String accessToken;
        public String tokenType = "Bearer";
        public JwtAuthenticationResponse(String accessToken){ this.accessToken = accessToken; }
    }
}
