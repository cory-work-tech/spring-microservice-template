package cory.sakti.service;

import cory.sakti.common.service.GetDataService;
import cory.sakti.dto.UserDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Service
public class GetDataUserService implements GetDataService<UserDto, Long> {
    private static final AtomicLong idCounter = new AtomicLong(0);

    // Use a thread-safe map to simulate a database
    private static final Map<Long, UserDto> userStore = new ConcurrentHashMap<>();


    static {
        log.info("<UNK> <UNK> <UNK> <UNK> <UNK> <UNK> <UNK> <UNK>");
        userStore.put(1L, new UserDto(1L, "john.doe", "john.doe@example.com"));
        userStore.put(2L, new UserDto(2L, "jane.doe", "jane.doe@example.com"));
        idCounter.set(2);
    }

    @Override
    public List<UserDto> getListData() {
        log.info("getListData");
        return List.copyOf(userStore.values());
    }

    @Override
    public Optional<UserDto> getDataByInput(Long input) {
        return Optional.ofNullable(userStore.get(input));
    }

}
