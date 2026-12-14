/** Custom checked exception: the user typed something that is not acceptable. */
class InvalidInputException extends Exception {
    InvalidInputException(String message) {
        super(message);
    }
}
