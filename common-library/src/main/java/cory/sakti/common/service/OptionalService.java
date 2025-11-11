package cory.sakti.common.service;

import java.util.Optional;

public interface OptionalService<D, I> extends BaseService {
    Optional<D> getDataByInput(I input);
}
