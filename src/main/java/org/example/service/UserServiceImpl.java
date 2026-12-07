package org.example.service;

import org.example.dto.UserDTO;
import org.example.kafka.UserEvent;
import org.example.kafka.UserEventProducer;
import org.example.repository.UserRepository;
import org.example.models.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final UserEventProducer eventProducer;

    public UserServiceImpl(UserRepository userRepository, UserEventProducer eventProducer) {
        this.userRepository = userRepository;
        this.eventProducer = eventProducer;
    }

    @Override
    @Transactional
    public UserDTO createUser(UserDTO user) {
        User userToSave = new User();
        userToSave.setName(user.getName());
        userToSave.setemail(user.getEmail());
        userToSave.setBirthday(user.getBirthday());
        User savedUser = userRepository.save(userToSave);

        //Отправка уведомления о создании пользователя
        UserEvent event = new UserEvent(
                UserEvent.Operation.CREATE,
                savedUser.getEmail()
        );
        eventProducer.send(event);

        return convertToDTO(savedUser);
    }

    @Override
    public List<UserDTO> getAllUsers() {
        List<User> userlist = userRepository.findAll();
        List<UserDTO> userDTOList = new ArrayList<>();

        for (User user : userlist) {
            UserDTO userDTO = convertToDTO(user);
            userDTOList.add(userDTO);
        }
        return userDTOList;
    }

    @Override
    public UserDTO getUserInfo(Long id) {
        User user = userRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Пользователь с ID " + id + " не найден"));
        return convertToDTO(user);
    }

    @Override
    @Transactional
    public UserDTO updateUser(UserDTO user) {
        User existingUser = userRepository.findById(user.getId()).orElseThrow(() -> new NoSuchElementException("Пользователь с  ID " + user.getId() + " не найден"));

        existingUser.setName(user.getName());
        existingUser.setemail(user.getEmail());
        existingUser.setBirthday(user.getBirthday());
        User updatedUser = userRepository.save(existingUser);
        return convertToDTO(updatedUser);
    }

    @Override
    @Transactional
    public void deleteUser(Long userId) {
        User managed = userRepository.findById(userId).orElseThrow(() -> new NoSuchElementException("Пользователь с ID " + userId + " не найден"));
        userRepository.delete(managed);

        //Отправка уведомления об удалении пользователя
        UserEvent event = new UserEvent(
                UserEvent.Operation.DELETE,
                managed.getEmail()
        );
        eventProducer.send(event);
    }


    private UserDTO convertToDTO(User user) {
        return new UserDTO(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getBirthday(),
                user.getCreatedAt()
        );
    }
}

