package hexlet.code.service;

import hexlet.code.dto.AuthRequest;
import hexlet.code.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Проверяет учётные данные и выдаёт токен аутентифицированному пользователю. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final UserRepository users;
    private final TokenService tokens;

    public String login(AuthRequest request) {
        var authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                request.username(), request.password()));
        var user =
                users.findByEmail(authentication.getName())
                        .orElseThrow(
                                () -> new BadCredentialsException("Неверный логин или пароль"));
        return tokens.generate(user);
    }
}
