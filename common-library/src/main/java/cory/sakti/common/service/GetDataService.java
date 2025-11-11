package cory.sakti.common.service;

import java.util.List;

public interface GetDataService <D, I> extends OptionalService<D, I> {
    List<D> getListData();
}
