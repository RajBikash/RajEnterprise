package com.ecom.util;

import java.io.UnsupportedEncodingException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import jakarta.servlet.http.HttpServletRequest;

@Component
public class CommonUtil {
	
	@Autowired
	private  JavaMailSender mailSender;
	public  Boolean sendMail(String url,String reciepntEmail) throws UnsupportedEncodingException, MessagingException {
		MimeMessage message = mailSender.createMimeMessage();
		MimeMessageHelper helper=new MimeMessageHelper(message);
		helper.setFrom("rajbikash531@gmail.com","Raj Enterprise");
		helper.setTo(reciepntEmail);
		String content="<p>Hello,"+ "<p>You have request to rest your password.</p>"
						+"<p>Click The Link Bilow  To Change Your Password: </p>"
						+"<p><a href=\"" + url + "\">Change My Password</a></p>";
		helper.setSubject("Password Reset");
		helper.setText(content,true);
		mailSender.send(message);
		
		
		return true;
		
	}

	public static String generateUrl(HttpServletRequest request) {
		String siteurl=request.getRequestURL().toString();
		siteurl=siteurl.replace(request.getServletPath(),"");
		return siteurl ; 
	}

}
