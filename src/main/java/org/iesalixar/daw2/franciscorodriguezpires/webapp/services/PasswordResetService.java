package org.iesalixar.daw2.franciscorodriguezpires.webapp.services;

public interface PasswordResetService {
	String requestPasswordReset(String username, String requestIp, String userAgent);
	void resetPassword(String rawToken, String newPassword);
}
