package com.ecom.serviceimpl;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.ecom.model.UserDtls;
import com.ecom.repo.UserRepo;
import com.ecom.service.UserService;
import com.ecom.util.AppConstant;

@Service
public class UserServiceImpl  implements UserService{
	
	@Autowired
	private UserRepo userRepo;
	
	@Autowired
	private PasswordEncoder passwordEncoder;

	@Override
	public UserDtls saveUser(UserDtls user) {
		user.setRole("ROLE_USER");
		user.setIsEnable(true);
		user.setAccountNonLocked(true);
		user.setFailedAttempt(0);
		user.setLockTime(null);
		String encodePassword =passwordEncoder.encode(user.getPassword());
		user.setPassword(encodePassword);
		UserDtls saveUser=userRepo.save(user);
		return saveUser;
	}

	@Override
	public UserDtls getUserByEmail(String email) {
		return userRepo.findByEmail(email);
	}

	@Override
	public List<UserDtls> getUsers(String role) {
		return userRepo.findByRole(role);
		
	}

	@Override
	public Boolean updateAccountStatus(Integer id, Boolean status) {
	    Optional<UserDtls> findByUser = userRepo.findById(id);

	    if (findByUser.isPresent()) {
	        
	    	UserDtls user = findByUser.get();
	    	user.setIsEnable(status); // assuming the field is named isEnable
            userRepo.save(user);
	        return true;
	    }

	    return false; 
	}



	@Override
	public void userAccountLock(UserDtls user) {
	
		 user.setAccountNonLocked(false);   // lock the account
		    user.setLockTime(new Date());      // set the lock timestamp (if you have a lockTime field)
		    userRepo.save(user);
	}

	@Override
	public Boolean unlockAccountTimeExpired(UserDtls user) {
		long lockTime=user.getLockTime().getTime();
		long unlockTime=lockTime+AppConstant.UNLOCK_DURATION_TIME;
		long currentTime = System.currentTimeMillis();
		if (unlockTime<=currentTime) {
	        user.setAccountNonLocked(true);
	        user.setLockTime(null);
	        user.setFailedAttempt(0);
	        userRepo.save(user);
	        return true; // ✅ সফলভাবে unlock হয়েছে
	    }
		
		return false;
	}

	@Override
	public void resetAttempt(int userId) {
		
	}

	@Override
	public void increaseFailedAttempt(UserDtls user) {
		int attemp=user.getFailedAttempt()+1;
		user.setFailedAttempt(attemp);
		userRepo.save(user);
		
	}

	@Override
	public void updateUserResetToken(String email, String resetToken) {
		
		UserDtls findByEmail = userRepo.findByEmail(email);
		findByEmail.setResetToken(resetToken);
		userRepo.save(findByEmail);
	}

	@Override
	public UserDtls getUserByToken(String token) {
		return userRepo.findByResetToken(token);
		 
	}

	@Override
	public UserDtls updaUser(UserDtls user) {
		return userRepo.save(user);
	 
	}


}
