package com.keylin.WeCare.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.keylin.WeCare.entities.Nanny;

@Repository
public interface NannyRepository extends JpaRepository<Nanny, Long> {
    Optional<Nanny> findByName(String url);

    @Query("select n from Nanny n where n.username = :username or n.user.username = :username")
    Nanny findByUsername(@Param("username") String username);

    @Query("select n from Nanny n where n.city = :city")
    List<Nanny> findByCity(@Param("city") String city);
}
