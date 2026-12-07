package evcharge;

/** Error de negocio con código HTTP y regla incumplida. */
public class BusinessException extends RuntimeException {
    public final int httpStatus;
    public final String rule;

    public BusinessException(int httpStatus, String rule, String message) {
        super(message);
        this.httpStatus = httpStatus;
        this.rule = rule;
    }
}
