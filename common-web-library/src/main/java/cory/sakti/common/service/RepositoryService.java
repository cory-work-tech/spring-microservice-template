package cory.sakti.common.service;

public interface RepositoryService<D, I> extends GetDataService<D, I>{
    D save(I input);
}
