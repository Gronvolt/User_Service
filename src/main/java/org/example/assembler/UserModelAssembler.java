
package org.example.assembler;

import org.example.controller.UserController;
import org.example.dto.UserDTO;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@Component
public class UserModelAssembler
        implements RepresentationModelAssembler<UserDTO, EntityModel<UserDTO>> {

    @Override
    public EntityModel<UserDTO> toModel(UserDTO user) {
        return EntityModel.of(
                user,
                linkTo(methodOn(UserController.class)
                        .getUserInfo(user.getId())).withSelfRel(),
                linkTo(methodOn(UserController.class)
                        .getAllUsers()).withRel("users"),
                linkTo(methodOn(UserController.class)
                        .updateUser(null)).withRel("update"),
                linkTo(methodOn(UserController.class)
                        .deleteUser(user.getId())).withRel("delete")
        );
    }
}
