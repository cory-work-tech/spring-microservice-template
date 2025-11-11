package cory.sakti.common.exception;

public class BusinessException extends ApiException {
    public BusinessException(String message) {
        super(400, message);
    }
}