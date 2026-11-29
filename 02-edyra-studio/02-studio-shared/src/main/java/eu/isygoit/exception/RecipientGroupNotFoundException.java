// eu/isygoit/exception/RecipientGroupNotFoundException.java
package eu.isygoit.exception;

import eu.isygoit.annotation.MsgLocale;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@MsgLocale("Recipient.Group.Not.Found.exception")
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class RecipientGroupNotFoundException extends ManagedException {
    public RecipientGroupNotFoundException(String s) {
        super(s);
    }

    public RecipientGroupNotFoundException(String s, Throwable cause) {
        super(s, cause);
    }
}