package cory.sakti.common.service;

public interface DataService<D, E> extends BaseService {
    D excute(E entity);
}
