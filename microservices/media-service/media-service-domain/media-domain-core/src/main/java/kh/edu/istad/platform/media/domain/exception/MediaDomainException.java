package kh.edu.istad.platform.media.domain.exception;

import kh.edu.istad.common.domain.exception.DomainException;

public class MediaDomainException extends DomainException {
    public MediaDomainException(String message) {
        super(message);
    }

    public MediaDomainException(String message, Throwable cause) {
        super(message, cause);
    }
}
