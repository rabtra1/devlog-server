package ru.rabtra.devlogcommon.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import ru.rabtra.model.User;
import ru.rabtra.repository.UserRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
public class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void saveAndDeleteUserTest() {
        User user = buildUser();

        User save = userRepository.save(user);
        assertNotNull(save);
        assertEquals(user.getTelegramId(), save.getTelegramId());

        userRepository.delete(save);
        Optional<User> deletedUser = userRepository.findById(1L);
        assertTrue(deletedUser.isEmpty());
    }

    @Test
    void findByIdTest() {
        User user = buildUser();

        User save = userRepository.save(user);
        assertNotNull(save);
        assertEquals(user.getTelegramId(), save.getTelegramId());

        Optional<User> userFound = userRepository.findById(save.getId());
        assertTrue(userFound.isPresent());
    }

    @Test
    void findByTelegramIdTest() {
        User user = buildUser();

        User save = userRepository.save(user);
        assertNotNull(save);
        assertEquals(user.getTelegramId(), save.getTelegramId());

        Optional<User> userFound = userRepository.findByTelegramId(save.getTelegramId());
        assertTrue(userFound.isPresent());
    }

    @Test
    void updateUserTest() {
        User user = buildUser();

        User save = userRepository.save(user);
        assertNotNull(save);
        assertEquals(user.getTelegramId(), save.getTelegramId());

        save.setName("Rabtra2");
        User userUpdated = userRepository.save(save);

        assertNotNull(userUpdated);
        assertEquals(user.getTelegramId(), userUpdated.getTelegramId());

        Optional<User> userFound = userRepository.findById(save.getId());
        assertEquals(userUpdated.getName(), userFound.get().getName());
    }

    private static User buildUser() {
        return User.builder()
                .telegramId(3721621731L)
                .name("Rabtra")
                .build();
    }

}
