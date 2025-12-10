package ru.yandex.practicum.catsgram.service;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.catsgram.exception.ConditionsNotMetException;
import ru.yandex.practicum.catsgram.exception.DuplicatedDataException;
import ru.yandex.practicum.catsgram.model.User;

import java.time.Instant;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Getter
@Service
public class UserService {
    private final Map<Long, User> users = new HashMap<>();
    private final Map<String, User> usersByEmail = new HashMap<>();
    private long currentId = 1;

    public Collection<User> findAll() {
        return users.values();
    }

    public User create(User user) {
        if (user.getEmail() == null || user.getEmail().isBlank()) {
            throw new ConditionsNotMetException("Имейл должен быть указан");
        }

        if (usersByEmail.containsKey(user.getEmail())) {
            throw new DuplicatedDataException("Этот имейл уже используется");
        }

        long newId = getNextId();
        System.out.println("Создаём пользователя с id = " + newId);
        user.setId(newId);
        user.setRegistrationDate(Instant.now());

        users.put(newId, user);
        usersByEmail.put(user.getEmail(), user);

        return user;
    }

    public User update(User updatedUser) {
        if (updatedUser.getId() == null) {
            throw new ConditionsNotMetException("Id должен быть указан");
        }

        User existingUser = users.get(updatedUser.getId());

        String newEmail = updatedUser.getEmail();
        if (newEmail != null && !newEmail.isBlank()) {
            if (!newEmail.equals(existingUser.getEmail())) {
                if (usersByEmail.containsKey(newEmail)) {
                    throw new DuplicatedDataException("Этот имейл уже используется");
                }
                usersByEmail.remove(existingUser.getEmail());
                usersByEmail.put(newEmail, existingUser);
            }
        }

        if (updatedUser.getEmail() != null) {
            existingUser.setEmail(updatedUser.getEmail());
        }
        if (updatedUser.getUsername() != null) {
            existingUser.setUsername(updatedUser.getUsername());
        }
        if (updatedUser.getPassword() != null) {
            existingUser.setPassword(updatedUser.getPassword());
        }

        return existingUser;
    }

    private synchronized long getNextId() {
        return currentId++;
    }

    public Optional<User> findUserById(Long id) {
        User user = users.get(id);
        return Optional.ofNullable(user);
    }

}
