package com.medico.repository;

import com.medico.model.ItemReceta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface ItemRecetaRepository extends JpaRepository<ItemReceta, Long> {

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional
    @Query(value = "DELETE FROM item_receta WHERE receta_id = :recetaId", nativeQuery = true)
    void deleteByRecetaId(@Param("recetaId") Long recetaId);

    @Query(value = "SELECT COUNT(*) FROM item_receta WHERE receta_id = :recetaId", nativeQuery = true)
    long countByRecetaIdNative(@Param("recetaId") Long recetaId);
}
