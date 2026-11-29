// eu/isygoit/exception/MessageNoRecipientEmailsException.java
package eu.isygoit.exception;

import eu.isygoit.annotation.MsgLocale;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@MsgLocale("message.no.recipient.emails.exception")
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class MessageNoRecipientEmailsException extends ManagedException {
    public MessageNoRecipientEmailsException(String s) {
        super(s);
    }

    public MessageNoRecipientEmailsException(String s, Throwable cause) {
        super(s, cause);
    }
}