/** Custom checked exception: sign-in failed. */
class AuthException extends Exception {
    AuthException(String message) {
        super(message);
    }
}
