// eu/isygoit/exception/MessageNoRecipientGroupsException.java
package eu.isygoit.exception;

import eu.isygoit.annotation.MsgLocale;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@MsgLocale("message.no.recipient.groups.exception")
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class MessageNoRecipientGroupsException extends ManagedException {
    public MessageNoRecipientGroupsException(String s) {
        super(s);
    }

    public MessageNoRecipientGroupsException(String s, Throwable cause) {
        super(s, cause);
    }
}