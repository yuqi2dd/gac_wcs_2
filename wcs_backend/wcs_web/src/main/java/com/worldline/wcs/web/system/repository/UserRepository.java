package com.worldline.wcs.web.system.repository;

import com.worldline.wcs.web.system.entity.User;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<User, String> {

    @Query("""
            select u from User u
            where (:userId is null or :userId = '' or u.userId like concat('%', :userId, '%'))
              and (:employeeNum is null or :employeeNum = '' or u.employeeNum like concat('%', :employeeNum, '%'))
              and (:userNameCn is null or :userNameCn = '' or u.userNameCn like concat('%', :userNameCn, '%'))
              and (:phoneNum is null or :phoneNum = '' or u.phoneNum like concat('%', :phoneNum, '%'))
            """)
    Page<User> query(
            @Param("userId") String userId,
            @Param("employeeNum") String employeeNum,
            @Param("userNameCn") String userNameCn,
            @Param("phoneNum") String phoneNum,
            Pageable pageable);

    @Query(value = """
            select * from SM_USER
            where trim(USER_ID) = trim(:userId)
            fetch first 1 rows only
            """, nativeQuery = true)
    Optional<User> findFirstByUserId(@Param("userId") String userId);
}
