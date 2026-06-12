package workbench.functions.report;

public class PrintException extends Exception {
    /**
     * Creates a new JRPrintException object.
     */
    public PrintException() {
        super();
    }

    /**
     * Creates a new JRPrintException object.
     *
     * @param message String
     */
    public PrintException(String message) {
        super(message);
    }

    /**
     * Creates a new JRPrintException object.
     *
     * @param message String
     * @param cause Throwable
     */
    public PrintException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Creates a new JRPrintException object.
     *
     * @param cause Throwable
     */
    public PrintException(Throwable cause) {
        super(cause);
    }
}
