package workbench.apps.cc.functions.cases.services;

import javax.mail.internet.MimeMessage;

import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.util.Assert;

import workbench.exceptions.global.exceptions.Exceptions;

public class ApproveService  {

    private JavaMailSender mailSender;
    private String fromAddress;
    private String fromPersonal;
    
    public ApproveService() {
        mailSender = new JavaMailSenderImpl();
    }
    
    /**
     * @param mailSender The mailSender to set.
     */
    public void setMailSender(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    /**
     * @param fromAddress The fromAddress to set.
     */
    public void setFromAddress(String fromAddress) {
        this.fromAddress = fromAddress;
    }

    /**
     * @param fromPersonal The fromPersonal to set.
     */
    public void setFromPersonal(String fromPersonal) {
        this.fromPersonal = fromPersonal;
    }
    
    public void send(String toAddress, String subject, String text) 
    {
    	Assert.notNull(toAddress,"address must not be null");
    	Assert.notNull(subject,"subject must not be null");
    	Assert.notNull(text,"text must not be null");
        try
        {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message,"GBK");//encoding the message with GBK 
            if (fromAddress != null)
            {
                if (fromPersonal != null)
                	
                    helper.setFrom(fromAddress, fromPersonal);
                else
                    helper.setFrom(fromAddress);
            }

            helper.setTo(toAddress);
            helper.setSubject(subject);
            helper.setText(text,true);//if mixed code exist in mail, turn true to false.
            mailSender.send(message);
        }
        catch (Exception exception)
        {
        	throw Exceptions.code(exception.getMessage());
           // throw new OperationExecutionException(exception.getMessage(), exception);
        }
    }
}
