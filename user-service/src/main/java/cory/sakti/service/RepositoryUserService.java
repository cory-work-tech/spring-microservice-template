package cory.sakti.service;

import cory.sakti.common.service.RepositoryService;
import cory.sakti.dto.UserDto;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class RepositoryUserService implements RepositoryService<UserDto, UserDto> {
    private static final AtomicLong idCounter = new AtomicLong(0);

    // Use a thread-safe map to simulate a database
    private static final Map<Long, UserDto> userStore = new ConcurrentHashMap<>();


    static {
        userStore.put(1L, new UserDto(1L, "john.doe", "john.doe@example.com"));
        userStore.put(2L, new UserDto(2L, "jane.doe", "jane.doe@example.com"));
        idCounter.set(2);
    }

    @Override
    public UserDto save(UserDto Input) {
        if (Input.id() == null) {
            // This is a new user, create an ID
            long newId = idCounter.incrementAndGet();
            UserDto createdUser = new UserDto(newId, Input.username(), Input.email());
            userStore.put(newId, createdUser);
            return createdUser;
        } else {
            // This is an update to an existing user
            userStore.put(Input.id(), Input);
            return Input;
        }
    }

    @Override
    public List<UserDto> getListData() {
        return List.copyOf(userStore.values());
    }

    @Override
    public Optional<UserDto> getDataByInput(UserDto input) {
        return Optional.ofNullable(userStore.get(input.id()));
    }
}
