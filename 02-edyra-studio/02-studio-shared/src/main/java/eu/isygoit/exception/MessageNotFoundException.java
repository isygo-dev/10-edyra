// eu/isygoit/exception/MessageNotFoundException.java
package eu.isygoit.exception;

import eu.isygoit.annotation.MsgLocale;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@MsgLocale("message.not.found.exception")
@ResponseStatus(HttpStatus.NOT_FOUND)
public class MessageNotFoundException extends ManagedException {
    public MessageNotFoundException(String s) {
        super(s);
    }

    public MessageNotFoundException(String s, Throwable cause) {
        super(s, cause);
    }
}