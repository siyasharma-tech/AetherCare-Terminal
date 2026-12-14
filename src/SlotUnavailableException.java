/** Custom checked exception: the chosen doctor/time cannot be booked. */
class SlotUnavailableException extends Exception {
    SlotUnavailableException(String message) {
        super(message);
    }
}
