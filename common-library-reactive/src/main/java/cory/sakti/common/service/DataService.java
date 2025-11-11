package cory.sakti.common.service;

public interface DataService<D, I> extends BaseService {
    D getDataByInput(I input);
}
