// eu/isygoit/exception/MessageNotReadyException.java
package eu.isygoit.exception;

import eu.isygoit.annotation.MsgLocale;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@MsgLocale("message.not.ready.exception")
@ResponseStatus(HttpStatus.CONFLICT)
public class MessageNotReadyException extends ManagedException {
    public MessageNotReadyException(String s) {
        super(s);
    }

    public MessageNotReadyException(String s, Throwable cause) {
        super(s, cause);
    }
}