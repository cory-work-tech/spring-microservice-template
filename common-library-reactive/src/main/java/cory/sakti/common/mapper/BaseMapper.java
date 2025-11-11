package cory.sakti.common.mapper;

import java.util.List;
public interface BaseMapper<D, E> {

    /**
     * Maps an Entity to a DTO.
     */
    D toDto(E entity);

    /**
     * Maps a DTO to an Entity.
     */
    E toEntity(D dto);

    /**
     * Maps a list of Entities to a list of DTOs.
     */
    List<D> toDtoList(List<E> entityList);

    /**
     * Maps a list of DTOs to a list of Entities.
     */
    List<E> toEntityList(List<D> dtoList);
}