package workbench.functions.content.services;


import javax.mail.internet.MimeMessage;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;

import workbench.core.services.BeanLoader;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.channel.services.MailContent;

public class EmailService  {
	protected Log logger = LogFactory.getLog(EmailService.class);
    private JavaMailSender mailSender;
    private String fromAddress;
    private String fromPersonal;
    
    public EmailService() {
        mailSender = new JavaMailSenderImpl();
    }
    public static EmailService getInstance(){
    	if(BeanLoader.containsBean(EmailService.class))
    		return (EmailService)BeanLoader.getBean(EmailService.class);
    		return new EmailService();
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
    public void send(MailContent mail){
    	if(mail!=null)
    	  send(mail.getEMail_Address(),mail.getEMail_Title(),mail.getEMail_Content());
    }
    public void send(String toAddress, String subject, String text) 
    {

    	if(toAddress==null||toAddress.length()==0){
    		logger.error("Email toAddress is null");
    		return ;
    	}
    	if(subject==null||subject.length()==0){
    		logger.error("Email subject is null");
    		return ;
    	}
    	if(text==null||"".equals(text)){
    		logger.error("Email text is null");
    		return ;
    	}
    	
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
        }
    }
}
