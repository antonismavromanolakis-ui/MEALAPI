package Exceptions;



public class MealAPIException extends Exception {
    public MealAPIException(String message) {
        super(message);
    }
    public MealAPIException(String message, Throwable cause) {
        super(message, cause);
    }
}