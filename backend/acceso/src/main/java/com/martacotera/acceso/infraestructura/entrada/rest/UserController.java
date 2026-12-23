package com.martacotera.acceso.infraestructura.entrada.rest;

import com.martacotera.acceso.aplicacion.CreateAssistantCommand;
import com.martacotera.acceso.dominio.Role;
import com.martacotera.acceso.dominio.UserAccount;
import com.martacotera.acceso.puertos.entrada.UserManagementPort;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Solo para el administrador. La clave temporal nunca sale por aqui: llega al correo de la persona. */
@RestController
@RequestMapping("/api/v1/users")
class UserController {

    record UserRequest(String name, String email) {
    }

    record ActiveRequest(boolean active) {
    }

    record UserResponse(UUID id, String name, String username, Role role, boolean active,
                        boolean mustChangePassword) {

        static UserResponse from(UserAccount user) {
            return new UserResponse(user.id(), user.name(), user.username(), user.role(), user.isActive(),
                user.mustChangePassword());
        }
    }

    private final UserManagementPort users;

    UserController(UserManagementPort users) {
        this.users = users;
    }

    @GetMapping
    List<UserResponse> list() {
        return users.list().stream().map(UserResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    UserResponse create(@RequestBody UserRequest request) {
        return UserResponse.from(users.create(new CreateAssistantCommand(request.name(), request.email())));
    }

    @PostMapping("/{id}/password-reset")
    UserResponse resetPassword(@PathVariable UUID id) {
        return UserResponse.from(users.resetPassword(id));
    }

    @PutMapping("/{id}/active")
    UserResponse changeActive(@PathVariable UUID id, @RequestBody ActiveRequest request) {
        return UserResponse.from(users.changeActive(id, request.active()));
    }
}
