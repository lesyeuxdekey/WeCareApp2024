package com.keylin.WeCare.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.keylin.WeCare.entities.Family;

@Repository
public interface FamilyRepository extends JpaRepository<Family, Long> {
    Optional<Family> findByName(String url);

    @Query("select f from Family f where f.username = :username or f.user.username = :username")
    Family findByUsername(@Param("username") String username);

    @Query("select f from Family f where f.city = :city")
    List<Family> findByCity(@Param("city") String city);
}
