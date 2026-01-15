package com.mapmyfit.quiz_backend.email.constants;

public class EmailConstants {
    public static final String OTP_MAIL_SUBJECT = "Your One-Time Password (OTP)";
    public static final String OTP_MAIL_BODY = """
            Dear User,
            
            Your One-Time Password (OTP) for account verification is: [OTP]
            
            This OTP is valid for the next [EXPIRY_MINUTES] minutes.
            Please do not share this OTP with anyone for security reasons.
            
            If you did not request this OTP, please ignore this email or contact support.
            
            Thank you""";
}
