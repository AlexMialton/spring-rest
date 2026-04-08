package spring.database.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import spring.database.entity.Role;
import spring.database.entity.User;
import spring.dto.IPersonalInfo;
import spring.dto.PersonalInfo;

import java.util.List;
import java.util.Optional;


public interface UserRepository extends JpaRepository<User, Long> {
    // HQL Query (lower case)
    @Query("select u from User u " +
            "where u.firstname like %:firstname% and u.lastname like %:lastname%")
    List<User> findAllByFirstnameContainingAndLastnameContaining(String firstname, String lastname);

    // Native Query (upper case)
    @Query(value = "SELECT u.* FROM users u WHERE u.username = :username",
            nativeQuery = true)
    List<User> findAllByUsername(String username);

    @Modifying(clearAutomatically = true) // to let Spring know that it's a modifying query, not a select
    // !!! the @Modifying query is applied directly on the db, it doesn't change cache
    // so, if we do find(id=1), update(role=USER), find(id=1) we get role=ADMIN in both finds, cause the second find() takes the user from cach
    // but cache hasn't been changed, bd has.
    // (clearAutomatically = true) - clears cach before the method-call
    @Query("update User u set u.role = :role " +
            "where u.id in (:ids)")
    int updateRole(Role role, Long... ids);

    // Projection
//   List<PersonalInfo> findAllByCompanyId(Integer id); // it would automatically map the returned result to the return datatype of the method
    <T> List<T> findAllByCompanyId(Integer companyId, Class<T> clazz);

    @Query(value = "SELECT firstname, lastname, birth_date FROM users WHERE company_id=:companyId",
            nativeQuery = true)
    List<IPersonalInfo> findAllByCompanyId(Integer id);

    // Sorted
    //List<User> findFirst3ByCompanyIsNotNullOrderByIdDesc(); // not good if we have many sort criteria
    List<User> findFirst3By(Sort sort);

    Page<User> findAllBy(Pageable pageable); // you can use slice instead of page, but slice doesn't have getTotalPages()

    Optional<User> findByUsername(String username);
}