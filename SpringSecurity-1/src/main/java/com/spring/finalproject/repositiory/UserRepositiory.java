package com.spring.finalproject.repositiory;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.spring.finalproject.entity.User;

public interface UserRepositiory extends JpaRepository<User, Integer> {
	public List<User> findByUName(String uName);

	public User findByUEmail(String uEmail);

	@Query("SELECT u FROM User u WHERE u.uRegistrationDate BETWEEN :startDate AND :endDate AND u.role.rId = 0")
	List<User> findUsersByuRegistrationDateBetween(@Param("startDate") LocalDateTime startDate,
			@Param("endDate") LocalDateTime endDate);

	public User findByUId(int uId);

	@Query("SELECT u FROM User u WHERE u.role.rId = :rid")
	public List<User> findUsersByRole(@Param("rid") int rid);

	// Find users by a specific registration date
	@Query("SELECT u FROM User u WHERE DATE(u.uRegistrationDate) = :date")
	List<User> findUsersByRegistrationDate(@Param("date") LocalDateTime date);

	// Find users registered in a specific month
	@Query("SELECT u FROM User u WHERE MONTH(u.uRegistrationDate) = :month AND YEAR(u.uRegistrationDate) = :year")
	List<User> findUsersByRegistrationMonth(@Param("month") int month, @Param("year") int year);

}
