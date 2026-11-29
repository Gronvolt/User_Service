package org.example.service;

import org.example.dto.UserDTO;
import java.util.List;

public interface UserService {
   UserDTO createUser(UserDTO user);
   List<UserDTO> getAllUsers();
   UserDTO getUserInfo(Long id);
   UserDTO updateUser(UserDTO user);
   void deleteUser(Long userId);
}
