package com.ecom.config;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import com.ecom.model.UserDtls;
import com.ecom.repo.UserRepo;
import com.ecom.service.UserService;
import com.ecom.util.AppConstant;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;


@Component
public class AuthFailurHandlerImpl extends SimpleUrlAuthenticationFailureHandler {

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private UserService userService;

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
                                        AuthenticationException exception) throws IOException, ServletException {

        String email = request.getParameter("username"); // form input name="username"
        UserDtls userDtls = userRepo.findByEmail(email);

        if (userDtls != null) {
            if (userDtls.getIsEnable()) { // ✅ Account enabled কিনা চেক
                if (userDtls.getAccountNonLocked()) { // ✅ Account locked নয়
                    if (userDtls.getFailedAttempt() <=AppConstant.ATTEMPT_TIME - 1) {
                        // ❌ চেষ্টা limit এর কম হলে increase
                        userService.increaseFailedAttempt(userDtls);
                    } else {
                        // ❌ Limit cross হলে lock করে দাও
                        userService.userAccountLock(userDtls);
                        exception = new LockedException("Your account has been locked due to too 3 times failed attempts. "
                                + "It will unlock after 10 minutes.");
                    }
                } else {
                    // ❌ Already locked, unlock time শেষ হয়েছে কিনা চেক
                    if (userService.unlockAccountTimeExpired(userDtls)) {
                        exception = new LockedException("Your account  is  unlocked. Please try again.");
                    } else {
                        exception = new LockedException("Your account is locked. Try again after some time.");
                    }
                }
            } else {
                // ❌ যদি inactive account হয়
                exception = new LockedException("Your account is inactive. Contact admin.");
            }
        }
        super.setDefaultFailureUrl("/signin?error");
        super.onAuthenticationFailure(request, response, exception);
    }
}
