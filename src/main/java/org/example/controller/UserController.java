
package org.example.controller;

import io.swagger.v3.oas.annotations.Parameter;
import org.example.assembler.UserModelAssembler;
import org.example.dto.ErrorResponse;
import org.example.dto.UserDTO;
import org.example.service.UserService;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import org.example.dto.swagger.HalApiSchemas;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@Tag(name = "Users", description = "API для управления пользователями")
@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;
    private final UserModelAssembler assembler;

    public UserController(
            UserService userService,
            UserModelAssembler assembler
    ) {
        this.userService = userService;
        this.assembler = assembler;
    }

    @Operation(
            summary = "Создать пользователя",
            description = "Создаёт нового пользователя и возвращает его с HATEOAS-ссылками"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Пользователь успешно создан",
                    content = @Content(
                            mediaType = "application/hal+json",
                            schema = @Schema(
                                    implementation = HalApiSchemas.UserResource.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Некорректные данные пользователя",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = ErrorResponse.class
                            )
                    )
            )
    })
    @PostMapping
    public ResponseEntity<EntityModel<UserDTO>> createUser(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Данные пользователя",
                    required = true
            )
            @RequestBody UserDTO newUser
    ) {
        UserDTO createdUser = userService.createUser(newUser);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(assembler.toModel(createdUser));
    }

    @Operation(
            summary = "Обновить пользователя",
            description = "Обновляет данные пользователя по ID из тела запроса"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Пользователь успешно обновлён",
                    content = @Content(
                            mediaType = "application/hal+json",
                            schema = @Schema(
                                    implementation = HalApiSchemas.UserResource.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Пользователь не найден",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = ErrorResponse.class
                            )
                    )
            )
    })
    @PutMapping
    public ResponseEntity<EntityModel<UserDTO>> updateUser(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Данные пользователя",
                    required = true
            )
            @RequestBody UserDTO newUser
    ) {
        UserDTO updatedUser = userService.updateUser(newUser);

        return ResponseEntity.ok(assembler.toModel(updatedUser));
    }

    @Operation(
            summary = "Получить всех пользователей",
            description = "Возвращает список пользователей с HATEOAS-ссылками"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Список пользователей успешно получен",
            content = @Content(
                    mediaType = "application/hal+json",
                    schema = @Schema(
                            implementation = HalApiSchemas.UsersCollection.class
                    )
            )
    )
    @GetMapping
    public ResponseEntity<CollectionModel<EntityModel<UserDTO>>> getAllUsers() {

        List<EntityModel<UserDTO>> users = userService.getAllUsers()
                .stream()
                .map(assembler::toModel)
                .toList();

        CollectionModel<EntityModel<UserDTO>> collection =
                CollectionModel.of(
                        users,
                        linkTo(methodOn(UserController.class)
                                .getAllUsers()).withSelfRel()
                );

        return ResponseEntity.ok(collection);
    }

    @Operation(
            summary = "Получить пользователя по ID",
            description = "Возвращает пользователя с HATEOAS-ссылками"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Пользователь найден",
                    content = @Content(
                            mediaType = "application/hal+json",
                            schema = @Schema(
                                    implementation = HalApiSchemas.UserResource.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Пользователь не найден",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = ErrorResponse.class
                            )
                    )
            )
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<UserDTO>> getUserInfo(
            @Parameter(
                    description = "ID пользователя",
                    example = "0",
                    required = true
            )
            @PathVariable Long id
    ) {
        UserDTO user = userService.getUserInfo(id);

        return ResponseEntity.ok(assembler.toModel(user));
    }

    @Operation(
            summary = "Удалить пользователя",
            description = "Удаляет пользователя по ID"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "204",
                    description = "Пользователь успешно удалён"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Пользователь не найден",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = ErrorResponse.class
                            )
                    )
            )
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(
            @Parameter(
                    description = "ID пользователя",
                    example = "6",
                    required = true
            )
            @PathVariable Long id
    ) {
        userService.deleteUser(id);

        return ResponseEntity.noContent().build();
    }
}
